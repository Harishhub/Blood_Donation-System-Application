package util;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.io.File;

public class EmailSender {

    public static void sendCertificate(String toEmail, File certificateFile) throws Exception {

        final String senderEmail = "yourgmail@gmail.com";
        final String password = "your-app-password";

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(senderEmail, password);
                    }
                });

        Message msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(senderEmail));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        msg.setSubject("Your Blood Donation Certificate");

        MimeBodyPart messageBodyPart = new MimeBodyPart();
        messageBodyPart.setText("Thank you for your donation! Please find your certificate attached.");

        MimeBodyPart attachmentPart = new MimeBodyPart();
        attachmentPart.attachFile(certificateFile);

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageBodyPart);
        multipart.addBodyPart(attachmentPart);

        msg.setContent(multipart);

        Transport.send(msg);
    }
}
