package tomasz.test.controllers;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tomasz.test.services.impl.ApiImageAdapter;

import java.io.IOException;

@Controller
public class ImageController {

    @GetMapping("/image")
    public void getImage(@RequestParam String imageUrl, HttpServletResponse response) throws IOException {
        byte[] imageBytes = ApiImageAdapter.getImage(imageUrl);

        String contentType = "image/png";
        if (imageUrl.toLowerCase().endsWith(".jpg") || imageUrl.toLowerCase().endsWith(".jpeg")) {
            contentType = "image/jpeg";
        }
        response.setContentType(contentType);

        response.getOutputStream().write(imageBytes);
        response.getOutputStream().close();
    }
}