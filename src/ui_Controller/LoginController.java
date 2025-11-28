package ui_Controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;

public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private Hyperlink linkRegister;

    @FXML
    private Button btnGetStarted;


    // ✅ Correct initialize method
    @FXML
    public void initialize() {
        ObservableList<String> roles =
                FXCollections.observableArrayList("Admin", "Donor", "Requester");
        roleComboBox.setItems(roles);
    }


    // ============================================
    // ✔ LOGIN HANDLER (correct comparison + same window)
    // ============================================
    @FXML
    private void handleLogin(ActionEvent event) throws IOException {

        String username = txtUsername.getText();
        String password = txtPassword.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showAlert("Error", "Please fill all fields!");
            return;
        }

        // ------------------------------
        // ✔ ADMIN
        // ------------------------------
        if (username.equals("harish") && password.equals("123") && role.equals("Admin")) {
            
            
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/adminopening.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();
            return;
        }

        // ------------------------------
        // ✔ DONOR
        // ------------------------------
        if (username.equals("harish") && password.equals("123") && role.equals("Donor")) {
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/donoropening.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();           
            return;
        }

        // ------------------------------
        // ✔ REQUESTER
        // ------------------------------
        if (username.equals("harish") && password.equals("123") && role.equals("Requester")) {
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/requester_opening.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();            return;
        }

        // ------------------------------
        // ❌ WRONG LOGIN
        // ------------------------------
        showAlert("Login Failed", "Check Username / Password!");
    }


    // ============================================
    // ✔ METHOD TO LOAD NEXT SCREEN IN SAME WINDOW
    // ============================================
    private void loadScreen(String fxml, ActionEvent event) throws IOException {

        Parent root = FXMLLoader.load(getClass().getResource(fxml));

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

        Scene scene = new Scene(root);
        
        stage.setMaximized(true);
        stage.setScene(scene);
        stage.show();
    }


    // ============================================
    // ✔ REGISTER PAGE (same window)
    // ============================================
    @FXML
    private void goToRegister(ActionEvent event) throws IOException {

        loadScreen("/screens_fxml/register.fxml", event);
    }


    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
