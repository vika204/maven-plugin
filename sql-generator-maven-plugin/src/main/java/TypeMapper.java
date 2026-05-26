import java.util.HashMap;
import java.util.Map;

/**
 * Class responsible for mapping Java types to SQL types.
 */

public class TypeMapper {
    private static final Map<String, String> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("Long", "BIGINT");
        TYPE_MAP.put("long", "BIGINT");
        TYPE_MAP.put("String", "VARCHAR(255)");
        TYPE_MAP.put("int", "INTEGER");
        TYPE_MAP.put("Integer", "INTEGER");
        TYPE_MAP.put("boolean", "BOOLEAN");
        TYPE_MAP.put("Boolean", "BOOLEAN");
    }

    public static String mapJavaToSql(String javaType) {
        return TYPE_MAP.getOrDefault(javaType, "TEXT");
    }
}
