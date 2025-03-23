package cz.cvut.printer_rental.mailSender.mailSender;


import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;


@Service
public class FileService {

    private final String fileServiceUrl = "http://localhost:8080/api/v1/pdf/";

    public byte[] getFileByInvoiceId(Integer invoiceId) {
        String fileUrl = fileServiceUrl + invoiceId;

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<byte[]> response = restTemplate.getForEntity(fileUrl, byte[].class);

        return response.getBody();
    }
}
