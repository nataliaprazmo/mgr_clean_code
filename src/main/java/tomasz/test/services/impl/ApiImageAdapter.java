package tomasz.test.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

//l2 start adapter
public class ApiImageAdapter extends LocalImage {
    private static final int TARGET_WIDTH = 38;
    private static final int TARGET_HEIGHT = 38;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static byte[] getImage(String source) throws IOException {
        if (source.startsWith("http")) {
            return getResizedImageFromApi(source);
        } else {
            return LocalImage.getImage(source);
        }
    }

    private static byte[] getResizedImageFromApi(String apiUrl) throws IOException {
        String imageUrl = extractImageUrl(apiUrl);
        if (imageUrl == null) {
            throw new IOException("Failed to extract image URL from API response.");
        }

        URL url = new URL(imageUrl);
        BufferedImage originalImage = ImageIO.read(url);

        BufferedImage resizedImage = resizeImage(originalImage, TARGET_WIDTH, TARGET_HEIGHT);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, getImageFormat(imageUrl), outputStream);

        return outputStream.toByteArray();
    }

    private static String extractImageUrl(String apiUrl) throws IOException {
        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        try (InputStream inputStream = connection.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            JsonNode jsonResponse = objectMapper.readTree(reader);
            return jsonResponse.has("message") ? jsonResponse.get("message").asText() : null;
        }
    }

    private static BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        Image resultingImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(resultingImage, 0, 0, null);
        graphics2D.dispose();

        return resizedImage;
    }

    private static String getImageFormat(String url) {
        String lowerUrl = url.toLowerCase();
        if (lowerUrl.endsWith(".png")) {
            return "png";
        } else if (lowerUrl.endsWith(".jpg") || lowerUrl.endsWith(".jpeg")) {
            return "jpg";
        } else {
            return "png";
        }
    }
}

