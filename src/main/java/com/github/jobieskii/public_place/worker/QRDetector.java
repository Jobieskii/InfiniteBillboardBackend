package com.github.jobieskii.public_place.worker;

import com.github.jobieskii.public_place.file_manager.FileManager;
import com.github.jobieskii.public_place.model.QRCode;
import com.github.jobieskii.public_place.model.TileStruct;
import com.github.jobieskii.public_place.repository.QRCodeRepository;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.multi.GenericMultipleBarcodeReader;
import com.google.zxing.multi.MultipleBarcodeReader;
import com.google.zxing.multi.qrcode.QRCodeMultiReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static com.github.jobieskii.public_place.PublicPlaceApplication.TILE_SIZE;
/*
TODO: plans
After patching a new picture, all affected tiles should be rescanned for QR codes, but how?

We must look at all adjacent tiles, because existing qr codes can spill between them,
  ___ ___ ___
 | + | + | + |
  ___ ___ ___
 | + | v | + |
  ___ ___ ___
 | + | + | + |

(1. But what happens when more than 1 tile is updated itself? Ideally we aggregate the QR scan to one operation.)
  ___ ___ ___ ___
 | + | + | + | + |
  ___ ___ ___ ___
 | + | v | v | + |
  ___ ___ ___ ___
 | + | + | + | + |

2. Existing QR codes (partly) within 'v' region are deleted and added again after scanning (so ones that get covered stop existing).

 */

public class QRDetector implements Runnable {
    private static final LinkedBlockingQueue<TileStruct> dirtyTileQueue = new LinkedBlockingQueue<>(16);
    static Logger logger = LoggerFactory.getLogger(QRDetector.class);
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final QRCodeRepository qrCodeRepository;
    private final FileManager fileManager;

    public QRDetector(QRCodeRepository qrCodeRepository, FileManager fileManager) {
        this.qrCodeRepository = qrCodeRepository;
        this.fileManager = fileManager;
    }

    Set<QRCode> scanQrCodes(BufferedImage image, TileStruct t) throws IOException, NotFoundException {
        long xPx = (long) (t.getX()-1) * TILE_SIZE;
        long yPx = (long) (t.getY()-1) * TILE_SIZE;

        LuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        BufferedImage debugImage = MatrixToImageWriter.toBufferedImage(bitmap.getBlackMatrix());
        BufferedImage debugImage2 = new BufferedImage(
                debugImage.getWidth(),
                debugImage.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        MultipleBarcodeReader multiReader =
                new QRCodeMultiReader();

        Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.POSSIBLE_FORMATS,
                Collections.singletonList(BarcodeFormat.QR_CODE));
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        Result[] results = null;
        try {
            results = multiReader.decodeMultiple(bitmap, hints);
        } catch (NotFoundException _) {
            results = new Result[]{};
        }
        Graphics2D g2d = debugImage2.createGraphics();
        g2d.drawImage(debugImage, 0, 0, null);
        var res = Arrays.stream(results).map(result -> {
                    ResultPoint[] rps = result.getResultPoints();
                    g2d.setColor(Color.BLUE);
                    g2d.setStroke(new BasicStroke(3));
                    for (ResultPoint rp : rps) {
                        g2d.fillRect((int) rp.getX(), (int) rp.getY(), 5, 5);
                    }
                    ResultPoint leftTop = rps[1];
                    ResultPoint rightBottom = rps[3];
                    return new QRCode(
                            xPx + (long) leftTop.getX(),
                            yPx + (long) leftTop.getY(),
                            (int) (rightBottom.getX() - leftTop.getX()),
                            (int) (rightBottom.getY() - leftTop.getY()), result.getText()
                    );
                }
        ).collect(Collectors.toSet());
        g2d.dispose();
        ImageIO.write(debugImage2, "png", new File("out2.png"));
        return res;
    }


    @Override
    public void run() {
        while (running.get() || !dirtyTileQueue.isEmpty()) {
            TileStruct t;
            try {
                t = dirtyTileQueue.poll(10, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            if (t == null) continue;
            int x = t.getX();
            int y = t.getY();

            try {
                BufferedImage image = fileManager.getCombinedImage(x - 1, y - 1, x + 1, y + 1, t.getLevel());
                Set<QRCode> qrCodes = scanQrCodes(image, t);
                updateKnownQRCodes(t, qrCodes);
            } catch (IOException | NotFoundException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void updateKnownQRCodes(TileStruct t, Set<QRCode> qrCodes) {

    }
}
