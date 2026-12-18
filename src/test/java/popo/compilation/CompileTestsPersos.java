package popo.compilation;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Tests personnels, qui vérifient chaque point du RAPPORT.md (parties 1 à 6).
 * Ils sont lancés par Maven (mvn test), après ceux de {@link CompileTests}.
 *
 * Les fichiers de tests sont dans src/test/resources/ressources-tests-persos :
 *   - c-files/            : les tests lancés par défaut ;
 *   - apres_corrections/  : les tests qui vérifient les corrections proposées dans COORECTIONS_CLAUD.md.
 *                           Ils échouent tant que les corrections ne sont pas appliquées : ils ne sont donc lancés
 *                           que sur demande, avec   mvn test -DapresCorrections=true
 *
 * Pour ne lancer que les tests dont le chemin contient un texte :   mvn test -Dpersos.filter=boucles
 *
 * Chaque fichier .c décrit son résultat attendu dans des commentaires d'en-tête :
 *   // ATTENDU : 1 2 3             -> compilation et exécution réussies, debug affiche 1 puis 2 puis 3
 *   // ATTENDU :                   -> compilation et exécution réussies, rien n'est affiché
 *   // ERREUR_COMPILATION : SyntaxException | texte
 *                                  -> le compilateur doit échouer en levant une exception de ce type (nom simple de la
 *                                     classe, obligatoire), avec un message contenant "texte"
 *   // ERREUR_EXECUTION : texte    -> la compilation réussit, mais msm doit échouer (message contenant "texte")
 *   // DIFFERENT_DE : 1 2 3        -> la compilation réussit, mais l'exécution ne doit PAS afficher 1 2 3
 */
public class CompileTestsPersos {

    private static final Path ROOT = Path.of("").toAbsolutePath();
    private static final Path MSM_DIR = ROOT.resolve("msm");

    /** Répertoire (dans src/test/resources) contenant c-files et apres_corrections */
    private static final String PERSOS_RESOURCES = "/ressources-tests-persos";

    /** Durée maximale, en secondes, de la compilation d'un fichier ou de son exécution sur msm */
    private static final long TIMEOUT_SECONDS = 15;

    private static final Pattern DIRECTIVE = Pattern.compile(
            "^//\\s*(ATTENDU|ERREUR_COMPILATION|ERREUR_EXECUTION|DIFFERENT_DE)\\s*:(.*)$");

    /** Première ligne d'une exception non rattrapée : Exception in thread "main" popo.x.SyntaxException: message */
    private static final Pattern UNCAUGHT_EXCEPTION = Pattern.compile(
            "^Exception in thread \"[^\"]*\" ([\\w.$]+)(?::[ ]?(.*))?$", Pattern.MULTILINE);

    /** Résultat d'un sous-processus */
    private record Execution(int exitCode, String out, String err, boolean timeout) {
        String all() { return out + err; }
    }

    /**
     * Résultat attendu d'un test
     * @param kind ATTENDU, ERREUR_COMPILATION, ERREUR_EXECUTION ou DIFFERENT_DE
     * @param value le texte qui suit la directive (pour ERREUR_COMPILATION : le message, sans le type)
     * @param exception le type d'exception attendu (nom simple de la classe), ou null s'il n'est pas donné
     */
    private record Expectation(String kind, String value, String exception) {}

    /** Au début de ERREUR_COMPILATION : le type de l'exception attendue, puis " | ", puis le message attendu */
    private static final Pattern TYPED_ERROR = Pattern.compile("^(\\w+)\\s*\\|\\s*(.*)$");

    // ------------------------------------------------------------------------------------------------------------
    // Génération des tests
    // ------------------------------------------------------------------------------------------------------------

    /** Les tests du dossier c-files */
    @TestFactory
    Stream<DynamicTest> cFiles() throws IOException, URISyntaxException {
        return generateTests("c-files");
    }

    /** Les tests du dossier apres_corrections, uniquement sur demande (mvn test -DapresCorrections=true) */
    @TestFactory
    @EnabledIfSystemProperty(named = "apresCorrections", matches = "true")
    Stream<DynamicTest> apresCorrections() throws IOException, URISyntaxException {
        return generateTests("apres_corrections");
    }

    /**
     * Crée un test par fichier .c d'un sous-dossier de ressources-tests-persos
     * @param folder le nom du sous-dossier (c-files ou apres_corrections)
     * @return les tests, dans l'ordre alphabétique des chemins
     * @throws IOException en cas d'erreur lors du parcours des fichiers
     * @throws URISyntaxException si le dossier n'est pas trouvé ou est sur un chemin avec un caractère invalide
     */
    private Stream<DynamicTest> generateTests(String folder) throws IOException, URISyntaxException {
        var url = getClass().getResource(PERSOS_RESOURCES + "/" + folder);
        if (url == null) {
            throw new IOException("Dossier introuvable dans les ressources de test : " + PERSOS_RESOURCES + "/" + folder);
        }
        Path dir = Path.of(url.toURI());
        String filter = System.getProperty("persos.filter", "");

        List<Path> files;
        try (Stream<Path> s = Files.walk(dir)) {
            files = s.filter(p -> p.toString().endsWith(".c") && Files.isRegularFile(p))
                    .filter(p -> dir.relativize(p).toString().contains(filter))
                    .sorted()
                    .collect(Collectors.toList());
        }

        return files.stream().map(file -> DynamicTest.dynamicTest(
                folder + "/" + dir.relativize(file).toString().replace('\\', '/'),  // nom du test
                () -> check(file)));                                                // ce que doit exécuter le test
    }

    // ------------------------------------------------------------------------------------------------------------
    // Exécution d'un test
    // ------------------------------------------------------------------------------------------------------------

    /**
     * Compile le fichier passé en paramètre, l'exécute sur msm si besoin, et échoue si le résultat n'est pas
     * conforme à l'en-tête du fichier
     * @param file le chemin du fichier à compiler
     * @throws IOException en cas d'erreur de communication avec un sous-processus
     * @throws InterruptedException en cas d'interruption inattendue d'un sous-processus
     */
    private void check(Path file) throws IOException, InterruptedException {
        Expectation exp = readExpectation(file);
        if (exp == null) {
            fail("Aucune directive ATTENDU / ERREUR_COMPILATION / ERREUR_EXECUTION / DIFFERENT_DE dans l'en-tête de " + file.getFileName());
        }

        Path work = Files.createTempDirectory("compile-tests-persos");
        try {
            // 1. Compilation avec Main dans une JVM séparée (le compilateur a des champs statiques)
            Execution comp = run(List.of(
                    Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                    "-cp", System.getProperty("java.class.path"),
                    "popo.compilation.Main", file.toAbsolutePath().toString()), ROOT, work);

            if (exp.kind().equals("ERREUR_COMPILATION")) {
                checkCompilationError(exp, comp);
                return;
            }

            if (comp.timeout() || comp.exitCode() != 0) {
                fail("La compilation a échoué alors qu'elle aurait dû réussir : " + firstLine(comp.err()));
            }

            // 2. Exécution du code machine sur msm
            Path asm = work.resolve("programme.txt");
            Files.writeString(asm, comp.out());
            Execution exec = run(List.of(MSM_DIR.resolve("msm.exe").toString(), asm.toString()), MSM_DIR, work);

            switch (exp.kind()) {
                case "ERREUR_EXECUTION" -> checkExecutionError(exp, exec);
                case "DIFFERENT_DE" -> {
                    boolean same = exec.exitCode() == 0 && !exec.timeout()
                            && oneLine(exec.out()).equals(oneLine(exp.value()));
                    if (same) {
                        fail("L'exécution affiche \"" + oneLine(exp.value()) + "\" alors que la limitation annonce le contraire");
                    }
                }
                default -> { // ATTENDU
                    if (exec.timeout()) {
                        fail("L'exécution ne se termine pas (plus de " + TIMEOUT_SECONDS + " s)");
                    }
                    if (exec.exitCode() != 0) {
                        fail("L'exécution a échoué (code " + exec.exitCode() + ") : " + oneLine(exec.all()));
                    }
                    String expected = oneLine(exp.value());
                    String obtained = oneLine(exec.out());
                    if (!expected.equals(obtained)) {
                        fail("Sortie msm différente\nattendu : " + expected + "\nobtenu  : " + obtained);
                    }
                }
            }
        } finally {
            deleteRecursively(work);
        }
    }

    /**
     * Vérifie qu'une compilation a bien échoué avec le bon type d'exception et le bon message.
     * Le type et le message sont lus sur la première ligne de l'exception non rattrapée, et non dans toute la sortie
     * d'erreur : sinon, un texte attendu pourrait être trouvé par hasard dans la pile d'appels Java.
     * @param exp le résultat attendu
     * @param comp le résultat de la compilation
     */
    private void checkCompilationError(Expectation exp, Execution comp) {
        if (comp.timeout()) {
            fail("La compilation ne se termine pas (plus de " + TIMEOUT_SECONDS + " s)");
        }
        if (comp.exitCode() == 0) {
            fail("La compilation aurait dû échouer (erreur attendue : \"" + exp.value() + "\"), mais elle a réussi");
        }

        Matcher m = UNCAUGHT_EXCEPTION.matcher(comp.err());
        if (!m.find()) {
            fail("La compilation a échoué (code " + comp.exitCode() + "), mais sans exception Java reconnaissable : "
                    + firstLine(comp.err()));
        }
        String type = m.group(1).substring(m.group(1).lastIndexOf('.') + 1);
        String message = m.group(2) == null ? "" : m.group(2);

        List<String> problems = new ArrayList<>();
        if (exp.exception() == null) {
            problems.add("type d'exception manquant dans l'en-tête : écrire « // ERREUR_COMPILATION : <type> | <message> »");
        } else if (!exp.exception().equals(type)) {
            problems.add("mauvais type d'exception : attendu " + exp.exception() + ", obtenu " + type);
        }
        if (!message.contains(exp.value())) {
            problems.add("mauvais message : attendu un message contenant \"" + exp.value() + "\"");
        }
        if (!problems.isEmpty()) {
            fail(String.join("\n", problems) + "\nobtenu : " + type + ": " + message);
        }
    }

    /**
     * Vérifie que l'exécution sur msm a bien échoué avec le bon message
     * @param exp le résultat attendu
     * @param exec le résultat de l'exécution
     */
    private void checkExecutionError(Expectation exp, Execution exec) {
        if (exec.exitCode() == 0 && !exec.timeout()) {
            // Une division entière par zéro plante msm sur x86 (SIGFPE), mais renvoie 0 sur ARM64 : ce n'est pas un défaut du compilateur
            boolean arm = Arrays.asList("aarch64", "arm64").contains(System.getProperty("os.arch"));
            assumeFalse(arm && exp.value().isEmpty(),
                    "msm ne plante pas sur ce processeur (" + System.getProperty("os.arch") + ") : sortie " + oneLine(exec.out()));
            fail("L'exécution aurait dû échouer, mais elle a réussi\nsortie : " + oneLine(exec.out()));
        }
        if (!exec.all().contains(exp.value())) {
            fail("L'exécution a échoué, mais pas avec l'erreur attendue\nattendu : " + exp.value() + "\nobtenu  : " + oneLine(exec.all()));
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Utilitaires
    // ------------------------------------------------------------------------------------------------------------

    /**
     * Lit les directives de l'en-tête d'un fichier de test
     * @param file le fichier de test
     * @return le résultat attendu, ou null si le fichier ne contient aucune directive de résultat
     * @throws IOException en cas d'erreur de lecture du fichier
     */
    private static Expectation readExpectation(Path file) throws IOException {
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            Matcher m = DIRECTIVE.matcher(line.strip());
            if (!m.matches()) continue;

            String kind = m.group(1);
            String value = m.group(2).strip();
            String exception = null;
            if (kind.equals("ERREUR_COMPILATION")) {
                Matcher typed = TYPED_ERROR.matcher(value);
                if (typed.matches()) {
                    exception = typed.group(1);
                    value = typed.group(2).strip();
                }
            }
            return new Expectation(kind, value, exception);
        }
        return null;
    }

    /** Met tous les nombres/mots d'une sortie sur une seule ligne, séparés par un espace. */
    private static String oneLine(String s) {
        return Arrays.stream(s.strip().split("\\s+")).filter(t -> !t.isEmpty()).collect(Collectors.joining(" "));
    }

    /** Première ligne non vide d'un texte. */
    private static String firstLine(String s) {
        return s.lines().filter(l -> !l.isBlank()).findFirst().orElse("(aucun message)");
    }

    /**
     * Lance une commande, avec un délai maximal, et récupère ses sorties.
     * Les sorties passent par des fichiers temporaires plutôt que par des tubes : le processus ne peut pas être
     * bloqué par un tube plein pendant qu'on attend sa fin.
     * @param cmd la commande exécutée par le processus
     * @param workDir le répertoire dans lequel la commande s'exécutera
     * @param tmpDir le répertoire des fichiers temporaires
     * @return le code de sortie et les sorties de la commande
     */
    private static Execution run(List<String> cmd, Path workDir, Path tmpDir) throws IOException, InterruptedException {
        Path out = Files.createTempFile(tmpDir, "out", ".tmp");
        Path err = Files.createTempFile(tmpDir, "err", ".tmp");
        Process p = new ProcessBuilder(cmd).directory(workDir.toFile())
                .redirectOutput(out.toFile()).redirectError(err.toFile()).start();
        boolean finished = p.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly().waitFor();
        }
        String o = Files.readString(out, StandardCharsets.UTF_8).replace("\r\n", "\n");
        String e = Files.readString(err, StandardCharsets.UTF_8).replace("\r\n", "\n");
        return new Execution(finished ? p.exitValue() : -1, o, e, !finished);
    }

    /** Supprime un dossier temporaire et son contenu, sans échouer si une suppression est impossible. */
    private static void deleteRecursively(Path dir) {
        try (Stream<Path> s = Files.walk(dir)) {
            s.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException ignored) {
            // dossier temporaire : sans importance
        }
    }
}
