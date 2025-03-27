//package cz.cvut.printer_rental.mailSender.mailSender.service;
//
//
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.http.ResponseEntity;
//
//
//@Service
//public class FileFetchingService {
//
//    private static final String FILE_SERVICE_URL = "http://localhost:8080/api/v1/pdf/";
//
//    public byte[] getFileByInvoiceId(Integer invoiceId) {
//        System.out.println("Fetching file by id: " + invoiceId);
//        String fileUrl = FILE_SERVICE_URL + invoiceId;
//
//        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<byte[]> response = restTemplate.getForEntity(fileUrl, byte[].class);
//
//        return response.getBody();
//    }
//}
