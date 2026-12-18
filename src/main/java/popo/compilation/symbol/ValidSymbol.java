package popo.compilation.symbol;

import java.util.HashMap;

public class ValidSymbol {
    public static final HashMap<String, Integer> ValidTypes = new HashMap<>();
    static {
        ValidTypes.put("VARIABLE", 0);
        ValidTypes.put("FUNCTION", 1);
    }
}
