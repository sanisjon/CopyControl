package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.Report;
import java.time.LocalDateTime;

public record ReportDTO(
        Integer id,
        String customerName,
        Integer customerId,
        String report,
        LocalDateTime time
) {
    public ReportDTO(Report report) {
        this(
            report.getId(),
            report.getCustomer() != null ? report.getCustomer().getName() : null,
            report.getCustomer() != null ? report.getCustomer().getId() : null,
            report.getReport() != null ? report.getReport() : null,
            report.getTime()
        );
    }
}
