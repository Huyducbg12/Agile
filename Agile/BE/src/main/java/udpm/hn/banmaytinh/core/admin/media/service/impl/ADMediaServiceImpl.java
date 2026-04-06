package udpm.hn.banmaytinh.core.admin.media.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import udpm.hn.banmaytinh.core.admin.media.model.response.ADMediaUploadResponse;
import udpm.hn.banmaytinh.core.admin.media.service.ADMediaService;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class ADMediaServiceImpl implements ADMediaService {

    private static final List<String> ALLOWED_EXTENSIONS = List.of(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp");

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-file-size-bytes:10485760}")
    private long maxFileSizeBytes;

    @Override
    public ResponseObject<?> upload(MultipartFile file, String module) {
        if (file == null || file.isEmpty()) {
            return ResponseObject.errorForward("Vui long chon file can upload", HttpStatus.BAD_REQUEST);
        }

        if (file.getSize() > maxFileSizeBytes) {
            return ResponseObject.errorForward("Kich thuoc file vuot qua gioi han cho phep", HttpStatus.BAD_REQUEST);
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            return ResponseObject.errorForward("Ten file khong hop le", HttpStatus.BAD_REQUEST);
        }

        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return ResponseObject.errorForward("Chi ho tro upload anh jpg, jpeg, png, gif, webp, bmp", HttpStatus.BAD_REQUEST);
        }

        String safeModule = normalizeModule(module);
        String storedFilename = safeModule + "-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;

        try {
            Path moduleDirectory = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(safeModule);
            Files.createDirectories(moduleDirectory);

            Path destination = moduleDirectory.resolve(storedFilename).normalize();
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = "/uploads/" + safeModule + "/" + storedFilename;
            String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path(relativePath)
                    .toUriString();

            ADMediaUploadResponse response = ADMediaUploadResponse.builder()
                    .originalFilename(originalFilename)
                    .storedFilename(storedFilename)
                    .module(safeModule)
                    .relativePath(relativePath)
                    .url(url)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .build();

            return ResponseObject.successForward(response, "Upload anh thanh cong");
        } catch (IOException exception) {
            return ResponseObject.errorForward("Khong the luu file anh", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseObject<?> delete(String path) {
        if (path == null || path.isBlank()) {
            return ResponseObject.errorForward("Duong dan file khong hop le", HttpStatus.BAD_REQUEST);
        }

        Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
        String normalizedPath = path.replace("\\", "/").trim();
        if (normalizedPath.startsWith("/uploads/")) {
            normalizedPath = normalizedPath.substring("/uploads/".length());
        }
        if (normalizedPath.startsWith("uploads/")) {
            normalizedPath = normalizedPath.substring("uploads/".length());
        }

        Path target = root.resolve(normalizedPath).normalize();
        if (!target.startsWith(root)) {
            return ResponseObject.errorForward("Duong dan file khong hop le", HttpStatus.BAD_REQUEST);
        }

        try {
            if (Files.exists(target)) {
                Files.delete(target);
            }
            return ResponseObject.successForward(Map.of("deletedPath", path), "Xoa file thanh cong");
        } catch (IOException exception) {
            return ResponseObject.errorForward("Khong the xoa file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String normalizeModule(String module) {
        if (module == null || module.isBlank()) {
            return "common";
        }
        return module.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "-");
    }

    private String extractExtension(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return filename.substring(index).toLowerCase(Locale.ROOT);
    }
}
