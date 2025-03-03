package cz.cvut.printer_rental.PDFGenerator;

import cz.cvut.printer_rental.model.Invoice;
import org.springframework.stereotype.Component;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
public class PDFGeneratorOpenPDF {

    private static final String OUTPUT_DIR = "C:\\IdeaProjects\\Copy_Control\\InvoiceOutput";
    private static final String SOURCE_FILE = "/InvoiceTemplate.html";

    public static void generatePDF(Invoice invoice, String fileName) throws IOException {
        try {
            String HTMLTemplate = LoadTemplate();
            Map<String, Object> data = getValueMap(invoice);
            String fillData = replaceData(HTMLTemplate, data);
            convertHTMLToPDF(fillData, OUTPUT_DIR + "/" + fileName);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String LoadTemplate() throws IOException {
        InputStream inputStream = PDFGeneratorOpenPDF.class.getResourceAsStream(SOURCE_FILE);
        if (inputStream == null) {
            throw new IOException("Template file not found: " + SOURCE_FILE);
        }
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, Object> getValueMap(Invoice invoice) {
        Objects.requireNonNull(invoice);
        Map<String, Object> valueMap = new HashMap<>();
        try {
            valueMap.put("<--DaVy-->", invoice.getDateOfCreation());
            valueMap.put("<--DaSp-->", "TODO");
            valueMap.put("<--DUZP-->", "TODO");
            valueMap.put("<--CustomerName-->", invoice.getCustomer().getFirstName());
            valueMap.put("<--CustomerAddressStreet-->", invoice.getCustomer().getAddress().getStreet());
            valueMap.put("<--CustomerAddressPSCCity-->", invoice.getCustomer().getAddress().getPostalCode() + invoice.getCustomer().getAddress().getCity());
            valueMap.put("<--DIC-->", (invoice.getCustomer().getDic() != null) ? invoice.getCustomer().getDic() : "---");
            valueMap.put("<--IC-->", (invoice.getCustomer().getIco() != null) ? invoice.getCustomer().getIco() : "---");
            valueMap.put("<--orderDescription-->", "TODO Pronajem");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return valueMap;
    }

    private static String replaceData(String template, Map<String, Object> valueMap) {
        for (Map.Entry<String, Object> entry : valueMap.entrySet()) {
            template = template.replace(entry.getKey(), String.valueOf(entry.getValue()));
        }
        return template;
    }

    private static void convertHTMLToPDF(String filledHTML, String outputPath) throws IOException {
        try (FileOutputStream outputStream = new FileOutputStream(outputPath)) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(filledHTML, "file:/C:/IdeaProjects/Copy_Control/Manegment/src/main/resources/");
            builder.toStream(outputStream);
            builder.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void fillPlace(String targetTag, String replacement) {
        // Placeholder for fill logic
    }
}
