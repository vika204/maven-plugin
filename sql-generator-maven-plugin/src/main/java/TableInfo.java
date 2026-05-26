import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Class represents the structure of a database table
 */
public class TableInfo {
    private String tableName;

    private final Map<String, String> columns = new LinkedHashMap<>();

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public Map<String, String> getColumns() {
        return columns;
    }

    public void addColumn(String fieldName, String sqlType) {
        this.columns.put(fieldName, sqlType);
    }
}