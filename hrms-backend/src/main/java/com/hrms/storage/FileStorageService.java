package com.hrms.storage;

import com.hrms.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Stores uploaded documents on the local filesystem under a configurable base directory. */
@Service
public class FileStorageService {

    private final Path baseDir;

    public FileStorageService(@Value("${app.storage.base-path:./uploads}") String basePath) {
        this.baseDir = Path.of(basePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory: " + baseDir, e);
        }
    }

    /**
     * Stores the file under the given sub-directory and returns a relative path that can later
     * be resolved via {@link #resolve(String)}.
     */
    public String store(String subDirectory, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String sanitized = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID() + "_" + sanitized;
        String relativePath = subDirectory + "/" + storedName;

        Path target = baseDir.resolve(relativePath).normalize();
        if (!target.startsWith(baseDir)) {
            throw new BadRequestException("Invalid file path");
        }

        try {
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded file", e);
        }

        return relativePath;
    }

    /** Stores raw bytes (e.g. a generated PDF) under the given sub-directory using the exact file name provided. */
    public String storeBytes(String subDirectory, String fileName, byte[] content) {
        String sanitized = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String relativePath = subDirectory + "/" + sanitized;

        Path target = baseDir.resolve(relativePath).normalize();
        if (!target.startsWith(baseDir)) {
            throw new BadRequestException("Invalid file path");
        }

        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store generated file", e);
        }

        return relativePath;
    }

    public Path resolve(String relativePath) {
        Path resolved = baseDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(baseDir)) {
            throw new BadRequestException("Invalid file path");
        }
        return resolved;
    }
}
