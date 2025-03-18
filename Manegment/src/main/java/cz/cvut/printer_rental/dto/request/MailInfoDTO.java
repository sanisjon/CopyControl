package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.QuarterYear;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MailInfoDTO {
    private String customerMail;
    private String timePeriod;
    private Integer invoiceId;
}

