package Main;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;
public class Blood_Donation_Project extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        Parent root = FXMLLoader.load(getClass().getResource("/screens_fxml/openscreen.fxml"));

        Scene scene = new Scene(root);

        primaryStage.setTitle("Blood Emergency Request System");
        primaryStage.setScene(scene);

        
        primaryStage.setMaximized(true);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
