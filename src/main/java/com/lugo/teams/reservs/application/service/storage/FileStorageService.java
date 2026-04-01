package com.lugo.teams.reservs.application.service.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Guarda un archivo en la carpeta correspondiente.
     * @param file archivo subido
     * @param ownerId ID del owner (dueño)
     * @param entityType tipo de entidad (venues, fields)
     * @param entityId ID de la entidad (si ya existe, puede usarse en la ruta)
     * @param prefix prefijo para el nombre del archivo
     * @return ruta relativa guardada
     */
    public String saveFile(MultipartFile file, Long ownerId, String entityType, Long entityId, String prefix) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // Construir la ruta: uploads/owners/{ownerId}/{entityType}/{entityId}/
        Path uploadPath = Paths.get(uploadDir, "owners", ownerId.toString(), entityType);
        if (entityId != null) {
            uploadPath = uploadPath.resolve(entityId.toString());
        }
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String filename = prefix + "_" + UUID.randomUUID().toString() + extension;
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);

        // Devolver ruta relativa para guardar en BD
        String relativePath = Paths.get("owners", ownerId.toString(), entityType)
                .resolve(entityId != null ? entityId.toString() : "")
                .resolve(filename).toString().replace("\\", "/");
        return relativePath;
    }

    /**
     * Guarda múltiples archivos.
     */
    public List<String> saveFiles(List<MultipartFile> files, Long ownerId, String entityType, Long entityId, String prefix) throws IOException {
        List<String> paths = new ArrayList<>();
        if (files != null) {
            int i = 0;
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    String path = saveFile(file, ownerId, entityType, entityId, prefix + "_" + (i++));
                    if (path != null) {
                        paths.add(path);
                    }
                }
            }
        }
        return paths;
    }

    public boolean deleteFile(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return false;
        }

        try {
            Path filePath = Paths.get(uploadDir).resolve(relativePath).normalize();
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.info("Archivo eliminado: {}", filePath);
            } else {
                log.debug("Archivo no existía: {}", filePath);
            }
            return true; // no consideramos error si no existía
        } catch (IOException e) {
            log.error("Error al eliminar archivo {}: {}", relativePath, e.getMessage());
            return false;
        }
    }

    public boolean borrarArchivo(String relativePath) {
        return deleteFile(relativePath);
    }
}