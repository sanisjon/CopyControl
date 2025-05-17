package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.ReportDao;
import cz.cvut.printer_rental.dto.report.ErrorReport;
import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.report.PrinterDataFetchErrorReport;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Report;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ReportService extends AbstractCrudService<Report>{
    private final CustomerService customerService;
    private final ReportDao dao;

    @Autowired
    public ReportService(CustomerService customerService, ReportDao dao) {
        this.customerService = customerService;
        this.dao = dao;
    }

    @Transactional
    public void saveErrorReport(ErrorReport errorReport) {
        Report report = new Report();
        report.setReport(errorReport.getErrorMessage());

        if (errorReport instanceof PrinterDataFetchErrorReport printerReport) {
            Customer customer = customerService.getCustomerByCompanyName(printerReport.customerName());
            report.setCustomer(customer);
        }

        dao.persist(report);
    }

    @Override
    protected BaseDao<Report> selfDao() {return dao;}

    public List<Report> getReportByCustomerId(Integer customerId) {
        Customer customer = customerService.findById(customerId);
        Objects.requireNonNull(customer, "Customer cannot be null");
        return dao.findByCustomer(customer);
    }
}
