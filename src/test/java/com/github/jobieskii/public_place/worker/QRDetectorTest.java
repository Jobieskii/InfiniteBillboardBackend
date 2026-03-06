package com.github.jobieskii.public_place.worker;

import com.github.jobieskii.public_place.file_manager.FileManager;
import com.github.jobieskii.public_place.model.QRCode;
import com.github.jobieskii.public_place.model.TileStruct;
import com.github.jobieskii.public_place.repository.QRCodeRepository;
import com.google.zxing.Result;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.image.BufferedImage;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class QRDetectorTest {
    FileManager fileManager;

    QRDetector detector;

    @BeforeEach
    void setup() throws URISyntaxException {
        Path mapfilesPath = Paths.get(
                Objects.requireNonNull(getClass().getClassLoader().getResource("test_map")).toURI()
        );
        fileManager = new FileManager(mapfilesPath.toString());
        detector = new QRDetector(null, fileManager);
    }

    @Test
    void test_1_detectQR() throws Exception {
        TileStruct t = new TileStruct(-1,-1,1);
        BufferedImage image = fileManager.getCombinedImage(t.getX() - 1, t.getY() - 1, t.getX() + 1, t.getY() + 1, t.getLevel());
        Set<QRCode> result = detector.scanQrCodes(image, t);

        assertEquals(1, result.size());
        QRCode first = result.iterator().next();
        assertEquals("<a class=\"outside\" href=\"https://example.com\" target=\"_blank\"></a>", first.getUrl());
        assertEquals(402, -first.getX());
        assertEquals(302, -first.getY());
        assertEquals(337, -first.getXr());
        assertEquals(237, -first.getXr());
    }

    @Test
    void test_2_combinedTiles() throws Exception {
        TileStruct t = new TileStruct(1,0,1);
        BufferedImage image = fileManager.getCombinedImage(t.getX() - 1, t.getY() - 1, t.getX() + 1, t.getY() + 1, t.getLevel());
        Set<QRCode> result = detector.scanQrCodes(image, t);

        assertEquals(1, result.size());
        QRCode first = result.iterator().next();
        assertEquals("https://bib.localhost.com", first.getUrl());
    }
}