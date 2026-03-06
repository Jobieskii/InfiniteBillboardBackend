package com.github.jobieskii.public_place.file_manager;

import com.github.jobieskii.public_place.controller.TileController;
import com.github.jobieskii.public_place.model.Tile;
import com.github.jobieskii.public_place.model.TileStruct;
import com.github.jobieskii.public_place.model.Update;
import com.github.jobieskii.public_place.repository.TileRepository;
import com.github.jobieskii.public_place.repository.UpdateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.github.jobieskii.public_place.PublicPlaceApplication.MAX_LEVEL;
import static com.github.jobieskii.public_place.PublicPlaceApplication.TILE_SIZE;

@Component
public class FileManager {

    static Logger logger = LoggerFactory.getLogger(FileManager.class);

    private final String mapfiles_path; // = System.getenv("MAPFILES_PATH")

    public FileManager(@Value("${MAPFILES_PATH}") String mapfiles_path) {
        this.mapfiles_path = mapfiles_path;
    }
    public BufferedImage getCombinedImage(int x1, int y1, int x2, int y2, int level) throws IOException {
        BufferedImage image = new BufferedImage(TILE_SIZE * 3, TILE_SIZE * 3, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        for (int cx = x1; cx <= x2; cx += 1) {
            for (int cy = y1; cy <= y2; cy += 1) {
                File imageFile = new File(String.format("%s/%d/%d/%d.png", mapfiles_path, level, cx, cy));
                if (imageFile.exists()) {
                    g2d.drawImage(ImageIO.read(imageFile), (cx - x1) * TILE_SIZE, (cy - y1) * TILE_SIZE, null);
                } else {
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect((cx - x1) * TILE_SIZE, (cy - y1) * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    logger.debug("File for {}/{}/{} doesn't exist", level - 1, cx, cy);
                }
            }
        }
        g2d.dispose();
        return image;
    }

    public void createFile(int level, int x, int y) {
        String filePath = String.format("%s/%d/%d/%d.png", mapfiles_path, level, x, y);
        File file = new File(filePath);

        if (!file.exists()) {
            try {
                File parentDir = file.getParentFile();
                if (!parentDir.exists()) {
                    boolean b = parentDir.mkdirs();
                    if (!b) throw new IOException("Unable to create directory " + parentDir);
                }
                int width = TILE_SIZE;
                int height = TILE_SIZE;
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = image.createGraphics();
                g2d.setColor(Color.WHITE); // set the color to white
                g2d.fillRect(0, 0, width, height); // fill the image with white
                g2d.dispose();

                // Write the image to the file
                ImageIO.write(image, "png", file);
                logger.info("File created: {}", filePath);
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        } else {
            logger.warn("File for {}/{}/{} already exists", level, x, y);
        }
    }

    public void patchFile(int x, int y, BufferedImage image, int offsetXPx, int offsetYPx) {
        String filePath = String.format("%s/%d/%d/%d.png", mapfiles_path, 1, x, y);
        File file = new File(filePath);

        if (file.exists()) {
            try {
                BufferedImage oldImage = ImageIO.read(file);
                Graphics2D g2d = oldImage.createGraphics();
                g2d.drawImage(image, offsetXPx, offsetYPx, null);
                g2d.dispose();
                ImageIO.write(oldImage, "png", file);
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        } else {
            logger.error("File for {}/{}/{} doesn't exist", 1, x, y);
        }
    }

    public void regenerateFromLowerLevel(int level, int x, int y) throws Exception {
        if (level == 1) {
            throw new Exception("Can't regenerate for the lowest level");
        }
        String filePath = String.format("%s/%d/%d/%d.png", mapfiles_path, level, x, y);
        File file = new File(filePath);

        File parentDir = file.getParentFile();
        if (!parentDir.exists()) {
            boolean b = parentDir.mkdirs();
            if (!b) throw new IOException("Unable to create directory " + parentDir);
        }

        BufferedImage newImage = new BufferedImage(TILE_SIZE*2, TILE_SIZE*2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = newImage.createGraphics();
        for (int cx = x*2; cx <= x*2 + 1; cx += 1) {
            for (int cy = y*2; cy <= y*2 + 1; cy += 1) {
                File lowerFile = new File(String.format("%s/%d/%d/%d.png", mapfiles_path, level-1, cx, cy));
                if (lowerFile.exists()) {
                    g2d.drawImage(ImageIO.read(lowerFile), (cx-x*2)*TILE_SIZE, (cy-y*2)*TILE_SIZE, null);
                } else {
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect( (cx-x*2)*TILE_SIZE, (cy-y*2)*TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    logger.debug("File for {}/{}/{} doesn't exist", level-1, cx, cy);
                }
            }
        }
        g2d.dispose();

        BufferedImage scaledImage = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaledImage.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_SPEED);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(newImage, 0, 0, TILE_SIZE, TILE_SIZE, null);
        g.dispose();

        ImageIO.write(scaledImage, "png", file);
        logger.debug("Regenerated file at {}/{}/{}", level, x, y);
    }

    public void AddUnknownFilesToDb(TileRepository tileRepository, UpdateRepository updateRepository) throws IOException {
        Path path = Paths.get(mapfiles_path + "/1");
        OffsetDateTime now = OffsetDateTime.now();
        Map<TileStruct, Tile> tiles = tileRepository.findByLevel(1).stream().collect(Collectors.toMap(TileStruct::new, Function.identity()));
        try (Stream<Path> paths = Files.walk(path)) {
            paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".png"))
                    .forEach((f) -> {
                        Path rel = path.relativize(f);
                        String[] xy = rel.toString().split("/");
                        int x = Integer.parseInt(xy[0]);
                        int y = Integer.parseInt(xy[1].split("\\.")[0]);
                        Tile t = tiles.get(new TileStruct(x, y, 1));
                        if (t == null) {
                            logger.info("Found orphaned image file at {}/{}, adding to database.", x, y);
                            TileController.ExpandTilesFor(x, y, MAX_LEVEL, tileRepository, null, this);
                            t = tileRepository.findFirstByXAndYAndLevel(x, y, 1);
                            Update update = new Update(null, now, t, -2);
                            updateRepository.save(update);
                        }
                    });
        }
    }

    public void RegenerateUpFromBottom(TileRepository tileRepository) {
        for (int i = 1; i < MAX_LEVEL; i++) {
            logger.info("Looking for parents at level {}", i);
            tileRepository.findByLevel(i).forEach(tile -> {
                if (tile.getParent() == null) {
                    regenerateParentTileInDb(tile.getX(), tile.getY(), tile.getLevel(), tileRepository);
                }
            });
        }

        AtomicInteger sumRegenerated = new AtomicInteger();
        for (int i = 2; i <= MAX_LEVEL; i++) {
            logger.info("Regenerating tiles at level {}", i);
            tileRepository.findByLevel(i).forEach(tile -> {
                try {
                    regenerateFromLowerLevel(tile.getLevel(), tile.getX(), tile.getY());
                    sumRegenerated.incrementAndGet();
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
            });
        }
        logger.info("Regenerated {} tiles", sumRegenerated);
    }

    private void regenerateParentTileInDb(int x, int y, int level, TileRepository tileRepository) {
        if (level > MAX_LEVEL) {
            return;
        }

        Tile parentT = tileRepository.findFirstByXAndYAndLevel(Math.floorDiv(x, 2), Math.floorDiv(y, 2), level + 1);
        if (parentT == null) {
            parentT = new Tile(Math.floorDiv(x, 2), Math.floorDiv(y, 2), level + 1, null, null);
            tileRepository.save(parentT);
        }

        Tile newT = tileRepository.findFirstByXAndYAndLevel(x, y, level);
        if (newT != null) {
            newT.setParent(parentT);
            tileRepository.save(newT);
        } else {
            logger.error("No tile found at regenerateParentTileInDb.");
        }
    }
}
