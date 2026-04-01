package com.lugo.teams.reservs.infrastructure.web.owner;

import com.lugo.teams.reservs.application.dto.field.FieldDTO;
import com.lugo.teams.reservs.application.dto.field.FieldRequestDTO;
import com.lugo.teams.reservs.application.dto.venue.VenueResponseDTO;
import com.lugo.teams.reservs.application.service.FieldService;
import com.lugo.teams.reservs.application.service.VenueService;
import com.lugo.teams.reservs.application.service.storage.FileStorageService;
import com.lugo.teams.reservs.domain.model.FieldType;
import com.lugo.teams.reservs.domain.model.SurfaceType;
import com.lugo.teams.reservs.shared.exception.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard/owner/venues/{venueId}/fields")
@RequiredArgsConstructor
@Slf4j
public class OwnerFieldController {

    private final FieldService fieldService;
    private final VenueService venueService;
    private final FileStorageService fileStorageService;

    // Listar canchas
    @GetMapping
    public String list(@PathVariable Long venueId,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        try {
            VenueResponseDTO venue = venueService.findById(venueId)
                    .orElseThrow(() -> new IllegalArgumentException("Venue no encontrado: " + venueId));
            model.addAttribute("venue", venue);
            model.addAttribute("fields", fieldService.findByVenueId(venueId));
            model.addAttribute("venueId", venueId);
            return "dashboard/owner/fields";
        } catch (Exception e) {
            log.error("Error cargando canchas para venueId={}", venueId, e);
            redirectAttributes.addFlashAttribute("error", "El complejo no existe o no tienes acceso.");
            return "redirect:/dashboard/owner/venues";
        }
    }

    // Formulario de nueva cancha
    @GetMapping("/new")
    public String newForm(@PathVariable Long venueId, Model model) {
        VenueResponseDTO venue = venueService.findById(venueId)
                .orElseThrow(() -> new IllegalArgumentException("Venue no encontrado: " + venueId));
        model.addAttribute("venue", venue);
        model.addAttribute("field", new FieldRequestDTO());
        model.addAttribute("venueId", venueId);
        model.addAttribute("fieldTypes", FieldType.values());
        model.addAttribute("surfaceTypes", SurfaceType.values());
        // Importante: no hay editingId, por lo que el formulario usará la acción de creación
        return "dashboard/owner/field-form";
    }

    // Crear cancha
    @PostMapping
    public String create(@PathVariable Long venueId,
                         @Valid @ModelAttribute("field") FieldRequestDTO dto,
                         BindingResult br,
                         Model model,
                         RedirectAttributes ra) {

        log.info("Creando cancha para venueId={}", venueId);

        VenueResponseDTO venue = venueService.findById(venueId)
                .orElseThrow(() -> new IllegalArgumentException("Venue no encontrado: " + venueId));

        if (br.hasErrors()) {
            model.addAttribute("venue", venue);
            model.addAttribute("venueId", venueId);
            model.addAttribute("fieldTypes", FieldType.values());
            model.addAttribute("surfaceTypes", SurfaceType.values());
            return "dashboard/owner/field-form";
        }

        try {
            dto.setVenueId(venueId);
            FieldDTO created = fieldService.createField(venueId, dto);

            // Procesar fotos
            if (dto.getPhotoFiles() != null && !dto.getPhotoFiles().isEmpty()) {
                List<MultipartFile> limited = dto.getPhotoFiles().stream()
                        .limit(2)
                        .collect(Collectors.toList());
                List<String> photoPaths = fileStorageService.saveFiles(limited, venue.getOwner().getId(), "fields", created.getId(), "field_photo");
                if (!photoPaths.isEmpty()) {
                    FieldDTO updateDto = FieldDTO.builder()
                            .id(created.getId())
                            .photos(photoPaths)
                            .build();
                    fieldService.updateField(created.getId(), updateDto);
                }
            }

            ra.addFlashAttribute("success", "Cancha creada correctamente (ID " + created.getId() + ")");
            return "redirect:/dashboard/owner/venues/" + venueId + "/fields";

        } catch (Exception ex) {
            log.error("Error creando cancha", ex);
            model.addAttribute("error", "Error al crear la cancha: " + ex.getMessage());
            model.addAttribute("venue", venue);
            model.addAttribute("venueId", venueId);
            model.addAttribute("fieldTypes", FieldType.values());
            model.addAttribute("surfaceTypes", SurfaceType.values());
            return "dashboard/owner/field-form";
        }
    }

    // Formulario de edición
    @GetMapping("/{fieldId}/edit")
    public String editForm(@PathVariable Long venueId,
                           @PathVariable Long fieldId,
                           Model model) {
        VenueResponseDTO venue = venueService.findById(venueId)
                .orElseThrow(() -> new IllegalArgumentException("Venue no encontrado: " + venueId));
        FieldDTO field = fieldService.findById(fieldId)
                .orElseThrow(() -> new IllegalArgumentException("Cancha no encontrada: " + fieldId));

        FieldRequestDTO dto = FieldRequestDTO.builder()
                .venueId(field.getVenueId())
                .name(field.getName())
                .fieldType(field.getFieldType())
                .surface(field.getSurface())
                .capacityPlayers(field.getCapacityPlayers())
                .pricePerHour(field.getPricePerHour())
                .slotMinutes(field.getSlotMinutes())
                .openHour(field.getOpenHour())
                .closeHour(field.getCloseHour())
                .minBookingHours(field.getMinBookingHours())
                .active(field.getActive())
                .photos(field.getPhotos())
                .build();

        model.addAttribute("field", dto);
        model.addAttribute("venue", venue);
        model.addAttribute("venueId", venueId);
        model.addAttribute("fieldId", fieldId);
        model.addAttribute("editingId", fieldId);
        model.addAttribute("fieldTypes", FieldType.values());
        model.addAttribute("surfaceTypes", SurfaceType.values());

        return "dashboard/owner/field-form";
    }

    // Actualizar cancha
    @PostMapping("/{fieldId}/edit")
    public String update(@PathVariable Long venueId,
                         @PathVariable Long fieldId,
                         @Valid @ModelAttribute("field") FieldRequestDTO dto,
                         BindingResult br,
                         Model model,
                         RedirectAttributes ra) {

        VenueResponseDTO venue = venueService.findById(venueId)
                .orElseThrow(() -> new IllegalArgumentException("Venue no encontrado: " + venueId));

        if (br.hasErrors()) {
            model.addAttribute("venue", venue);
            model.addAttribute("venueId", venueId);
            model.addAttribute("fieldId", fieldId);
            model.addAttribute("editingId", fieldId);
            model.addAttribute("fieldTypes", FieldType.values());
            model.addAttribute("surfaceTypes", SurfaceType.values());
            return "dashboard/owner/field-form";
        }

        try {
            dto.setVenueId(venueId);

            // Procesar fotos nuevas
            List<String> finalPhotos = dto.getPhotos() != null ? dto.getPhotos() : new ArrayList<>();
            if (dto.getPhotoFiles() != null && !dto.getPhotoFiles().isEmpty()) {
                List<MultipartFile> limited = dto.getPhotoFiles().stream()
                        .limit(2)
                        .collect(Collectors.toList());
                List<String> newPhotos = fileStorageService.saveFiles(limited, venue.getOwner().getId(), "fields", fieldId, "field_photo");
                if (!newPhotos.isEmpty()) {
                    // Combinar: mantener hasta 2 fotos en total
                    finalPhotos = finalPhotos.stream()
                            .limit(2 - newPhotos.size())
                            .collect(Collectors.toList());
                    finalPhotos.addAll(newPhotos);
                }
            }

            // Construir DTO de actualización
            FieldDTO updateDto = FieldDTO.builder()
                    .id(fieldId)
                    .venueId(dto.getVenueId())
                    .name(dto.getName())
                    .fieldType(dto.getFieldType())
                    .surface(dto.getSurface())
                    .capacityPlayers(dto.getCapacityPlayers())
                    .pricePerHour(dto.getPricePerHour())
                    .slotMinutes(dto.getSlotMinutes())
                    .openHour(dto.getOpenHour())
                    .closeHour(dto.getCloseHour())
                    .minBookingHours(dto.getMinBookingHours())
                    .active(dto.getActive())
                    .photos(finalPhotos)
                    .build();

            FieldDTO updated = fieldService.updateField(fieldId, updateDto);
            ra.addFlashAttribute("success", "Cancha actualizada correctamente (ID " + updated.getId() + ")");
            return "redirect:/dashboard/owner/venues/" + venueId + "/fields";

        } catch (Exception ex) {
            log.error("Error actualizando cancha", ex);
            model.addAttribute("error", "Error al actualizar la cancha: " + ex.getMessage());
            model.addAttribute("venue", venue);
            model.addAttribute("venueId", venueId);
            model.addAttribute("fieldId", fieldId);
            model.addAttribute("editingId", fieldId);
            model.addAttribute("fieldTypes", FieldType.values());
            model.addAttribute("surfaceTypes", SurfaceType.values());
            return "dashboard/owner/field-form";
        }
    }

    @PostMapping("/{fieldId}/delete")
    public String delete(@PathVariable Long venueId,
                         @PathVariable Long fieldId,
                         RedirectAttributes ra) {
        try {
            fieldService.deleteField(fieldId);
            ra.addFlashAttribute("success", "Cancha eliminada correctamente.");
        } catch (NotFoundException e) {
            ra.addFlashAttribute("error", "La cancha no existe.");
        } catch (IllegalStateException e) { // <- Cambia BusinessException por IllegalStateException
            ra.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            log.error("Error eliminando cancha", e);
            ra.addFlashAttribute("error", "Error inesperado al eliminar la cancha.");
        }
        return "redirect:/dashboard/owner/venues/" + venueId + "/fields";
    }
}