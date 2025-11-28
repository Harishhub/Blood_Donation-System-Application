package ui_Controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;

import database.DBConnection;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.DataHandler;
import javax.mail.util.ByteArrayDataSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

import java.io.ByteArrayOutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import javafx.animation.FadeTransition;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;


public class RequestPageController {

    @FXML private TextField patientNameField;
    @FXML private TextField ageField;
    @FXML private ComboBox<String> bloodGroupCombo;
    @FXML private TextField hospitalField;
    @FXML private TextField locationField;
    @FXML private ImageView qrImage;
    @FXML private BorderPane rootPane;

    private String qrText = "";

    // -------------------------------------
    // INITIALIZE BLOOD GROUP LIST
    // -------------------------------------
    public void initialize() {
        bloodGroupCombo.getItems().addAll(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        );
    }

    // -------------------------------------
    // GO BACK
    // -------------------------------------
    @FXML
    private void goBack() {

        try {
            Parent root = FXMLLoader.load(getClass().getResource("/screens_fxml/requester_dashboard.fxml"));
            Stage stage = (Stage) rootPane.getScene().getWindow();

            FadeTransition fade = new FadeTransition(Duration.millis(500), rootPane);
            fade.setFromValue(1);
            fade.setToValue(0);

            fade.setOnFinished(e -> {
                stage.setScene(new Scene(root));
                FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();
            });

            fade.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------------------
    // GENERATE QR + SAVE + SEND MAIL
    // -------------------------------------
    @FXML
    private void generateQR() {

        try {
            String name = patientNameField.getText();
            String age = ageField.getText();
            String bg = bloodGroupCombo.getValue();
            String hospital = hospitalField.getText();
            String location = locationField.getText();

            if (name.isEmpty() || age.isEmpty() || bg == null ||
                hospital.isEmpty() || location.isEmpty()) {
                showAlert("Error", "All fields are required!");
                return;
            }

            qrText =
                    "Patient: " + name +
                    "\nAge: " + age +
                    "\nBlood Group: " + bg +
                    "\nHospital: " + hospital +
                    "\nLocation: " + location;

            // QR Generation
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(qrText, BarcodeFormat.QR_CODE, 260, 260);

            BufferedImage img = new BufferedImage(260, 260, BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < 260; x++) {
                for (int y = 0; y < 260; y++) {
                    img.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }

            Image fxImg = SwingFXUtils.toFXImage(img, null);
            qrImage.setImage(fxImg);

            // SAVE REQUEST IN blood_request TABLE
            saveRequestToDatabase(name, Integer.parseInt(age), bg, hospital, location);

            // GET ALL MATCHED DONORS
            List<String> donorEmails = getAllMatchedDonors(bg);

            if (donorEmails.isEmpty()) {
                showAlert("QR Generated", "No matching donors found.\nRequest saved.");
            } else {
                sendEmailToDonors(donorEmails);
                showAlert("Success", "Emails sent to all matching donors!");
            }

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    // -------------------------------------
    // SAVE REQUEST TO DATABASE  (blood_request)
    // -------------------------------------
    private void saveRequestToDatabase(String name, int age, String bg, String hospital, String location) {

        String sql = "INSERT INTO blood_request (requester_id, patient_name, age, blood_group, hospital, location, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, 1);  // Replace with actual user ID
            ps.setString(2, name);
            ps.setInt(3, age);
            ps.setString(4, bg);
            ps.setString(5, hospital);
            ps.setString(6, location);
            ps.setString(7, "Pending");

            ps.executeUpdate();

        } catch (Exception e) {
            showAlert("DB Error", "Failed to save request\n" + e.getMessage());
        }
    }

    // -------------------------------------
    // GET ALL MATCHED DONORS (ONLY BLOOD GROUP MATCH)
    // -------------------------------------
    private List<String> getAllMatchedDonors(String bloodGroup) {

        List<String> emails = new ArrayList<>();

        String sql = "SELECT email FROM donor WHERE blood_group=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                emails.add(rs.getString("email"));
            }

        } catch (Exception e) {
            showAlert("DB Error", e.getMessage());
        }

        return emails;
    }

    // -------------------------------------
    // SEND MAIL TO ALL MATCHED DONORS
    // -------------------------------------
    private void sendEmailToDonors(List<String> recipients) throws Exception {

        BufferedImage buffered = SwingFXUtils.fromFXImage(qrImage.getImage(), null);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(buffered, "png", baos);
        byte[] qrBytes = baos.toByteArray();

        String from = "harishmadesh777@gmail.com";
        String password = "uhgk ztao gjux qbxg";

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(from, password);
                    }
                });

        for (String email : recipients) {

            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(email));
            msg.setSubject("Urgent Blood Request - QR Attached");

            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText("A person urgently needs your blood.\n\n" + qrText);

            MimeBodyPart imgPart = new MimeBodyPart();
            imgPart.setDataHandler(new DataHandler(new ByteArrayDataSource(qrBytes, "image/png")));
            imgPart.setFileName("QR_Code.png");

            Multipart multi = new MimeMultipart();
            multi.addBodyPart(textPart);
            multi.addBodyPart(imgPart);

            msg.setContent(multi);

            Transport.send(msg);
        }
    }

    // -------------------------------------
    // ALERT BOX
    // -------------------------------------
    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }

    @FXML private void sendEmail() {}
}
