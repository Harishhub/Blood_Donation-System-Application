package ui_Controller;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class OpeningController {

    @FXML private AnchorPane rootPane;
    @FXML private AnchorPane leftBanner;
    @FXML private VBox bannerContent;
    @FXML private VBox mainContent;
    @FXML private Button getStartedBtn;

    @FXML
    public void initialize() {

        // Set Full Screen Automatically
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Stage stage = (Stage) newScene.getWindow();
                stage.setFullScreen(true);
                stage.setFullScreenExitHint("");
            }
        });

        playIntroAnimation();
        setupButtonHoverAnimation();
    }

    // -----------------------------
    // INTRO SCREEN ANIMATION
    // -----------------------------
    private void playIntroAnimation() {

        // Left panel slide-in
        TranslateTransition leftSlide = new TranslateTransition(Duration.millis(800), leftBanner);
        leftSlide.setFromX(-leftBanner.getPrefWidth());
        leftSlide.setToX(0);

        // Right content slide-in
        TranslateTransition contentSlide = new TranslateTransition(Duration.millis(800), mainContent);
        contentSlide.setFromX(mainContent.getPrefWidth());
        contentSlide.setToX(0);

        // Button Fade-In
        FadeTransition fadeBtn = new FadeTransition(Duration.millis(400), getStartedBtn);
        fadeBtn.setFromValue(0);
        fadeBtn.setToValue(1);

        // Play in sequence
        SequentialTransition seq = new SequentialTransition(leftSlide, contentSlide, fadeBtn);
        seq.play();
    }

    // -----------------------------
    // BUTTON HOVER ANIMATION
    // -----------------------------
    private void setupButtonHoverAnimation() {
        getStartedBtn.setOnMouseEntered(e -> scaleButton(1.08));
        getStartedBtn.setOnMouseExited(e -> scaleButton(1.0));
    }

    private void scaleButton(double scale) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), getStartedBtn);
        st.setToX(scale);
        st.setToY(scale);
        st.play();
    }

    // -----------------------------
    // NAVIGATION TO LOGIN SCREEN
    // -----------------------------
    @FXML
    private void handleGetStarted() {

        // Fade out current page
        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), rootPane);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        fadeOut.setOnFinished(event -> loadLoginScreen());

        fadeOut.play();
    }

    private void loadLoginScreen() {
        try {

            Stage st= new Stage();
            Parent root =FXMLLoader.load(getClass().getResource("/screens_fxml/login.fxml"));
            Scene sc=new Scene(root);
            
            st.setMaximized(true);
            st.setScene(sc);
            st.show();

            // Fade-in animation for next scene
            FadeTransition fadeIn = new FadeTransition(Duration.millis(600), root);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();

        } catch (Exception ex) {
            ex.printStackTrace();
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Navigation Error");
                alert.setHeaderText("Unable to Load Login Screen");
                alert.setContentText("Please check login.fxml. Error: " + ex.getMessage());
                alert.showAndWait();
            });
        }
    }
}
