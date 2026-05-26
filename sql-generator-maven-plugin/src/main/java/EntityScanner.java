import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Class scans a directory for Java files and returns a list of found files.
 */
public class EntityScanner {

    public List<File> scanForJavaFiles(String path) {
        List<File> foundFiles = new ArrayList<>();
        File directory = new File(path);

        scanRecursive(directory, foundFiles);
        return foundFiles;
    }

    private void scanRecursive(File currentFile, List<File> foundFiles) {
        if (currentFile == null || !currentFile.exists()) {
            return;
        }

        if (currentFile.isDirectory()) {
            File[] files = currentFile.listFiles();
            if (files != null) {
                for (File file : files) {
                    scanRecursive(file, foundFiles);
                }
            }
        } else if (currentFile.isFile() && currentFile.getName().endsWith(".java")) {
            foundFiles.add(currentFile);
        }
    }
}
