package cz.cvut.printer_rental.dao;

import cz.cvut.printer_rental.model.Report;
import org.springframework.stereotype.Repository;

@Repository
public class ReportDao extends BaseDao<Report>{
    public ReportDao() {super(Report.class);}
}
