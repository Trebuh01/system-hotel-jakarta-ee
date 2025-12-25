package org.example.systemhotel.service;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.repository.RoomTypeRepository;
import jakarta.annotation.security.PermitAll;
import java.util.List;
import java.util.Optional;

@LocalBean
@Stateless
public class RoomTypeService {

    @Inject
    private RoomTypeRepository repository;

    @Inject
    private ReservationService reservationService;


    @RolesAllowed("admin")
    public void add(RoomType roomType) {
        repository.save(roomType);
    }

    @PermitAll
    public void addInitial(RoomType roomType) {
        repository.save(roomType);
    }

    @RolesAllowed({"admin", "user"})
    public List<RoomType> getAll() {
        return repository.findAll();
    }

    @PermitAll
    public List<RoomType> getAllInternal() {
        return repository.findAll();
    }

    @RolesAllowed({"admin", "user"})
    public Optional<RoomType> getByName(String name) {
        return repository.findByName(name);
    }

    @RolesAllowed("admin")
    public void removeWithReservations(String name) {
        reservationService.deleteByRoomTypeName(name);
        repository.deleteByName(name);
    }
}
