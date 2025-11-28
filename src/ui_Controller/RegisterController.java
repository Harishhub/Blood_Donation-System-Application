package ui_Controller;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML
    private TextField txtFullName, txtUsername, txtEmail;

    @FXML
    private PasswordField txtPassword, txtConfirmPassword;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private Button btnRegister;

    @FXML
    private Hyperlink linkLogin;

    @FXML
    private void initialize() {
        roleComboBox.getItems().addAll("Donor", "Requester");
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        if (txtFullName.getText().isEmpty() || txtUsername.getText().isEmpty() ||
            txtEmail.getText().isEmpty() || txtPassword.getText().isEmpty() ||
            txtConfirmPassword.getText().isEmpty() || roleComboBox.getValue() == null) {
            showAlert("Error", "Please fill all fields!");
            return;
        }

        if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
            showAlert("Error", "Passwords do not match!");
            return;
        }

        showAlert("Success", "Account created successfully for " + txtUsername.getText());
    }

    @FXML
    private void goToLogin(ActionEvent event) throws IOException {
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/login.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();
           
    
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
