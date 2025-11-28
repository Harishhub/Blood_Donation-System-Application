package ui_Controller;

import java.io.IOException;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class RequesterDashboardController {

    @FXML
    private BorderPane rootPane;

    // Fade In when screen opens
    @FXML
    public void initialize() {
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), rootPane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    /** LOAD NEXT PAGE WITH FADE OUT */
    private void loadPage(String fxml) {
        try {
            FadeTransition fade = new FadeTransition(Duration.seconds(0.4), rootPane);
            fade.setFromValue(1);
            fade.setToValue(0);

            fade.setOnFinished(event -> {
                try {
                    Parent nextPage = FXMLLoader.load(getClass().getResource("/screens_fxml/" + fxml));
                    Scene scene = rootPane.getScene();
                    
                    scene.setRoot(nextPage);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            fade.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- BUTTON ACTIONS ----------------

    @FXML
    private void openRequestPage() throws IOException {
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/request_page.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();  
        
        
    }

    @FXML
    private void openHistory() throws IOException {
        
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/request_history.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();  
        
        
    }

    @FXML
    private void logout() throws IOException {
            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/login.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();  
        
    }
}
