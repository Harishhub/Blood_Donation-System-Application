package ui_Controller;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.web.WebView;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.DataHandler;
import javax.mail.util.ByteArrayDataSource;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import javafx.scene.Scene;

public class CertificateController {

    @FXML private TextField txtName;
    @FXML private TextArea txtGreeting;

    private String donorEmail;

    public void setDonorData(String name, String email) {
        txtName.setText(name);
        donorEmail = email;
        txtGreeting.setText("Thank you for your life-saving contribution.");
    }

    // ============ Generate PDF with Enhanced Attractive Design ============
    private byte[] generatePDF() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);
        PdfWriter writer = PdfWriter.getInstance(doc, out);
        doc.open();

        // Background Image (with null check for error-free execution)
        try {
            Image bg = Image.getInstance(getClass().getResource("/resources/certificate_bg.png"));
            bg.scaleAbsolute(PageSize.A4);
            bg.setAbsolutePosition(0, 0);
            doc.add(bg);
        } catch (Exception e) {
            System.err.println("Background image not found: " + e.getMessage());
            // Continue without background if missing
        }

        // Decorative Border
        PdfContentByte canvas = writer.getDirectContent();
        canvas.setLineWidth(5);
        canvas.rectangle(20, 20, PageSize.A4.getWidth() - 40, PageSize.A4.getHeight() - 40);
        canvas.stroke();

        // Logo (with null check)
        try {
            Image logo = Image.getInstance(getClass().getResource("/resources/certificate_logo.png"));
            logo.scaleAbsolute(150, 150);
            logo.setAlignment(Element.ALIGN_CENTER);
            logo.setSpacingAfter(10);
            doc.add(logo);
        } catch (Exception e) {
            System.err.println("Logo image not found: " + e.getMessage());
        }

        // Title
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 36, Font.BOLD, BaseColor.BLUE);
        Paragraph title = new Paragraph("CERTIFICATE OF APPRECIATION", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(20);
        title.setSpacingAfter(30);
        doc.add(title);

        // Subtitle
        Font subFont = new Font(Font.FontFamily.TIMES_ROMAN, 20, Font.ITALIC, BaseColor.DARK_GRAY);
        Paragraph subtitle = new Paragraph("This certificate is proudly presented to", subFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        doc.add(subtitle);

        // Donor Name
        Font nameFont = new Font(Font.FontFamily.HELVETICA, 28, Font.BOLD, BaseColor.RED);
        Paragraph donorName = new Paragraph(txtName.getText(), nameFont);
        donorName.setAlignment(Element.ALIGN_CENTER);
        donorName.setSpacingAfter(25);
        doc.add(donorName);

        // Greeting
        Paragraph greet = new Paragraph(txtGreeting.getText(), subFont);
        greet.setAlignment(Element.ALIGN_CENTER);
        greet.setSpacingBefore(30);
        greet.setSpacingAfter(40);
        doc.add(greet);

        // Date
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy");
        String date = sdf.format(new Date());
        Font dateFont = new Font(Font.FontFamily.HELVETICA, 16, Font.NORMAL, BaseColor.BLACK);
        Paragraph datePara = new Paragraph("Issued on: " + date, dateFont);
        datePara.setAlignment(Element.ALIGN_CENTER);
        datePara.setSpacingAfter(30);
        doc.add(datePara);

        // Signature
        Font sigFont = new Font(Font.FontFamily.HELVETICA, 14, Font.NORMAL, BaseColor.BLACK);
        Paragraph signature = new Paragraph("__________________________\nAuthorized Signature", sigFont);
        signature.setAlignment(Element.ALIGN_CENTER);
        signature.setSpacingBefore(20);
        signature.setSpacingAfter(20);
        doc.add(signature);

        // Seal (with null check)
        try {
            Image seal = Image.getInstance(getClass().getResource("/resources/certificate_seal.png"));
            seal.scaleAbsolute(180, 180);
            seal.setAbsolutePosition(380, 50);
            doc.add(seal);
        } catch (Exception e) {
            System.err.println("Seal image not found: " + e.getMessage());
        }

        // Footer
        Font footerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.ITALIC, BaseColor.GRAY);
        Paragraph footer = new Paragraph("Blood Donation Organization - Saving Lives One Drop at a Time", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(10);
        doc.add(footer);

        doc.close();
        return out.toByteArray();
    }

    // Preview
    @FXML
    private void previewCertificate() {
        try {
            byte[] pdfData = generatePDF();
            File temp = File.createTempFile("preview", ".pdf");
            try (FileOutputStream fos = new FileOutputStream(temp)) {
                fos.write(pdfData);
            }

            Stage previewStage = new Stage();
            previewStage.setTitle("Certificate Preview");
            WebView viewer = new WebView();
            viewer.getEngine().load(temp.toURI().toString());
            Scene scene = new Scene(viewer, 800, 600);
            previewStage.setScene(scene);
            previewStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Preview failed: " + e.getMessage()).show();
        }
    }

    // Send Email
    @FXML
    private void sendCertificate() {
        try {
            byte[] pdfData = generatePDF();
            String from = "harishmadesh777@gmail.com";
            String pass = "hoyj llgi hcjf azsw";

            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(from, pass);
                }
            });

            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(donorEmail));
            msg.setSubject("Your Certificate of Appreciation");

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText("Dear Donor,\nYour certificate is attached.\n\nThank you!");

            MimeBodyPart pdfPart = new MimeBodyPart();
            pdfPart.setDataHandler(new DataHandler(new ByteArrayDataSource(pdfData, "application/pdf")));
            pdfPart.setFileName("Certificate.pdf");

            Multipart mp = new MimeMultipart();
            mp.addBodyPart(textPart);
            mp.addBodyPart(pdfPart);
            msg.setContent(mp);

            Transport.send(msg);
            new Alert(Alert.AlertType.INFORMATION, "Certificate sent successfully!").show();

            Stage stage = (Stage) txtName.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Sending Failed: " + e.getMessage()).show();
        }
    }
}