package com.lugo.teams.reservs.domain.repository;

import com.lugo.teams.reservs.domain.model.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface FieldRepository {
    Field save(Field field);
    Optional<Field> findById(Long id);
    List<Field> findByVenueId(Long venueId);
    List<Field> findByActiveTrue();
    void deleteById(Long id);
    // nuevo: devuelve entidad con detalles (coincide con DataFieldRepository.findWithDetailsById)
    Optional<Field> findWithDetailsById(Long id);

    List<LocalTime> findBookedStartTimesForDate(Field field, LocalDate date);

}
