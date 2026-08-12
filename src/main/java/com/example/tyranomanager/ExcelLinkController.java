package com.example.tyranomanager;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload/excel")
public class ExcelLinkController {

    ExcelLinkService excelLinkService;

    public ExcelLinkController(ExcelLinkService excelLinkService) {

        this.excelLinkService = excelLinkService;
    }

    @GetMapping("/template")

    public ResponseEntity<Resource> downloadTemplate() {

        Resource resource = new ClassPathResource("static/template.xlsx");

        return ResponseEntity.ok()

                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"template.xlsx\"")

                .body(resource);
    }

    @PostMapping
    public ResponseEntity<String> importExcel(@RequestParam("file") MultipartFile file) {
        try {

            return ResponseEntity.ok(excelLinkService.importExcel(file));
        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body("インポート失敗: Excelの形式または入力内容を確認してください。");
        }
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportExcel() {

        byte[] excelData = excelLinkService.exportExcel();

        return ResponseEntity.ok()

                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tyrano-export.xlsx\"")

                .body(excelData);

    }
}
