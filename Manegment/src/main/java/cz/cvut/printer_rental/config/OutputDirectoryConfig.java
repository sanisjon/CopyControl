package cz.cvut.printer_rental.config;

import lombok.Getter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
public class OutputDirectoryConfig {
    private final String outputDir;

//    public OutputDirectoryConfig() {
//        String env = System.getenv("OUTPUT_DIR");
//        String sys = System.getProperty("output.dir");
//
//        this.outputDir = (env != null && !env.isEmpty()) ? env :
//                (sys != null && !sys.isEmpty()) ? sys :
//                        Paths.get(System.getProperty("user.dir"), "InvoiceOutput").toString();
//    }

    public OutputDirectoryConfig() {
        String env = System.getenv("OUTPUT_DIR");
        String sys = System.getProperty("output.dir");

        this.outputDir = (env != null && !env.isEmpty()) ? env :
                (sys != null && !sys.isEmpty()) ? sys :
                        Paths.get(System.getProperty("user.dir"), "InvoiceOutput").toString();

        // 🛠️ Zajistí vytvoření výstupní složky, pokud neexistuje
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
