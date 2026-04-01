package com.lugo.teams.reservs.application.dto.field;

import com.lugo.teams.reservs.domain.model.FieldType;
import com.lugo.teams.reservs.domain.model.SurfaceType;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO para crear/actualizar una cancha.
 * Incluye los datos básicos y las fotos subidas (máximo 2).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldRequestDTO {

    // ---------- RELACIONES ----------
    @NotNull(message = "venueId es obligatorio")
    private Long venueId;

    // ---------- DATOS BÁSICOS ----------
    @NotBlank(message = "name es obligatorio")
    private String name;

    @NotNull(message = "surface es obligatorio")
    private SurfaceType surface;

    @NotNull(message = "capacityPlayers es obligatorio")
    @Min(value = 1, message = "capacityPlayers mínimo 1")
    private Integer capacityPlayers;

    @NotNull(message = "pricePerHour es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "pricePerHour debe ser mayor que 0")
    private BigDecimal pricePerHour;

    // ---------- CONFIGURACIÓN OPERATIVA ----------
    @NotNull(message = "slotMinutes es obligatorio")
    @Min(value = 1, message = "slotMinutes mínimo 1 (minutos)")
    @Builder.Default
    private Integer slotMinutes = 60;

    @NotNull(message = "openHour es obligatorio")
    @Min(value = 0, message = "openHour mínimo 0")
    @Max(value = 23, message = "openHour máximo 23")
    @Builder.Default
    private Integer openHour = 6;

    @NotNull(message = "closeHour es obligatorio")
    @Min(value = 1, message = "closeHour mínimo 1")
    @Max(value = 24, message = "closeHour máximo 24")
    @Builder.Default
    private Integer closeHour = 23;

    @NotNull(message = "minBookingHours es obligatorio")
    @Min(value = 1, message = "minBookingHours mínimo 1")
    @Builder.Default
    private Integer minBookingHours = 1;

    // ---------- ESTADO ----------
    @Builder.Default
    private Boolean active = true;

    // ---------- FOTOS (persistidas) ----------
    private List<String> photos;

    // ---------- ARCHIVOS SUBIDOS (máximo 2) ----------
    // No se valida con @NotNull porque es opcional
    private List<MultipartFile> photoFiles;

    // ---------- VALIDACIÓN DE HORARIO ----------
    @AssertTrue(message = "openHour debe ser menor que closeHour")
    private boolean isHoursRangeValid() {
        if (openHour == null || closeHour == null) return true; // ya validados por @NotNull
        return openHour < closeHour;
    }
    @NotNull(message = "Debes seleccionar un tipo de cancha")
    private FieldType fieldType;
    // ---------- VALIDACIÓN DE CAPACIDAD (se puede añadir si se quiere) ----------
    // ya está cubierta con @Min en capacityPlayers
}