package ui_Controller;

import database.DBConnection;
import database.models.Donor;
import database.models.Request;
import database.models.Requester;
import java.io.IOException;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;
import java.time.LocalDate;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Optional;

public class AdminDashboardController {

    @FXML private Label adminNameLabel;

    @FXML private Label lblTotalDonors;
    @FXML private Label lblTotalRequests;
    @FXML private Label lblTotalRequesters;
    @FXML private Label lblTotalUsers;

    @FXML private TabPane mainTabPane;

    // DONORS
    @FXML private TableView<Donor> donorTable;
    @FXML private TableColumn<Donor, Integer> colDonorId;
    @FXML private TableColumn<Donor, String> colDonorName;
    @FXML private TableColumn<Donor, Integer> colDonorAge;
    @FXML private TableColumn<Donor, String> colDonorGender;
    @FXML private TableColumn<Donor, String> colDonorPhone;
    @FXML private TableColumn<Donor, String> colDonorEmail;
    @FXML private TableColumn<Donor, String> colDonorAddress;
    @FXML private TableColumn<Donor, String> colDonorBlood;
    @FXML private TableColumn<Donor, LocalDate> colDonorLastDate;
    @FXML private TableColumn<Donor, String> colDonorMedical;
    @FXML private TableColumn<Donor, String> colDonorEligibility;

    // REQUESTS
    @FXML private TableView<Request> requestTable;
    @FXML private TableColumn<Request, Integer> colReqId;
    @FXML private TableColumn<Request, String> colReqPatient;
    @FXML private TableColumn<Request, Integer> colReqAge;
    @FXML private TableColumn<Request, String> colReqBlood;
    @FXML private TableColumn<Request, String> colReqHospital;
    @FXML private TableColumn<Request, String> colReqLocation;
    @FXML private TableColumn<Request, String> colReqStatus;
    @FXML private TableColumn<Request, Timestamp> colReqCreated;

    // REQUESTERS
    @FXML private TableView<Requester> requesterTable;
    @FXML private TableColumn<Requester, Integer> colRequesterId;
    @FXML private TableColumn<Requester, String> colRequesterName;
    @FXML private TableColumn<Requester, String> colRequesterEmail;

    // NEW BUTTONS
    @FXML private Button btnGenerateCertificate;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button logoutBtn;

    // ===========================
    //       INITIALIZE
    // ===========================
    public void initialize() {

        setupDonorColumns();
        setupRequestColumns();
        setupRequesterColumns();

        loadDashboardCounts();
        loadDonors();
        loadRequests();
        loadRequesters();

        // CERTIFICATE BUTTON DISABLE ON START
        btnGenerateCertificate.setDisable(true);

        // Only enabled if donor selected AND donors tab active
        donorTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (mainTabPane.getSelectionModel().getSelectedIndex() == 0 && newVal != null) {
                btnGenerateCertificate.setDisable(false);
            } else {
                btnGenerateCertificate.setDisable(true);
            }
        });

        // When tab changes → re-check certificate button
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (mainTabPane.getSelectionModel().getSelectedIndex() == 0 &&
                donorTable.getSelectionModel().getSelectedItem() != null) {
                btnGenerateCertificate.setDisable(false);
            } else {
                btnGenerateCertificate.setDisable(true);
            }
        });
    }

    // ===========================
    //     TABLE COLUMN SETUP
    // ===========================
    private void setupDonorColumns() {
        colDonorId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDonorName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDonorAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colDonorGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colDonorPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colDonorEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDonorAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colDonorBlood.setCellValueFactory(new PropertyValueFactory<>("bloodGroup"));
        colDonorLastDate.setCellValueFactory(new PropertyValueFactory<>("lastDonationDate"));
        colDonorMedical.setCellValueFactory(new PropertyValueFactory<>("medicalConditions"));
        colDonorEligibility.setCellValueFactory(new PropertyValueFactory<>("eligibilityStatus"));
    }

    private void setupRequestColumns() {
        colReqId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colReqPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colReqAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colReqBlood.setCellValueFactory(new PropertyValueFactory<>("bloodGroup"));
        colReqHospital.setCellValueFactory(new PropertyValueFactory<>("hospital"));
        colReqLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
        colReqStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colReqCreated.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
    }

    private void setupRequesterColumns() {
        colRequesterId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRequesterName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colRequesterEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    // ===========================
    //     LOAD DASHBOARD COUNTS
    // ===========================
    private void loadDashboardCounts() {
        try (Connection con = DBConnection.getConnection()) {
            lblTotalDonors.setText(getCount(con, "SELECT COUNT(*) FROM donor"));
            lblTotalRequests.setText(getCount(con, "SELECT COUNT(*) FROM blood_request"));
            lblTotalRequesters.setText(getCount(con, "SELECT COUNT(*) FROM requester"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getCount(Connection con, String sql) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString(1) : "0";
    }

    // ===========================
    //       LOAD TABLE DATA
    // ===========================
    private void loadDonors() {
        ObservableList<Donor> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM donor";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                LocalDate lastDate = null;
                if (rs.getDate("last_donation_date") != null) {
                    lastDate = rs.getDate("last_donation_date").toLocalDate();
                }

                Donor d = new Donor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("blood_group"),
                        lastDate,
                        rs.getString("medical_conditions"),
                        rs.getString("eligibility_status")
                );
                list.add(d);
            }
            donorTable.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRequests() {
        ObservableList<Request> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM blood_request";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Request r = new Request(
                        rs.getInt("id"),
                        rs.getInt("requester_id"),
                        rs.getString("patient_name"),
                        rs.getInt("age"),
                        rs.getString("blood_group"),
                        rs.getString("hospital"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at")
                );
                list.add(r);
            }
            requestTable.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRequesters() {
        ObservableList<Requester> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM requester";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Requester r = new Requester(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email")
                );
                list.add(r);
            }
            requesterTable.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===========================
    //   CERTIFICATE WINDOW OPEN
    // ===========================
    @FXML
    private void openCertificateWindow() {
        try {
            Donor selected = donorTable.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a donor.").show();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/screens_fxml/certificate_window.fxml"));
            Parent root = loader.load();

            CertificateController controller = loader.getController();
            controller.setDonorData(selected.getName(), selected.getEmail());

            Stage st = new Stage();
            st.setTitle("Generate Certificate");
            st.setScene(new Scene(root));
            st.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===========================
    //       DELETE RECORD
    // ===========================
    @FXML
    private void deleteSelected() {

        int tab = mainTabPane.getSelectionModel().getSelectedIndex();

        try {
            if (tab == 0) { // DONORS
                Donor d = donorTable.getSelectionModel().getSelectedItem();
                if (d == null) {
                    showError("Please select a donor.");
                    return;
                }
                deleteRecord("donor", d.getId());
                loadDonors();
            }

            else if (tab == 1) { // REQUESTS
                Request r = requestTable.getSelectionModel().getSelectedItem();
                if (r == null) {
                    showError("Please select a request.");
                    return;
                }
                deleteRecord("blood_request", r.getId());
                loadRequests();
            }

            else if (tab == 2) { // REQUESTERS
                Requester rq = requesterTable.getSelectionModel().getSelectedItem();
                if (rq == null) {
                    showError("Please select a requester.");
                    return;
                }
                deleteRecord("requester", rq.getId());
                loadRequesters();
            }

            showInfo("Deleted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteRecord(String table, int id) throws SQLException {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement("DELETE FROM " + table + " WHERE id=?");
        ps.setInt(1, id);
        ps.executeUpdate();
    }

    // ===========================
    //         UPDATE RECORD
    // ===========================
    @FXML
    private void updateSelected() {

        int tab = mainTabPane.getSelectionModel().getSelectedIndex();

        // ---------------- DONORS ----------------
        if (tab == 0) {
            Donor d = donorTable.getSelectionModel().getSelectedItem();
            if (d == null) {
                showError("Please select a donor.");
                return;
            }

            String newName = prompt("Enter Name", d.getName());
            String newEmail = prompt("Enter Email", d.getEmail());
            String newPhone = prompt("Enter Phone", d.getPhone());

            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE donor SET name=?, email=?, phone=? WHERE id=?"
                );
                ps.setString(1, newName);
                ps.setString(2, newEmail);
                ps.setString(3, newPhone);
                ps.setInt(4, d.getId());
                ps.executeUpdate();

                showInfo("Donor updated successfully!");
                loadDonors();

            } catch (Exception e) { e.printStackTrace(); }
        }

        // ---------------- REQUESTS ----------------
        else if (tab == 1) {
            Request r = requestTable.getSelectionModel().getSelectedItem();
            if (r == null) { showError("Please select a request."); return; }

            String newStatus = prompt("Enter Status", r.getStatus());
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE blood_request SET status=? WHERE id=?"
                );
                ps.setString(1, newStatus);
                ps.setInt(2, r.getId());
                ps.executeUpdate();

                showInfo("Request updated successfully!");
                loadRequests();

            } catch (Exception e) { e.printStackTrace(); }
        }

        // ---------------- REQUESTERS ----------------
        else if (tab == 2) {
            Requester rq = requesterTable.getSelectionModel().getSelectedItem();
            if (rq == null) { showError("Please select a requester."); return; }

            String newName = prompt("Enter Name", rq.getName());
            String newEmail = prompt("Enter Email", rq.getEmail());

            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE requester SET name=?, email=? WHERE id=?"
                );
                ps.setString(1, newName);
                ps.setString(2, newEmail);
                ps.setInt(3, rq.getId());
                ps.executeUpdate();

                showInfo("Requester updated successfully!");
                loadRequesters();

            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ===========================
    //      ALERT HELPERS
    // ===========================
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setContentText(msg);
        a.show();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setContentText(msg);
        a.show();
    }

    private String prompt(String title, String oldValue) {
        TextInputDialog d = new TextInputDialog(oldValue);
        d.setTitle(title);
        d.setHeaderText(null);
        d.setContentText(title + ":");
        Optional<String> result = d.showAndWait();
        return result.isPresent() ? result.get() : oldValue;
    }

    // ===========================
    //       SIDE MENU ACTIONS
    // ===========================
    @FXML private void showOverview(ActionEvent e) {}
    @FXML private void viewDonors(ActionEvent e) { mainTabPane.getSelectionModel().select(0); }
    @FXML private void viewRequests(ActionEvent e) { mainTabPane.getSelectionModel().select(1); }
    @FXML private void viewRequesters(ActionEvent e) { mainTabPane.getSelectionModel().select(2); }
    @FXML private void viewReports(ActionEvent e) {}

    @FXML
    private void handleLogout(ActionEvent event) throws IOException {
        
        
            
            Stage st= new Stage();         
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/login.fxml"));

            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();    
    
    }

    
    
}
