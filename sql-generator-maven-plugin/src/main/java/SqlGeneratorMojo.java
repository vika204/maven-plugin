import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * This class is a Maven plugin that generates SQL scripts based on Java entity classes found in the project.
 * it scans the source directory for Java files, parses them to extract table and column information, and then
 * generates a SQL script that is saved to the resources directory.
 */
@Mojo(name = "generate-sql", defaultPhase = LifecyclePhase.COMPILE)
public class SqlGeneratorMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project}", required = true, readonly = true)
    private MavenProject project;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        getLog().info("**************************************************");
        getLog().info("* START SQL GENERATION PLUGIN *");
        getLog().info("**************************************************");

        try {
            EntityScanner scanner = new EntityScanner();

            String srcPath = project.getBasedir() + File.separator + "src" + File.separator + "main" + File.separator + "java";

            List<File> javaFiles = scanner.scanForJavaFiles(srcPath);

            if (javaFiles.isEmpty()) {
                getLog().warn("there is no files in the current directory ");
                return;
            }

            StringBuilder allSqlOutput = new StringBuilder();
            EntityParser parser = new EntityParser();
            int tablesCount = 0;

            for (File file : javaFiles) {

                TableInfo tableInfo = parser.parse(file);
                if (tableInfo.getTableName() == null) continue;


                Map<String, String> columns = tableInfo.getColumns();
                if (columns.isEmpty()) continue;


                allSqlOutput.append("CREATE TABLE ").append(tableInfo.getTableName()).append(" (\n");

                int count = 0;
                for (Map.Entry<String, String> entry : columns.entrySet()) {
                    allSqlOutput.append("    ").append(entry.getKey()).append(" ").append(entry.getValue());

                    if (++count < columns.size()) {
                        allSqlOutput.append(",\n");
                    } else {
                        allSqlOutput.append("\n");
                    }
                }
                allSqlOutput.append(");\n\n");
                tablesCount++;
            }

            if (tablesCount > 0) {
                String resourcesPath = project.getBasedir() + File.separator + "src" + File.separator + "main" + File.separator + "resources";

                File resourcesDir = new File(resourcesPath);

                if (!resourcesDir.exists()) {
                    resourcesDir.mkdirs();
                }

                File outputFile = new File(resourcesDir, "generated.sql");

                try (FileWriter writer = new FileWriter(outputFile)) {
                    writer.write(allSqlOutput.toString());
                }

                getLog().info("**************************************************");
                getLog().info("* SUCCESS: SQL script saved to resources!       *");
                getLog().info("* File: src/main/resources/generated.sql        *");
                getLog().info("* Total tables generated: " + tablesCount + "   *");
                getLog().info("**************************************************");
            } else {
                getLog().info("**************************************************");
                getLog().info("* NO ENTITIES FOUND: No SQL files were created. *");
                getLog().info("**************************************************");
            }

        } catch (IOException e) {
            throw new MojoExecutionException("error writing SQL file to resources", e);
        } catch (Exception e) {
            throw new MojoExecutionException("error during SQL generation", e);
        }
    }
}