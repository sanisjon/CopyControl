package cz.cvut.printer_rental.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PrinterDataRequest {
    @JsonProperty("user_name")
    private String customerName;
    @JsonProperty("printer_ip_address")
    private String printerIp;
    @JsonProperty("cyan_toner_level")
    private int cyanTonerLevel;
    @JsonProperty("magenta_toner_level")
    private int magentaTonerLevel;
    @JsonProperty("yellow_toner_level")
    private int yellowTonerLevel;
    @JsonProperty("black_toner_level")
    private int blackTonerLevel;
    @JsonProperty("black_count")
    private int blackCount;
    @JsonProperty("white_count")
    private int whiteCount;

    @Override
    public String toString() {
        return "PrinterDataRequest {\n" +
                "  customerName='" + customerName + "',\n" +
                "  printerIp='" + printerIp + "',\n" +
                "  cyanTonerLevel=" + cyanTonerLevel + ",\n" +
                "  magentaTonerLevel=" + magentaTonerLevel + ",\n" +
                "  yellowTonerLevel=" + yellowTonerLevel + ",\n" +
                "  blackTonerLevel=" + blackTonerLevel + ",\n" +
                "  blackCount=" + blackCount + ",\n" +
                "  whiteCount=" + whiteCount + "\n" +
                '}';
    }

}
