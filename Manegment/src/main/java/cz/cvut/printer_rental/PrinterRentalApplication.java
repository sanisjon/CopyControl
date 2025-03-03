package cz.cvut.printer_rental;

//import cz.cvut.printer_rental.config.PathConfigRecord;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
//@EnableConfigurationProperties(PathConfigRecord.class)
public class
PrinterRentalApplication {

  public static void main(String[] args) {
    SpringApplication.run(PrinterRentalApplication.class, args);
  }
}
