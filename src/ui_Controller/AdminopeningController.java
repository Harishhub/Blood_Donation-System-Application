package ui_Controller;

import javafx.animation.FadeTransition;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AdminopeningController {

    @FXML private BorderPane rootPane;

    @FXML
    private void initialize() {
        FadeTransition ft = new FadeTransition(Duration.millis(600), rootPane);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    @FXML
    private void goToDashboard() {
        FadeTransition fade = new FadeTransition(Duration.millis(450), rootPane);
        fade.setFromValue(1);
        fade.setToValue(0);

        fade.setOnFinished(e -> {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/screens_fxml/admin_dashboard.fxml"));
                Stage stage = (Stage) rootPane.getScene().getWindow();
                
                stage.setMaximized(true);
                stage.setScene(new Scene(root));
                stage.show();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        fade.play();
    }
}
