package cz.cvut.printer_rental.PDFGenerator;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.layout.font.FontProvider;
import cz.cvut.printer_rental.config.OutputDirectoryConfig;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.model.PrinterStateCopy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class PDFGenerator {
    private static final DecimalFormat df = new DecimalFormat("0.00");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Logger logger = LoggerFactory.getLogger(PDFGenerator.class);

    private final OutputDirectoryConfig outputDirectoryConfig;
    private final String OUTPUT_DIR;

    private static final String SOURCE_FILE = "/InvoiceTemplate.html";
    private static final String PRINTER_TABLE_TEMPLATE = "/PrinterInvoiceTable";

    @Autowired
    public PDFGenerator(OutputDirectoryConfig outputDirectoryConfig) {
        this.outputDirectoryConfig = outputDirectoryConfig;
        this.OUTPUT_DIR = outputDirectoryConfig.getOutputDir(); // už je k dispozici
    }

    public void generatePDF(Invoice invoice) {
        try {
            logger.info("Generating PDF...{}", invoice.getInvoiceNumber());

            String HTMLTemplate = LoadTemplate();

            String fillCustomerData = fillCustomerData(HTMLTemplate,invoice);

            String fillRows = fillRows(fillCustomerData,makeRows(invoice));

            String fillTables = fillTables(fillRows,makeTables(invoice));

            String pdfPath = OUTPUT_DIR + "/Invoice_" + invoice.getInvoiceNumber() + ".pdf";

            convertHTMLToPDF(fillTables, pdfPath);

//            signPDF(pdfPath, OUTPUT_DIR + "/Signed_Invoice_" + invoice.getInvoiceNumber() + ".pdf");


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private static String LoadTemplate() throws IOException {
        // Load HTML template as a resource from classpath
        InputStream inputStream = PDFGenerator.class.getResourceAsStream(SOURCE_FILE);
        if (inputStream == null) {
            throw new IOException("Template file not found: " + SOURCE_FILE);
        }
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
    private static String replaceData(String template, Map<String, Object> valueMap) {
        for (Map.Entry<String, Object> entry : valueMap.entrySet()) {
            template = template.replace(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return template;
    }

    private static String fillCustomerData(String template, Invoice invoice) {
        return replaceData(template, getCustomerValueMap(invoice));
    }
    private static  Map<String, Object> getCustomerValueMap(Invoice invoice) {
        Objects.requireNonNull(invoice);
        Map<String, Object> valueMap = new HashMap<>();
        try {
//            INVOICE DATE INFO
            valueMap.put("<--DaVy-->", invoice.getDateOfCreation().format(DATE_TIME_FORMATTER));
            valueMap.put("<--DaSp-->", invoice.getDateOfCreation().toLocalDate().plusDays(14).format(DATE_TIME_FORMATTER));
            valueMap.put("<--DUZP-->", invoice.getDateOfCreation().format(DATE_TIME_FORMATTER));
//            RECEIVER INFO
            valueMap.put("<--CustomerName-->", invoice.getCustomer().getName());
            valueMap.put("<--CustomerAddressStreet-->", invoice.getCustomer().getAddress().getStreet());
            valueMap.put("<--CustomerAddressPSCCity-->", invoice.getCustomer().getAddress().getPostalCode()+invoice.getCustomer().getAddress().getCity());
            valueMap.put("<--DIC-->", (invoice.getCustomer().getDic()!=null) ? invoice.getCustomer().getDic() : "---");
            valueMap.put("<--IC-->", (invoice.getCustomer().getIco()!=null) ? invoice.getCustomer().getIco() : "---");
//            INVOICE NUMBER
            valueMap.put("<--CF-->", invoice.getInvoiceNumber());
//            DESCRIPTION
            valueMap.put("<--orderDescription-->", "Pronájem tiskáren");
//            PRICE
            valueMap.put("<--CenaBezDPH-->", df.format(invoice.getTotalPrice())+",-");
            valueMap.put("<--DPH-->", df.format(invoice.getTotalPrice()*0.21)+",-");
            valueMap.put("<--CenaCelkem-->", df.format(invoice.getTotalPrice()+(invoice.getTotalPrice()*0.21))+",-");
        }catch (Exception e) {
            e.printStackTrace();
        }
        return valueMap;
    };

    private static String fillRows (String template, String rows ) {
        template = template.replace("<--tableBody-->", rows);
        return template;
    }
    private static String makeRows(Invoice invoice) {
        List<PrinterStateCopy> prinerCopyList = invoice.getPrinterStateCopies();
        if (prinerCopyList.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        DecimalFormat df = new DecimalFormat("#.00");
        for (PrinterStateCopy printerCopy : prinerCopyList) {
            sb.append(makeRow(printerCopy));
        }
        return sb.toString();
    }
    private static String makeRow(PrinterStateCopy printerCopy) {
        String printerName = "Stroj "+printerCopy.getPrinter().getSerialNumber();
        if (printerCopy.getPrinter().getPrinterModel() != null) {
            printerName = printerCopy.getPrinter().getPrinterModel().getModelName();
        }

        return "<tr>" +
                "<td> Pronájem " + printerName + "</td>" +
                "<td>1</td>" +
                "<td>1</td>" +
                "<td></td>" +
                "<td>" + df.format(printerCopy.getTotalPrice()) + ",-</td>" +
                "</tr>";
    }


    private static String fillTables (String template, String tables) {
        template = template.replace("<--PrintersTables-->", tables);
        return template;
    }
    private static String makeTables(Invoice invoice) throws IOException {
        List<PrinterStateCopy> prinerCopyList = invoice.getPrinterStateCopies();
        if (prinerCopyList.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String tableTemplate = LoadTableTemplate();
        for (PrinterStateCopy printerCopy : prinerCopyList) {
            sb.append(makeTable(printerCopy, tableTemplate));
        }
        return sb.toString();
    }
    private static String makeTable(PrinterStateCopy printerCopy, String tableTemplate) throws IOException {
        return replaceData(tableTemplate, getPrinterTableMap(printerCopy));
    }

    private static String LoadTableTemplate() throws IOException {
        InputStream inputStream = PDFGenerator.class.getResourceAsStream(PRINTER_TABLE_TEMPLATE);
        if (inputStream == null) {
            throw new IOException("Template file not found: " + PRINTER_TABLE_TEMPLATE);
        }
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
    private static Map<String,Object> getPrinterTableMap(PrinterStateCopy printerStateCopy) {
        Objects.requireNonNull(printerStateCopy);
        Map<String, Object> valueMap = new HashMap<>();
        try {
            String printerName = "Stroj "+printerStateCopy.getPrinter().getSerialNumber();
            if (printerStateCopy.getPrinter().getPrinterModel() != null) {
                printerName = printerStateCopy.getPrinter().getPrinterModel().getModelName();
            }
//            NAME
            valueMap.put("<--PrinterName-->",printerName);
//            COLOR
            valueMap.put("<--ColorStateSTART-->", printerStateCopy.getNumOfColorCopy());
            valueMap.put("<--ColorStateEND-->", printerStateCopy.getCurrentNumOfColorCopy());
            valueMap.put("<--ColorDiff-->", printerStateCopy.getCurrentNumOfColorCopy() - printerStateCopy.getNumOfColorCopy());
            valueMap.put("<--ColorPricePerCopy-->", df.format(printerStateCopy.getColorPricePerCopy()));
            valueMap.put("<--ColorTotalPrice-->", (df.format((printerStateCopy.getCurrentNumOfColorCopy() - printerStateCopy.getNumOfColorCopy())*printerStateCopy.getColorPricePerCopy())));
//            BW
            valueMap.put("<--BWStateSTART-->", printerStateCopy.getNumOfBWCopy());
            valueMap.put("<--BWStateEND-->", printerStateCopy.getCurrentNumOfBWCopy());
            valueMap.put("<--BWDiff-->", printerStateCopy.getCurrentNumOfBWCopy() - printerStateCopy.getNumOfBWCopy());
            valueMap.put("<--BWPricePerCopy-->", df.format(printerStateCopy.getBwPricePerCopy()));
            valueMap.put("<--BWTotalPrice-->", df.format((printerStateCopy.getCurrentNumOfBWCopy() -printerStateCopy.getNumOfBWCopy())* printerStateCopy.getBwPricePerCopy()));
//            RENT
            valueMap.put("<--rentPrice-->", df.format(printerStateCopy.getRentPrice()));
            valueMap.put("<--totalRentPrice-->",df.format(printerStateCopy.getRentPrice()*3));
        }catch (Exception e) {
            e.printStackTrace();
        }
        return valueMap;
    }




    private static void convertHTMLToPDF(String filledHTML, String outputPath) throws IOException {
        try {
            FileOutputStream outputStream = new FileOutputStream(outputPath);
            ConverterProperties properties = new ConverterProperties();
            FontProvider fontProvider = new FontProvider();
            fontProvider.addStandardPdfFonts();
//            fontProvider.addFont("C:/Windows/Fonts/Calibri/calibri.ttf"); // Specify the path to your font
            fontProvider.addFont("C:/Windows/Fonts/DejaVuSans.ttf");
            properties.setFontProvider(fontProvider);
            properties.setBaseUri("file:/C:/IdeaProjects/Copy_Control/Manegment/src/main/resources/");
            properties.setCharset("UTF-8");
            HtmlConverter.convertToPdf(filledHTML, outputStream, properties);
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}
