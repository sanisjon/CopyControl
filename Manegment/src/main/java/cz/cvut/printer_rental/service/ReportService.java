package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.ReportDao;
import cz.cvut.printer_rental.dto.report.ErrorReport;
import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.report.PrinterDataFetchErrorReport;
import cz.cvut.printer_rental.exception.CustomerNotFoundException;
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

    /**
     * Saves an error report to the database. If the provided error report is an instance of
     * {@link PrinterDataFetchErrorReport}, it attempts to associate the report with the related customer
     * based on the provided customer name. If no matching customer is found, a {@link CustomerNotFoundException}
     * is thrown.
     *
     * @param errorReport The error report to be saved. This can be a general error report or a specific type
     *                    such as*/
    @Transactional
    public void saveErrorReport(ErrorReport errorReport) {
        Report report = new Report();
        report.setReport(errorReport.getErrorMessage());

        if (errorReport instanceof PrinterDataFetchErrorReport printerReport) {
            Customer customer = customerService.getCustomerByCompanyName(printerReport.customerName());
            if (customer == null) {
                customer = customerService.getCustomerByEmail(printerReport.customerName());
                if (customer == null) {
                    throw new CustomerNotFoundException(printerReport.customerName());
                }
            }

            report.setCustomer(customer);
        }

        dao.persist(report);
    }

    /**
     * Provides access to the Data Access Object (DAO) managing {@link Report} entities.
     *
     * @return the {@link BaseDao} instance for the {@link Report} entity.
     */
    @Override
    protected BaseDao<Report> selfDao() {return dao;}

    /**
     * Retrieves a list of reports associated with a specific customer.
     *
     * @param customerId the unique identifier of the customer whose reports are to be retrieved;
     *                   must not be null.
     * @*/
    public List<Report> getReportByCustomerId(Integer customerId) {
        Customer customer = customerService.findById(customerId);
        Objects.requireNonNull(customer, "Customer cannot be null");
        return dao.findByCustomer(customer);
    }
}
