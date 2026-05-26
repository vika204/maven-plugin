import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Class reads a java file, extracts the class name and its private fields, and maps them to SQL types via the typemapper.
 */

public class EntityParser {

    public TableInfo parse(File file) throws IOException {
        TableInfo tableInfo = new TableInfo();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.contains("class ")) {
                    int classIndex = line.indexOf("class ");
                    String afterClass = line.substring(classIndex + 6).trim();
                    String className = afterClass.split("\\{")[0].trim();
                    tableInfo.setTableName(className);
                } else if (line.startsWith("private ") && line.endsWith(";")) {
                    if (line.contains(" static ") || line.contains(" final ")) {
                        continue;
                    }

                    String cleanLine = line.replace("private ", "").replace(";", "").trim();

                    String[] parts = cleanLine.split("\\s+");
                    if (parts.length == 2) {
                        String javaType = parts[0];
                        String fieldName = parts[1];

                        String sqlType = TypeMapper.mapJavaToSql(javaType);
                        tableInfo.addColumn(fieldName, sqlType);
                    }
                }
            }
        }
        return tableInfo;
    }
}
