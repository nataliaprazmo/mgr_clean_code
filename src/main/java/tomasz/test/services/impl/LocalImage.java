package tomasz.test.services.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class LocalImage {
    public static byte[] getImage(String path) throws IOException {
        return Files.readAllBytes(Paths.get(path));
    }
}
