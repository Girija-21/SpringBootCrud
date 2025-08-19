package com.example.filescrud.controller;

import com.example.filescrud.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/files")
public class FileController {

    private final FileService service;

    public FileController(FileService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String savedName = service.save(file);
        return ResponseEntity.status(HttpStatus.CREATED).body("Uploaded: " + savedName);
    }
    /*@PostMapping
    public ResponseEntity<String> upload(@RequestParam(value = "file", required = false) MultipartFile file) throws IOException {
        System.out.println("Received file: " + (file != null ? file.getOriginalFilename() : "null"));
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("No file uploaded.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("Uploaded: " + file.getOriginalFilename());
    }*/

    @GetMapping
    public ResponseEntity<List<String>> list() throws IOException {
        return ResponseEntity.ok(service.list());
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> download(@PathVariable String filename) throws MalformedURLException, IOException {
        Resource resource = service.load(filename);
        if (resource == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

        String contentType = null;
        try {
            contentType = Files.probeContentType(Paths.get(resource.getFile().getAbsolutePath()));
        } catch (Exception ignored) {}
        if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    @PutMapping("/{filename}")
    public ResponseEntity<String> update(@PathVariable String filename, @RequestParam("file") MultipartFile file) throws IOException {
        boolean updated = service.update(filename, file);
        if (!updated) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found: " + filename);
        return ResponseEntity.ok("Updated: " + filename);
    }

    @DeleteMapping("/{filename}")
    public ResponseEntity<String> delete(@PathVariable String filename) throws IOException {
        boolean deleted = service.delete(filename);
        if (!deleted) {
            System.out.println("The" + filename + " not Deleted");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found: " + filename);
        }
        System.out.println("The"+ filename + "Deleted");
        return ResponseEntity.noContent().build();

    }
}
