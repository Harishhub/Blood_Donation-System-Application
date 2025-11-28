package util;

import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.io.File;
import java.time.LocalDate;

public class DonorCertificateGenerator {

    public static File generateCertificate(String donorName) throws Exception {

        FXMLLoader loader = new FXMLLoader(DonorCertificateGenerator.class.getResource("/screens_fxml/certificate_template.fxml"));
        Parent root = loader.load();

        // Set dynamic values
        javafx.scene.control.Label nameLabel = (javafx.scene.control.Label) root.lookup("#donorNameLabel");
        javafx.scene.control.Label dateLabel = (javafx.scene.control.Label) root.lookup("#dateLabel");

        nameLabel.setText(donorName);
        dateLabel.setText("Date: " + LocalDate.now().toString());

        // Render as image
        Scene scene = new Scene(root);
        WritableImage image = root.snapshot(new SnapshotParameters(), null);

        File file = new File("certificate_" + donorName + ".png");
        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);

        return file;
    }
}
