package org.nhatdang;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;

public class ImageHandler {
    private static final Logger logger = LogManager.getLogger(ImageHandler.class);

    public ImageHandler() {
    }

    public byte[] GetBytesImageFromURL(String url, String format) throws IOException {
        URL urlObj = new URL(url);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Use try-with-resources to ensure the InputStream is closed automatically
        try (InputStream is = urlObj.openStream()) {
            BufferedImage bufferedImage = ImageIO.read(is);
            if (bufferedImage != null) {
                ImageIO.write(bufferedImage, format, baos);
            } else {
                logger.warn("ImageIO could not read the image from URL (unsupported format?): {}", url);
            }
        } catch (IOException e) {
            // Pass the exception to the logger, and properly format the message
            logger.error("Error reading/writing image from URL: {}", url, e);
            throw e; // Rethrow since the method signature declares it
        }

        return baos.toByteArray();
    }

    public byte[] GetImageFromURI(String uri) {
        if (uri.startsWith("data:")) {
            String[] parts = uri.split(",");
            if (parts.length > 1) {
                String base64Data = parts[1];
                try {
                    byte[] imageBytes = Base64.getDecoder().decode(base64Data);
                    // Use Log4j {} formatting instead of string concatenation
                    logger.info("Successfully decoded Base64 image. Byte size: {}", imageBytes.length);
                    return imageBytes;
                } catch (Exception e) {
                    logger.error("Error decoding Base64 image data", e);
                }
            }
        } else {
            try {
                // Supplied a default format "png".
                // Alternatively, you could parse the extension from the URI string.
                return this.GetBytesImageFromURL(uri, "png");
            } catch (IOException e) {
                logger.error("Failed to download image from standard URL: {}", uri, e);
            }
        }

        // Return an empty array or null if processing fails so the caller doesn't crash
        return new byte[0];
    }
}