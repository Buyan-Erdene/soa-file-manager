package com.example.filemanagerservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Component
public class SOAPClient {

    @Value("${soap.service.url}")
    private String soapServiceUrl;

    public boolean validateToken(String token) {
        try {
            String soapRequest = 
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                "xmlns:usr=\"http://example.com/users\">" +
                "  <soapenv:Body>" +
                "    <usr:ValidateTokenRequest>" +
                "      <usr:token>" + token + "</usr:token>" +
                "    </usr:ValidateTokenRequest>" +
                "  </soapenv:Body>" +
                "</soapenv:Envelope>";

            URL url = new URL(soapServiceUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(soapRequest.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                return false;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(connection.getInputStream());

            NodeList validNodes = document.getElementsByTagName("valid");
            if (validNodes.getLength() > 0) {
                String result = validNodes.item(0).getTextContent();
                return "true".equalsIgnoreCase(result);
            }

            return false;
        } catch (Exception e) {
            System.err.println("SOAP validation error: " + e.getMessage());
            return false;
        }
    }
}