package edu.campus.gongkao.controller;

import edu.campus.gongkao.common.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
public class UploadController {
    private static final Set<String> TYPES = Set.of("pdf", "docx", "pptx", "mp4", "png", "jpg", "jpeg");
    private final Path directory;
    public UploadController(@Value("${app.upload-dir:uploads}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    @PostMapping(value="/api/admin/resources/upload", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<?> upload(@RequestPart("file") MultipartFile file) throws java.io.IOException {
        if (file.isEmpty() || file.getSize() > 20L * 1024 * 1024) throw new IllegalArgumentException("文件需在 20 MB 以内");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = original.lastIndexOf('.');
        String ext = dot < 0 ? "" : original.substring(dot + 1).toLowerCase(java.util.Locale.ROOT);
        if (!TYPES.contains(ext)) throw new IllegalArgumentException("仅支持 PDF、Office 文档、MP4 和图片");
        Files.createDirectories(directory);
        String name = UUID.randomUUID() + "." + ext;
        Path target = directory.resolve(name);
        file.transferTo(target);
        return ApiResponse.ok(Map.of("url", "/api/uploads/" + name));
    }

    @GetMapping("/api/uploads/{name}")
    public ResponseEntity<FileSystemResource> download(@PathVariable String name) throws java.io.IOException {
        if (!name.matches("[a-f0-9-]{36}\\.(pdf|docx|pptx|mp4|png|jpg|jpeg)")) return ResponseEntity.notFound().build();
        Path file = directory.resolve(name).normalize();
        if (!file.startsWith(directory) || !Files.isRegularFile(file)) return ResponseEntity.notFound().build();
        String type = Files.probeContentType(file);
        return ResponseEntity.ok().contentType(type == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(type)).body(new FileSystemResource(file));
    }
}
