package services;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.awt.image.BufferedImage;

public class QRService {

    public BufferedImage generateQR(String data) {
        try {
            BitMatrix matrix = new MultiFormatWriter()
                    .encode(data, BarcodeFormat.QR_CODE, 300, 300);

            return MatrixToImageWriter.toBufferedImage(matrix);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
