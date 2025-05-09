package cz.cvut.printer_rental.config;

import lombok.Getter;

import java.nio.file.Paths;

@Getter
public class OutputDirectoryConfig {
    private final String outputDir;

    public OutputDirectoryConfig() {
        String env = System.getenv("OUTPUT_DIR");
        String sys = System.getProperty("output.dir");

        this.outputDir = (env != null && !env.isEmpty()) ? env :
                (sys != null && !sys.isEmpty()) ? sys :
                        Paths.get(System.getProperty("user.dir"), "InvoiceOutput").toString();
    }
}
