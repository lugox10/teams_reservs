package com.lugo.teams.reservs.application.service.impl;

import com.lugo.teams.reservs.application.dto.venue.VenueListDTO;
import com.lugo.teams.reservs.application.dto.venue.VenueRequestDTO;
import com.lugo.teams.reservs.application.dto.venue.VenueResponseDTO;
import com.lugo.teams.reservs.application.mapper.VenueMapper;
import com.lugo.teams.reservs.application.service.FieldService;
import com.lugo.teams.reservs.application.service.VenueService;
import com.lugo.teams.reservs.application.service.storage.FileStorageService;
import com.lugo.teams.reservs.domain.model.Owner;
import com.lugo.teams.reservs.domain.model.Venue;
import com.lugo.teams.reservs.domain.repository.OwnerRepository;
import com.lugo.teams.reservs.domain.repository.VenueRepository;
import com.lugo.teams.reservs.shared.exception.BadRequestException;
import com.lugo.teams.reservs.shared.exception.NotFoundException;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private static final Logger log = LoggerFactory.getLogger(VenueServiceImpl.class);
    private final VenueRepository venueRepository;
    private final FieldService fieldService;
    private final FileStorageService fileStorageService;
    private final OwnerRepository ownerRepository;
    private final VenueMapper venueMapper;
    private final MeterRegistry meterRegistry;
    private final VenueMapper mapper;               // <-- Agregar mapper


    @Override
    @Transactional
    public VenueResponseDTO createVenue(VenueRequestDTO dto) {
        if (dto == null) throw new BadRequestException("VenueRequestDTO es requerido");
        if (dto.getOwnerId() == null) throw new BadRequestException("ownerId es requerido");

        Owner owner = ownerRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new NotFoundException("Owner no encontrado: " + dto.getOwnerId()));

        Venue venue = venueMapper.toEntity(dto, owner);
        log.debug("Antes de save - venue nombre={} ownerId={}", venue.getName(), owner.getId());

        // saveAndFlush fuerza el INSERT inmediato (útil para debugging y asegurar commit)
        Venue saved = venueRepository.saveAndFlush(venue);

        meterRegistry.counter("venue.created").increment();
        log.info("Venue creada id={} ownerId={} nombre={}",
                saved.getId(),
                saved.getOwner() != null ? saved.getOwner().getId() : null,
                saved.getName());

        return venueMapper.toResponseDTO(saved);
    }



    @Override
    public Optional<VenueResponseDTO> findById(Long id) {
        if (id == null) throw new BadRequestException("id es requerido");
        return venueRepository.findById(id).map(venueMapper::toResponseDTO);
    }

    @Override
    public List<VenueListDTO> findByOwnerId(Long ownerId) {
        return venueRepository.findByOwnerId(ownerId)
                .stream()
                .map(venue -> VenueListDTO.builder()
                        .id(venue.getId())
                        .name(venue.getName())
                        .address(venue.getAddress())
                        .timeZone(venue.getTimeZone())
                        .mainPhotoUrl(venue.getMainPhotoUrl())
                        .lat(venue.getLat())
                        .lng(venue.getLng())
                        .active(venue.isActive())
                        .allowOnsitePayment(venue.isAllowOnsitePayment())
                        .allowBankTransfer(venue.isAllowBankTransfer())
                        .allowOnlinePayment(venue.isAllowOnlinePayment())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<VenueResponseDTO> findActive() {
        List<Venue> venues = venueRepository.findByActiveTrue();
        return venues.stream().map(venueMapper::toResponseDTO).collect(Collectors.toList());
    }

    @Override
    public List<Venue> findEntitiesByOwnerId(Long ownerId) {
        if (ownerId == null) throw new IllegalArgumentException("ownerId es requerido");
        return venueRepository.findByOwnerId(ownerId);
    }

    @Override
    @Transactional
    public void updateVenuePhoto(Long venueId, String photoUrl) {
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new NotFoundException("Venue no encontrado: " + venueId));
        venue.setMainPhotoUrl(photoUrl);
        venueRepository.save(venue);
    }

    @Override
    @Transactional
    public VenueResponseDTO updateVenue(Long id, VenueRequestDTO dto) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Venue no encontrado: " + id));

        // Actualizar campos
        if (dto.getName() != null) venue.setName(dto.getName());
        if (dto.getAddress() != null) venue.setAddress(dto.getAddress());
        if (dto.getTimeZone() != null) venue.setTimeZone(dto.getTimeZone());
        if (dto.getLat() != null) venue.setLat(dto.getLat());
        if (dto.getLng() != null) venue.setLng(dto.getLng());
        if (dto.getActive() != null) venue.setActive(dto.getActive());
        if (dto.getAllowOnsitePayment() != null) venue.setAllowOnsitePayment(dto.getAllowOnsitePayment());
        if (dto.getAllowBankTransfer() != null) venue.setAllowBankTransfer(dto.getAllowBankTransfer());
        if (dto.getAllowOnlinePayment() != null) venue.setAllowOnlinePayment(dto.getAllowOnlinePayment());

        // Manejar la foto: si se subió una nueva, borrar la anterior y guardar la nueva.
        if (dto.getMainPhotoUrl() != null) {
            // Si la foto cambió, eliminar el archivo anterior
            if (venue.getMainPhotoUrl() != null && !venue.getMainPhotoUrl().equals(dto.getMainPhotoUrl())) {
                fileStorageService.deleteFile(venue.getMainPhotoUrl());   // Usar deleteFile
            }
            venue.setMainPhotoUrl(dto.getMainPhotoUrl());
        }

        venueRepository.save(venue);
        log.info("Venue actualizado id={}", venue.getId());
        return mapper.toResponseDTO(venue);          // <-- ahora sí encuentra el mapper
    }

    @Override
    @Transactional
    public void deleteVenue(Long id) {
        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Venue no encontrado: " + id));

        // Verificar si tiene canchas
        if (!fieldService.findByVenueId(id).isEmpty()) {
            throw new IllegalStateException("No se puede eliminar el complejo porque tiene canchas registradas.");
        }

        // Eliminar la foto asociada si existe
        if (venue.getMainPhotoUrl() != null) {
            fileStorageService.deleteFile(venue.getMainPhotoUrl());   // <-- Usar deleteFile
        }

        venueRepository.delete(venue);
        log.info("Venue eliminado id={}", id);
    }

}