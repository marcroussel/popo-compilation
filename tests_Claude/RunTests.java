import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Lanceur des tests du dossier tests_Claud.
 *
 * Usage, depuis la racine du projet (dossier Projet_groupe) :
 *     java tests_Claud/RunTests.java            # lance tous les tests
 *     java tests_Claud/RunTests.java boucles    # lance les tests dont le chemin contient "boucles"
 *
 * Le lanceur :
 *   1. compile le compilateur (src/main/java) dans un dossier temporaire ;
 *   2. compile la machine virtuelle msm (msm/msm.c) avec gcc ou cc
 *      (ou utilise l'exécutable donné par la variable d'environnement MSM) ;
 *   3. pour chaque fichier .c de tests_Claud/c-files, compile le fichier avec notre compilateur,
 *      exécute le code produit sur msm, et compare au résultat attendu, écrit en tête du fichier :
 *        // ATTENDU : 1 2 3             -> compilation et exécution réussies, debug affiche 1 puis 2 puis 3
 *        // ATTENDU :                   -> compilation et exécution réussies, rien n'est affiché
 *        // ERREUR_COMPILATION : texte  -> le compilateur doit échouer, et son erreur doit contenir "texte"
 *        // ERREUR_EXECUTION : texte    -> la compilation réussit, mais msm doit échouer (message contenant "texte")
 *        // DIFFERENT_DE : 1 2 3        -> la compilation réussit, mais l'exécution ne doit PAS afficher 1 2 3
 */
public class RunTests {

    static final Path ROOT = Path.of("").toAbsolutePath();
    static final Path TESTS = ROOT.resolve("tests_Claud").resolve("c-files");
    static final long TIMEOUT_SECONDS = 15;

    static final Pattern DIRECTIVE = Pattern.compile(
            "^//\\s*(ATTENDU|ERREUR_COMPILATION|ERREUR_EXECUTION|DIFFERENT_DE)\\s*:(.*)$");

    record Execution(int exitCode, String out, String err, boolean timeout) {
        String all() { return out + err; }
    }

    record Expectation(String kind, String value) {}

    public static void main(String[] args) throws Exception {
        if (!Files.isDirectory(TESTS) || !Files.isDirectory(ROOT.resolve("src/main/java"))) {
            System.err.println("Ce lanceur doit etre execute depuis la racine du projet (dossier Projet_groupe).");
            System.exit(2);
        }
        String filter = args.length > 0 ? args[0] : "";

        Path work = Files.createTempDirectory("tests_claud");
        Path classes = compileCompiler(work);
        Path msm = findOrBuildMsm(work);

        List<Path> files;
        try (Stream<Path> s = Files.walk(TESTS)) {
            files = s.filter(p -> p.toString().endsWith(".c"))
                     .filter(p -> TESTS.relativize(p).toString().contains(filter))
                     .sorted()
                     .collect(Collectors.toList());
        }

        int passed = 0;
        List<String> failures = new ArrayList<>();
        for (Path file : files) {
            String name = TESTS.relativize(file).toString().replace('\\', '/');
            String problem;
            try {
                problem = runTest(file, classes, msm, work);
            } catch (Exception e) {
                problem = "exception du lanceur : " + e;
            }
            if (problem == null) {
                passed++;
                System.out.println("[OK]    " + name);
            } else {
                failures.add(name);
                System.out.println("[ECHEC] " + name);
                System.out.println(problem.indent(8).stripTrailing());
            }
        }

        System.out.println();
        System.out.println(passed + " / " + files.size() + " tests reussis.");
        if (!failures.isEmpty()) {
            System.out.println("Tests en echec :");
            failures.forEach(f -> System.out.println("  - " + f));
        }
        System.exit(failures.isEmpty() ? 0 : 1);
    }

    /**
     * Exécute un test.
     * @return null si le test est réussi, sinon la description du problème
     */
    static String runTest(Path file, Path classes, Path msm, Path work) throws Exception {
        Expectation exp = readExpectation(file);
        if (exp == null) {
            return "aucune directive ATTENDU / ERREUR_COMPILATION / ERREUR_EXECUTION / DIFFERENT_DE dans l'en-tete";
        }

        // 1. Compilation du fichier .c avec notre compilateur (JVM séparée : le compilateur a des champs statiques)
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Execution comp = run(List.of(java, "-cp", classes.toString(), "popo.compilation.Main",
                file.toAbsolutePath().toString()), work);

        if (exp.kind().equals("ERREUR_COMPILATION")) {
            if (comp.exitCode() == 0 && !comp.timeout()) {
                return "la compilation aurait du echouer (erreur attendue : \"" + exp.value() + "\"), mais elle a reussi";
            }
            if (!comp.err().contains(exp.value())) {
                return "la compilation a echoue, mais pas avec l'erreur attendue\n"
                        + "attendu : " + exp.value() + "\n"
                        + "obtenu  : " + firstLine(comp.err());
            }
            return null;
        }

        if (comp.timeout() || comp.exitCode() != 0) {
            return "la compilation a echoue alors qu'elle aurait du reussir\n" + firstLine(comp.err());
        }

        // 2. Exécution du code machine sur msm
        Path asm = work.resolve("programme.txt");
        Files.writeString(asm, comp.out());
        Execution exec = run(List.of(msm.toString(), asm.toString()), work);

        switch (exp.kind()) {
            case "ERREUR_EXECUTION": {
                if (exec.exitCode() == 0 && !exec.timeout()) {
                    return "l'execution aurait du echouer, mais elle a reussi\nsortie : " + oneLine(exec.out());
                }
                if (!exec.all().contains(exp.value())) {
                    return "l'execution a echoue, mais pas avec l'erreur attendue\n"
                            + "attendu : " + exp.value() + "\n"
                            + "obtenu  : " + oneLine(exec.all());
                }
                return null;
            }
            case "DIFFERENT_DE": {
                boolean same = exec.exitCode() == 0 && !exec.timeout()
                        && oneLine(exec.out()).equals(oneLine(exp.value()));
                return same ? "l'execution affiche \"" + oneLine(exp.value()) + "\" alors que la limitation annonce le contraire" : null;
            }
            default: { // ATTENDU
                if (exec.timeout()) {
                    return "l'execution ne se termine pas (plus de " + TIMEOUT_SECONDS + " s)";
                }
                if (exec.exitCode() != 0) {
                    return "l'execution a echoue (code " + exec.exitCode() + ") : " + oneLine(exec.all());
                }
                String expected = oneLine(exp.value());
                String obtained = oneLine(exec.out());
                if (!expected.equals(obtained)) {
                    return "attendu : " + expected + "\nobtenu  : " + obtained;
                }
                return null;
            }
        }
    }

    /** Lit la directive d'en-tête du fichier de test. */
    static Expectation readExpectation(Path file) throws IOException {
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            Matcher m = DIRECTIVE.matcher(line.strip());
            if (m.matches()) {
                return new Expectation(m.group(1), m.group(2).strip());
            }
        }
        return null;
    }

    /** Met tous les nombres/mots d'une sortie sur une seule ligne, séparés par un espace. */
    static String oneLine(String s) {
        return Arrays.stream(s.strip().split("\\s+")).filter(t -> !t.isEmpty()).collect(Collectors.joining(" "));
    }

    static String firstLine(String s) {
        return s.lines().filter(l -> !l.isBlank()).findFirst().orElse("(aucun message)");
    }

    /** Lance une commande, avec un délai maximal, et récupère ses sorties. */
    static Execution run(List<String> cmd, Path dir) throws IOException, InterruptedException {
        Path out = Files.createTempFile(dir, "out", ".tmp");
        Path err = Files.createTempFile(dir, "err", ".tmp");
        Process p = new ProcessBuilder(cmd).directory(dir.toFile())
                .redirectOutput(out.toFile()).redirectError(err.toFile()).start();
        boolean finished = p.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly().waitFor();
        }
        String o = Files.readString(out, StandardCharsets.UTF_8).replace("\r\n", "\n");
        String e = Files.readString(err, StandardCharsets.UTF_8).replace("\r\n", "\n");
        Files.deleteIfExists(out);
        Files.deleteIfExists(err);
        return new Execution(finished ? p.exitValue() : -1, o, e, !finished);
    }

    /** Compile les sources du compilateur dans un dossier temporaire. */
    static Path compileCompiler(Path work) throws IOException {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) {
            System.err.println("Un JDK (et pas seulement un JRE) est necessaire pour lancer les tests.");
            System.exit(2);
        }
        Path classes = work.resolve("classes");
        Files.createDirectories(classes);
        List<String> sources;
        try (Stream<Path> s = Files.walk(ROOT.resolve("src/main/java"))) {
            sources = s.filter(p -> p.toString().endsWith(".java")).map(Path::toString).collect(Collectors.toList());
        }
        List<String> options = new ArrayList<>(List.of("-encoding", "UTF-8", "-d", classes.toString(), "-nowarn"));
        options.addAll(sources);
        int rc = javac.run(null, null, null, options.toArray(new String[0]));
        if (rc != 0) {
            System.err.println("La compilation du compilateur (src/main/java) a echoue.");
            System.exit(2);
        }
        return classes;
    }

    /** Utilise $MSM si défini, sinon compile msm/msm.c avec gcc ou cc. */
    static Path findOrBuildMsm(Path work) throws IOException, InterruptedException {
        String env = System.getenv("MSM");
        if (env != null && !env.isBlank()) {
            return Path.of(env).toAbsolutePath();
        }
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        Path exe = work.resolve(windows ? "msm.exe" : "msm");
        Path src = ROOT.resolve("msm").resolve("msm.c");
        for (String cc : List.of("gcc", "cc", "clang")) {
            try {
                Execution e = run(List.of(cc, "-O2", "-o", exe.toString(), src.toString()), work);
                if (e.exitCode() == 0 && Files.exists(exe)) {
                    return exe;
                }
            } catch (IOException notFound) {
                // compilateur C absent : on essaie le suivant
            }
        }
        System.err.println("Impossible de compiler msm/msm.c (gcc, cc ou clang introuvable).");
        System.err.println("Indiquer un executable msm deja compile avec la variable d'environnement MSM.");
        System.exit(2);
        return null;
    }
}
