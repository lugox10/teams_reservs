package com.lugo.teams.reservs.application.service.impl;

import com.lugo.teams.reservs.application.dto.field.FieldDTO;
import com.lugo.teams.reservs.application.dto.field.FieldDetailDTO;
import com.lugo.teams.reservs.application.dto.field.FieldRequestDTO;
import com.lugo.teams.reservs.application.dto.field.FieldSummaryDTO;
import com.lugo.teams.reservs.application.mapper.FieldMapper;
import com.lugo.teams.reservs.domain.model.Field;
import com.lugo.teams.reservs.domain.model.Venue;
import com.lugo.teams.reservs.domain.repository.FieldRepository;
import com.lugo.teams.reservs.domain.repository.ReservationRepository;
import com.lugo.teams.reservs.domain.repository.VenueRepository;
import com.lugo.teams.reservs.application.service.FieldService;
import com.lugo.teams.reservs.application.service.ReservationService;
import com.lugo.teams.reservs.shared.exception.BadRequestException;
import com.lugo.teams.reservs.shared.exception.NotFoundException;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FieldServiceImpl implements FieldService {

    private static final Logger log = LoggerFactory.getLogger(FieldServiceImpl.class);

    private final FieldRepository fieldRepository;
    private final VenueRepository venueRepository;
    private final FieldMapper mapper;
    private final MeterRegistry meterRegistry;
    private final ReservationService reservationService;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional
    public FieldDTO createField(Long venueId, FieldRequestDTO dto) {
        if (dto == null) throw new BadRequestException("FieldRequestDTO es requerido");
        if (dto.getVenueId() == null) throw new BadRequestException("venueId es requerido");
        if (!dto.getVenueId().equals(venueId))
            throw new BadRequestException("venueId no coincide con la ruta");
        if (dto.getName() == null || dto.getName().trim().isEmpty())
            throw new BadRequestException("name es requerido");

        Venue venue = venueRepository.findById(dto.getVenueId())
                .orElseThrow(() -> new NotFoundException("Venue no encontrado: " + dto.getVenueId()));

        Field field = FieldMapper.toEntity(dto, venue);
        Field saved = fieldRepository.save(field);

        meterRegistry.counter("field.created").increment();
        log.info("Field creado id={} venueId={} name={}", saved.getId(), venue.getId(), saved.getName());

        return mapper.toDTO(saved);
    }

    @Override
    @Transactional
    public FieldDTO updateField(Long id, FieldDTO dto) {
        if (id == null) throw new BadRequestException("id es requerido");
        if (dto == null) throw new BadRequestException("FieldDTO es requerido");

        Field existing = fieldRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Field no encontrado: " + id));

        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getFieldType() != null) existing.setFieldType(dto.getFieldType());
        if (dto.getSurface() != null) existing.setSurface(dto.getSurface());
        if (dto.getCapacityPlayers() != null) {
            if (dto.getCapacityPlayers() < 1)
                throw new BadRequestException("capacityPlayers debe ser >= 1");
            existing.setCapacityPlayers(dto.getCapacityPlayers());
        }
        if (dto.getPricePerHour() != null) existing.setPricePerHour(dto.getPricePerHour());
        if (dto.getPhotos() != null) existing.setPhotos(dto.getPhotos());
        if (dto.getActive() != null) existing.setActive(dto.getActive());

        if (dto.getVenueId() != null &&
                !dto.getVenueId().equals(existing.getVenue() != null ? existing.getVenue().getId() : null)) {

            Venue v = venueRepository.findById(dto.getVenueId())
                    .orElseThrow(() -> new NotFoundException("Venue no encontrado: " + dto.getVenueId()));
            existing.setVenue(v);
        }

        Field saved = fieldRepository.save(existing);
        meterRegistry.counter("field.updated").increment();
        log.info("Field actualizado id={} name={} active={}", saved.getId(), saved.getName(), saved.isActive());
        return mapper.toDTO(saved);
    }

    @Override
    public Optional<FieldDTO> findById(Long id) {
        if (id == null) throw new BadRequestException("id es requerido");
        return fieldRepository.findById(id).map(mapper::toDTO);
    }

    @Override
    public List<FieldDetailDTO> findByVenueId(Long venueId) {
        if (venueId == null) throw new BadRequestException("venueId es requerido");

        List<Field> fields = fieldRepository.findByVenueId(venueId);
        if (fields == null || fields.isEmpty()) return List.of();

        return fields.stream().map(mapper::toDetailDTO).collect(Collectors.toList());
    }

    @Override
    public List<FieldDTO> findActiveFields() {
        var list = fieldRepository.findByActiveTrue();
        return list == null ? List.of() : list.stream().map(mapper::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FieldDetailDTO> findDetailById(Long id) {
        if (id == null) throw new BadRequestException("id es requerido");
        return fieldRepository.findWithDetailsById(id).map(mapper::toDetailDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalTime> getBookedHoursForDate(Long fieldId, LocalDate date) {
        Field field = fieldRepository.findById(fieldId)
                .orElseThrow(() -> new NotFoundException("Field no encontrado: " + fieldId));

        return reservationService.findByField(fieldId).stream()
                .filter(r -> r.getStartDateTime().toLocalDate().equals(date))
                .flatMap(r -> {
                    int start = r.getStartDateTime().getHour();
                    int end = r.getEndDateTime().getHour();
                    return java.util.stream.IntStream.range(start, end)
                            .mapToObj(h -> LocalTime.of(h, 0));
                })
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<FieldSummaryDTO> findSummariesByVenueId(Long id) {
        if (id == null) throw new BadRequestException("id es requerido");
        var list = fieldRepository.findByVenueId(id);
        return list == null ? List.of() : list.stream().map(mapper::toSummary).collect(Collectors.toList());
    }

    @Override
    public void deleteField(Long id) {
        Field field = fieldRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cancha no encontrada"));

        // Verificar reservas futuras usando el repositorio de reservas
        if (reservationRepository.existsByFieldIdAndStartDateTimeAfter(id, LocalDateTime.now())) {
            throw new IllegalStateException("No se puede eliminar la cancha porque tiene reservas programadas en el futuro.");
        }

        fieldRepository.deleteById(id);
    }
}
