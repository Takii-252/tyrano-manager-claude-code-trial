package com.example.tyranomanager;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @PostMapping
    public String uploadImage(@RequestParam("file") MultipartFile file) {

        try {

            Path uploadDir = Path.of(System.getProperty("user.dir"), "src/main/resources/static/uploads");
            Files.createDirectories(uploadDir);

            String originalFileName = file.getOriginalFilename();
            Path targetPath = uploadDir.resolve(originalFileName);

            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/" + originalFileName;

        } catch (Exception e) {

            e.printStackTrace();
            return "アップロード失敗...";
        }
    }
}
