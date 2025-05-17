package cz.cvut.printer_rental.dao;

import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Report;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
public class ReportDao extends BaseDao<Report>{
    public ReportDao() {super(Report.class);}

    public List<Report> findByCustomer(Customer customer) {
        Objects.requireNonNull(customer);
        return em.createNamedQuery("Report.findByCustomer", Report.class).setParameter("customer", customer).getResultList();
    }
}
