package com.lugo.teams.reservs.application.dto.venue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VenueRequestDTO {
    @NotNull(message = "ownerId es requerido")
    private Long ownerId;

    @NotBlank(message = "name es requerido")
    private String name;

    private String address;
    private String timeZone;
    private String mainPhotoUrl; // ruta después de guardar
    private Double lat;
    private Double lng;
    private Boolean active;
    private Boolean allowOnsitePayment;
    private Boolean allowBankTransfer;
    private Boolean allowOnlinePayment;
    private List<String> photos; // galería (rutas)

    // Nuevos campos para subida de archivos
    private MultipartFile mainPhotoFile;   // foto principal
    private List<MultipartFile> galleryFiles; // hasta 2 fotos adicionales
}