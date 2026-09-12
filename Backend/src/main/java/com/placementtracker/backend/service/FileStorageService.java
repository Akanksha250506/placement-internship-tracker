package com.placementtracker.backend.service;
import com.placementtracker.backend.exception.InvalidRequestException;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
public class FileStorageService {
    public String store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty() || file.getSize() > 5 * 1024 * 1024 ||
            !"application/pdf".equalsIgnoreCase(file.getContentType())) throw new InvalidRequestException("Upload a PDF no larger than 5 MB");
        try { Path dir = Paths.get("uploads", folder).toAbsolutePath().normalize(); Files.createDirectories(dir);
            String name = UUID.randomUUID() + ".pdf"; Files.copy(file.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            return dir.resolve(name).toString();
        } catch (IOException e) { throw new InvalidRequestException("Could not store uploaded file"); }
    }
    public Resource load(String path) {
        try { Resource file = new UrlResource(Paths.get(path).toUri()); if (file.exists() && file.isReadable()) return file; }
        catch (Exception ignored) { }
        throw new com.placementtracker.backend.exception.ResourceNotFoundException("File not found");
    }
}
