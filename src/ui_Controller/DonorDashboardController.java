package ui_Controller;

import database.DBConnection;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javafx.event.ActionEvent;

public class DonorDashboardController {

    @FXML private TextField donorName, donorAge, donorPhone, donorEmail;
    @FXML private TextArea donorAddress, medicalConditions;
    @FXML private ComboBox<String> donorGender, donorBloodGroup;
    @FXML private DatePicker lastDonationDate;
    @FXML private Label eligibilityStatus;

    private int donorId = 0; // 0 = New donor

    @FXML
    private void initialize() {

        donorGender.setItems(FXCollections.observableArrayList("Male", "Female", "Other"));

        donorBloodGroup.setItems(FXCollections.observableArrayList(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        ));

        lastDonationDate.setOnAction(e -> updateEligibilityStatus());
    }

    // Load donor for editing
    public void setDonorId(int donorId) {
        this.donorId = donorId;
        loadDonorFromDB();
    }

    private void loadDonorFromDB() {
        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT * FROM donor WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, donorId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                donorName.setText(rs.getString("name"));
                donorAge.setText(String.valueOf(rs.getInt("age")));
                donorGender.setValue(rs.getString("gender"));
                donorPhone.setText(rs.getString("phone"));
                donorEmail.setText(rs.getString("email"));
                donorAddress.setText(rs.getString("address"));
                donorBloodGroup.setValue(rs.getString("blood_group"));
                medicalConditions.setText(rs.getString("medical_conditions"));

                Date date = rs.getDate("last_donation_date");
                if (date != null) {
                    lastDonationDate.setValue(date.toLocalDate());
                }
            }

            updateEligibilityStatus();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Load Error", e.getMessage());
        }
    }

    private void updateEligibilityStatus() {
        LocalDate last = lastDonationDate.getValue();

        if (last == null) {
            eligibilityStatus.setText("Select Last Donation Date");
            eligibilityStatus.setStyle("-fx-text-fill: orange;");
            return;
        }

        long days = ChronoUnit.DAYS.between(last, LocalDate.now());

        if (days >= 56) {
            eligibilityStatus.setText("Eligible");
            eligibilityStatus.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        } else {
            eligibilityStatus.setText("Not Eligible (Wait " + (56 - days) + " days)");
            eligibilityStatus.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void handleUpdate() {
        if (fieldsEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields",
                    "Please fill all required fields.");
            return;
        }

        if (donorId == 0) {
            insertNewDonor();
        } else {
            updateDonor();
        }
    }

    // INSERT donor
    private void insertNewDonor() {
        try (Connection conn = DBConnection.getConnection()) {

            String sql = "INSERT INTO donor (name, age, gender, blood_group, email, phone, address, last_donation_date, medical_conditions) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, donorName.getText());
            ps.setInt(2, Integer.parseInt(donorAge.getText()));
            ps.setString(3, donorGender.getValue());
            ps.setString(4, donorBloodGroup.getValue());
            ps.setString(5, donorEmail.getText());
            ps.setString(6, donorPhone.getText());
            ps.setString(7, donorAddress.getText());

            if (lastDonationDate.getValue() != null)
                ps.setDate(8, Date.valueOf(lastDonationDate.getValue()));
            else
                ps.setNull(8, Types.DATE);

            ps.setString(9, medicalConditions.getText());

            ps.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Donor Added Successfully!");
            clearForm();

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Insert Error", e.getMessage());
        }
    }

    // UPDATE donor
    private void updateDonor() {
        try (Connection conn = DBConnection.getConnection()) {

            String sql = "UPDATE donor SET name=?, age=?, gender=?, blood_group=?, email=?, phone=?, address=?, last_donation_date=?, medical_conditions=? WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, donorName.getText());
            ps.setInt(2, Integer.parseInt(donorAge.getText()));
            ps.setString(3, donorGender.getValue());
            ps.setString(4, donorBloodGroup.getValue());
            ps.setString(5, donorEmail.getText());
            ps.setString(6, donorPhone.getText());
            ps.setString(7, donorAddress.getText());

            if (lastDonationDate.getValue() != null)
                ps.setDate(8, Date.valueOf(lastDonationDate.getValue()));
            else
                ps.setNull(8, Types.DATE);

            ps.setString(9, medicalConditions.getText());
            ps.setInt(10, donorId);

            ps.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Donor Updated Successfully!");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Update Error", e.getMessage());
        }
    }

    private void clearForm() {
        donorName.clear();
        donorAge.clear();
        donorGender.setValue(null);
        donorPhone.clear();
        donorEmail.clear();
        donorAddress.clear();
        donorBloodGroup.setValue(null);
        lastDonationDate.setValue(null);
        medicalConditions.clear();

        eligibilityStatus.setText("Select Last Donation Date");
        eligibilityStatus.setStyle("-fx-text-fill: orange;");
    }

    private boolean fieldsEmpty() {
        return donorName.getText().isEmpty()
                || donorAge.getText().isEmpty()
                || donorGender.getValue() == null
                || donorPhone.getText().isEmpty()
                || donorEmail.getText().isEmpty()
                || donorBloodGroup.getValue() == null;
    }

    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/screens_fxml/login.fxml"));
            Stage stage = (Stage) donorName.getScene().getWindow();
            stage.setMaximized(true);
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Logout Failed", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }

    @FXML
    private void handleViewHistory(ActionEvent event) {
    }
}
