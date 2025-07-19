package cz.cvut.printer_rental.config;

import lombok.Getter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
public class OutputDirectoryConfig {
    private final String outputDir;

    /**
     * Initializes the output directory configuration.
     * <p>
     * This constructor determines the output directory based on the following priority:
     * <ol>
     *     <li>Environment variable <code>OUTPUT_DIR</code></li>
     *     <li>System property <code>output.dir</code></li>
     *     <li>Defaults to a folder named <code>InvoiceOutput</code> in the user's current working directory</li>
     * </ol>
     * If the resolved directory does not exist, it will attempt to create it.
     *
     * @throws RuntimeException if the output directory cannot be created
     */
    public OutputDirectoryConfig() {
        String env = System.getenv("OUTPUT_DIR");
        String sys = System.getProperty("output.dir");

        this.outputDir = (env != null && !env.isEmpty()) ? env :
                (sys != null && !sys.isEmpty()) ? sys :
                        Paths.get(System.getProperty("user.dir"), "InvoiceOutput").toString();

        try {
            Path path = Paths.get(outputDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Nepodařilo se vytvořit výstupní složku: " + outputDir, e);
        }
    }
}
