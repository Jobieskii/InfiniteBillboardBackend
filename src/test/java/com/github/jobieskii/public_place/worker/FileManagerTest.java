package com.github.jobieskii.public_place.worker;

import com.github.jobieskii.public_place.file_manager.FileManager;
import com.github.jobieskii.public_place.model.TileStruct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class FileManagerTest {
    FileManager fileManager;


    @BeforeEach
    void setup() throws URISyntaxException {
        Path mapfilesPath = Paths.get(
                Objects.requireNonNull(getClass().getClassLoader().getResource("test_map")).toURI()
        );
        fileManager = new FileManager(mapfilesPath.toString());
    }

    @Test
    void test_1_getCombinedImage() throws Exception {
        TileStruct t = new TileStruct(-1,-1,1);
        BufferedImage image = fileManager.getCombinedImage(t.getX() - 1, t.getY() - 1, t.getX() + 1, t.getY() + 1, t.getLevel());

        BufferedImage expected_image =
                ImageIO.read(Objects.requireNonNull(getClass().getResource("/combined.png")));

        assertTrue(meanSquaredError(image, expected_image) < 0.01);
    }

    public static double meanSquaredError(BufferedImage img1, BufferedImage img2) {
        if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
            throw new IllegalArgumentException("Images must have same dimensions");
        }

        long sum = 0;

        int width = img1.getWidth();
        int height = img1.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int rgb1 = img1.getRGB(x, y);
                int rgb2 = img2.getRGB(x, y);

                int r1 = (rgb1 >> 16) & 0xff;
                int g1 = (rgb1 >> 8) & 0xff;
                int b1 = rgb1 & 0xff;

                int r2 = (rgb2 >> 16) & 0xff;
                int g2 = (rgb2 >> 8) & 0xff;
                int b2 = rgb2 & 0xff;

                sum += Math.pow(r1 - r2, 2);
                sum += Math.pow(g1 - g2, 2);
                sum += Math.pow(b1 - b2, 2);
            }
        }

        double mse = sum / (double) (width * height * 3);
        return mse;
    }
}
