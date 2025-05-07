package cz.cvut.printer_rental.config;

import java.nio.file.Paths;

public class OutputDirectoryConfig {
    private final String outputDir;

    public OutputDirectoryConfig() {
        String env = System.getenv("OUTPUT_DIR");
        String sys = System.getProperty("output.dir");

        this.outputDir = (env != null && !env.isEmpty()) ? env :
                (sys != null && !sys.isEmpty()) ? sys :
                        Paths.get(System.getProperty("user.dir"), "InvoiceOutput").toString();
    }

    public String getOutputDir() {
        System.out.println("outputDir: " + outputDir);
        return outputDir;
    }
}
