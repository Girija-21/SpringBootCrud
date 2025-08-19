package com.example.filescrud.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileService {

    private final Path root;

    public FileService(@Value("${file.upload-dir}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.root);
    }

    public String save(MultipartFile file) throws IOException {
        if (file.isEmpty()) throw new IOException("Empty file");
        Path target = this.root.resolve(Path.of(file.getOriginalFilename()).getFileName().toString());
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.getFileName().toString();
    }

    public List<String> list() throws IOException {
        try (Stream<Path> s = Files.list(this.root)) {
            return s.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    public Resource load(String filename) throws MalformedURLException {
        Path file = this.root.resolve(filename).normalize();
        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists() || !resource.isReadable()) return null;
        return resource;
    }

    public boolean update(String filename, MultipartFile newFile) throws IOException {
        Path file = this.root.resolve(filename).normalize();
        if (!Files.exists(file)) return false;
        Files.copy(newFile.getInputStream(), file, StandardCopyOption.REPLACE_EXISTING);
        return true;
    }

    public boolean delete(String filename) throws IOException {
        Path file = this.root.resolve(filename).normalize();
        return Files.deleteIfExists(file);
    }
}
