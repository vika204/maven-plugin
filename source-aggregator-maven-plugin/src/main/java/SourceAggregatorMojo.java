import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.*;
import java.util.List;

/**
 * This class is a Maven plugin that aggregates all Java source files in the project into a single text file.
 * It scans the source directory for Java files, reads their content, and writes it to a one file named all-sources.txt.
 */
@Mojo(name = "aggregate-sources", defaultPhase = LifecyclePhase.COMPILE)
public class SourceAggregatorMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project}", required = true, readonly = true)
    private MavenProject project;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        try {
            EntityScanner scanner = new EntityScanner();
            String srcPath = project.getBasedir() + File.separator + "src" + File.separator + "main" + File.separator + "java";

            List<File> javaFiles = scanner.scanForJavaFiles(srcPath);

            if (javaFiles.isEmpty()) {
                getLog().warn("No Java source files found in " + srcPath);
                return;
            }

            String targetPath = project.getBasedir() + File.separator + "src" + File.separator + "main" + File.separator + "resources";
            File targetDir = new File(targetPath);
            if (!targetDir.exists()) {
                targetDir.mkdirs();
            }

            File outputFile = new File(targetDir, "all-sources.txt");

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
                for (File javaFile : javaFiles) {
                    writer.write("==================================================\n");
                    writer.write(" FILE: " + javaFile.getName() + "\n");
                    writer.write(" PATH: " + javaFile.getAbsolutePath() + "\n");
                    writer.write("==================================================\n\n");

                    try (BufferedReader reader = new BufferedReader(new FileReader(javaFile))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            writer.write(line);
                            writer.newLine();
                        }
                    }
                    writer.write("\n\n");
                }
            }

            getLog().info("SUCCESS: All Java code aggregated into target/all-sources.txt");

        } catch (IOException e) {
            throw new MojoExecutionException("Error during source code aggregation", e);
        }
    }
}