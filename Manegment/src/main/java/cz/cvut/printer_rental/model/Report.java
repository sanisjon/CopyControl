package cz.cvut.printer_rental.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


@Table(name = "REPORTS")
@Getter
@Setter
@Entity
@NamedQueries({
        @NamedQuery(name = "Report.findByCustomer", query = "SELECT r FROM Report r WHERE r.customer = :customer")
})
public class Report extends AbstractEntity{

    @ManyToOne(optional = true)
    private Customer customer;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String report;

    @Column(nullable = false)
    private LocalDateTime time;

    public Report() {
        this.time = LocalDateTime.now();
    }

    public Report(Customer customer, String report) {
        if (report == null || report.isBlank()) {
            throw new IllegalArgumentException("Report content cannot be null or blank.");
        }
        this.customer = customer;
        this.report = report;
        this.time = LocalDateTime.now();
    }

    // Optional: formatted time
    public String getFormattedTime() {
        return time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"));
    }
}
