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
import java.math.BigDecimal;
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
        this.OUTPUT_DIR = outputDirectoryConfig.getOutputDir();
    }

    /**
     * Generates a PDF file based on the provided invoice details.
     * The method processes an HTML template, fills it with customer data,
     * rows, and tables derived from the invoice details, and converts the
     * resulting HTML into a PDF file saved to a specific location.
     *
     * @param invoice The invoice object containing the data required to generate the PDF.
     *                It must include information such as invoice number, customer details,
     *                printer state copies, and other relevant fields.
     *
     * @throws RuntimeException If an I/O operation fails during the PDF generation process.
     */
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


    /**
     * Loads the HTML template file from the classpath as a resource.
     * <p>
     * The template file is retrieved using the specified resource path defined by the {@code SOURCE_FILE} field
     * in the class. This method reads the content of the file as a UTF-8 string.
     * </p>
     *
     * @return The content of the HTML template as a String.
     * @throws IOException if the template file is not found or an error occurs during reading.
     */
    private static String LoadTemplate() throws IOException {
        // Load HTML template as a resource from classpath
        InputStream inputStream = PDFGenerator.class.getResourceAsStream(SOURCE_FILE);
        if (inputStream == null) {
            throw new IOException("Template file not found: " + SOURCE_FILE);
        }
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
    /**
     * Replaces placeholders in a given template string with corresponding values from a map.
     * <p>
     * This method iterates through the entries of the provided map and replaces all occurrences
     * of each key in the template with the string representation of its associated value.
     * </p>
     *
     * @param template the template string containing placeholders to be replaced
     * @param valueMap a map containing key-value pairs where keys represent placeholders in the template,
     *                 and values are the corresponding replacements
     * @return a string with all placeholders in the template replaced with their corresponding values from the map
     */
    private static String replaceData(String template, Map<String, Object> valueMap) {
        for (Map.Entry<String, Object> entry : valueMap.entrySet()) {
            template = template.replace(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return template;
    }

    /**
     * Populates a given HTML template with customer-specific data from an invoice.
     * This method replaces placeholders in the template with actual values retrieved
     * from the provided invoice object by utilizing customer-related data mapping.
     *
     * @param template the HTML template containing placeholders to be replaced.
     * @param invoice  the {@code Invoice} object containing the customer and related data
     *                 used to populate the template.
     * @return a {@code String} containing the HTML template with customer-specific data
     *         filled in the corresponding placeholders.
     */
    private static String fillCustomerData(String template, Invoice invoice) {
        return replaceData(template, getCustomerValueMap(invoice));
    }
    /**
     * Generates a map of customer-related values extracted from the provided {@code Invoice} object.
     * The map includes details such as invoice dates, customer information, invoice number, description,
     * and calculated price details like subtotal, tax, and total cost.
     *
     * @param invoice the {@code Invoice} object from which customer and invoice information will be fetched.
     *                This parameter must not be {@code null}.
     * @return a {@code Map<String, Object>} containing keys and corresponding values derived from the
     *         provided invoice. If an error occurs during processing, an empty map is returned.
     *         The map includes:
     *         <ul>
     *            <li>Invoice Dates: Creation date, due date, and other related date fields.</li>
     *            <li>Customer Details: Name, address, tax identifier (DIC), company registration number (IC), etc.</li>
     *            <li>Invoice Number and Description.</li>
     *            <li>Price Information: Subtotal, tax amount, and total price formatted as strings.</li>
     *         </ul>
     */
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
            valueMap.put("<--DPH-->", df.format(invoice.getTotalPrice().multiply( BigDecimal.valueOf(0.21)))+",-");
            valueMap.put("<--CenaCelkem-->", df.format(invoice.getTotalPrice().add(invoice.getTotalPrice().multiply(BigDecimal.valueOf(0.21))))
                    +",-");
        }catch (Exception e) {
            e.printStackTrace();
        }
        return valueMap;
    };

    /**
     * Fills the rows placeholder in the given HTML template with the provided table rows.
     * The method replaces the placeholder "<--tableBody-->" in the template string
     * with the actual rows string provided.
     *
     * @param template The HTML template that contains the placeholder "<--tableBody-->".
     * @param rows The string containing table row data to replace the placeholder with.
     * @return The updated HTML template with the rows placeholder replaced by the provided table row data.
     */
    private static String fillRows (String template, String rows ) {
        template = template.replace("<--tableBody-->", rows);
        return template;
    }
    /**
     * Generates a string representation of HTML table rows for the printer states associated with the given invoice.
     * Each row represents a printer and its details, formatted for HTML output.
     *
     * @param invoice the invoice containing the printer state copies to be processed.
     * @return a string containing HTML rows representing the printer state copies;
     *         returns an empty string if the invoice has no associated printer state copies.
     */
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
    /**
     * Creates an HTML row representation for a given printer state copy.
     * The method generates a table row containing rental and financial information
     * for the specified printer, including its name or model and total price.
     *
     * @param printerCopy the {@link PrinterStateCopy} object containing printer state details,
     *                    including its associated printer, model, and calculated total price.
     * @return a {@code String} containing the generated HTML row representation for the provided printer state copy.
     */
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


    /**
     * Replaces the placeholder for printer tables in the provided template with the given table data.
     *
     * @param template the HTML or text template containing the placeholder <code><--PrintersTables--></code>
     * @param tables the string representation of the printer tables to be filled into the template
     * @return the template string with the <code><--PrintersTables--></code> placeholder replaced by the provided table data
     */
    private static String fillTables (String template, String tables) {
        template = template.replace("<--PrintersTables-->", tables);
        return template;
    }
    /**
     * Generates a single concatenated string of tables based on the printer state copies
     * of the given invoice. Each table represents data from one {@link PrinterStateCopy} object.
     * If there are no printer state copies in the invoice, an empty string is returned.
     *
     * @param invoice The {@link Invoice} object containing printer state copies used
     *                to generate tables.
     * @return A string containing all generated tables, or an empty string if there
     *         are no printer state copies in the invoice.
     * @throws IOException If there is an error while loading the table template or processing data.
     */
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
    /**
     * Generates a table string by replacing placeholders in the provided table template
     * with values derived from the given printer state copy.
     *
     * @param printerCopy   the printer state copy containing the data to be used for replacing placeholders
     * @param tableTemplate the template string containing placeholders to be replaced
     * @return the resulting string where placeholders in the template have been replaced with data from the printer copy
     * @throws IOException if an I/O error occurs during the process
     */
    private static String makeTable(PrinterStateCopy printerCopy, String tableTemplate) throws IOException {
        return replaceData(tableTemplate, getPrinterTableMap(printerCopy));
    }

    /**
     * Loads the table template as a string from the classpath resource defined by {@code PRINTER_TABLE_TEMPLATE}.
     *
     * @return The content of the table template file as a UTF-8 encoded string.
     * @throws IOException If the template file is not found or an error occurs while reading the file.
     */
    private static String LoadTableTemplate() throws IOException {
        InputStream inputStream = PDFGenerator.class.getResourceAsStream(PRINTER_TABLE_TEMPLATE);
        if (inputStream == null) {
            throw new IOException("Template file not found: " + PRINTER_TABLE_TEMPLATE);
        }
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
    /**
     * Generates a map of printer-related data for use in table generation.
     * This includes details such as printer name, copy counts, prices, and rent calculations.
     *
     * @param printerStateCopy The state of the printer containing data such as number of copies, pricing details, and rental costs.
     *                         Must not be null.
     * @return A map containing key-value pairs of printer data, including copy counts, price calculations, and rental information.
     */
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




    /**
     * Converts an HTML string into a PDF file and writes it to the specified output path.
     *
     * @param filledHTML The HTML content to be converted to PDF. This string should contain the
     *                   complete HTML structure to be rendered into a PDF.
     * @param outputPath The file path where the generated PDF should be written.
     *                   This should be a valid writable path on the file system.
     * @throws IOException If an I/O error occurs while writing the PDF to the specified output path.
     */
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
