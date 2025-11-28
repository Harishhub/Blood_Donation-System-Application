package ui_Controller;

import database.DBConnection;
import database.models.Request;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RequestHistoryController {

    @FXML private BorderPane rootPane;

    @FXML private TableView<Request> historyTable;

    @FXML private TableColumn<Request, String> colPatient;
    @FXML private TableColumn<Request, String> colBlood;
    @FXML private TableColumn<Request, String> colHospital;
    @FXML private TableColumn<Request, String> colLocation;
    @FXML private TableColumn<Request, String> colDate;
    @FXML private TableColumn<Request, String> colStatus;

    private ObservableList<Request> requestList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {

        // Fade in animation
        FadeTransition fade = new FadeTransition(Duration.millis(600), rootPane);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        // Column mapping (uses getters)
        colPatient.setCellValueFactory(cell -> 
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getPatientName()));

        colBlood.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getBloodGroup()));

        colHospital.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getHospital()));

        colLocation.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getLocation()));

        colDate.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(
                    cell.getValue().getCreatedAt() != null ? 
                    cell.getValue().getCreatedAt().toString() : ""
            ));

        colStatus.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getStatus()));

        loadHistory();
    }

    private void loadHistory() {
        requestList.clear();

        try {
            Connection connect = DBConnection.getConnection();

            String sql = "SELECT * FROM blood_request ORDER BY created_at DESC";

            PreparedStatement ps = connect.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Request req = new Request(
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

                requestList.add(req);
            }

            historyTable.setItems(requestList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/screens_fxml/requester_dashboard.fxml"));
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setMaximized(true);
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
