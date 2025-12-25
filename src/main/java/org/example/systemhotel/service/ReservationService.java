package org.example.systemhotel.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.systemhotel.model.Reservation;
import org.example.systemhotel.repository.ReservationRepository;
import java.util.Optional;
import java.util.List;
import jakarta.transaction.Transactional;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.ejb.SessionContext;
import jakarta.annotation.Resource;
import jakarta.annotation.security.RolesAllowed;
import org.example.systemhotel.model.User;
import jakarta.annotation.security.PermitAll;

@LocalBean
@Stateless
public class ReservationService {

    @Inject
    private ReservationRepository repository;

    @Inject
    private UserService userService;

    @Resource
    private SessionContext ctx;

    private String currentLogin() {
        return ctx.getCallerPrincipal() != null
                ? ctx.getCallerPrincipal().getName()
                : null;
    }

    @PermitAll
    public void addInitial(Reservation reservation) {
        repository.save(reservation);
    }

    @PermitAll
    public Optional<Reservation> getByCodeInternal(String code) {
        return repository.findByCode(code);
    }


    @RolesAllowed({"admin", "user"})
    public List<Reservation> findByRoomTypeName(String roomTypeName) {
        if (ctx.isCallerInRole("admin")) {
            return repository.findByRoomTypeName(roomTypeName);
        } else {
            String login = currentLogin();
            return repository.findByRoomTypeNameAndUserLogin(roomTypeName, login);
        }
    }

    @RolesAllowed({"admin", "user"})
    public Optional<Reservation> getByCode(String code) {
        if (ctx.isCallerInRole("admin")) {
            return repository.findByCode(code);
        } else {
            String login = currentLogin();
            return repository.findByCodeAndUserLogin(code, login);
        }
    }


    @RolesAllowed("user")
    public void add(Reservation reservation) {
        String login = currentLogin();
        if (login == null) {
            throw new SecurityException("No authenticated user");
        }

        User owner = userService.fetchByLogin(login)
                .orElseThrow(() -> new IllegalStateException("Current user not found in DB"));

        reservation.setUser(owner);
        repository.save(reservation);
    }


    @RolesAllowed({"admin", "user"})
    public void deleteByCode(String code) {
        if (ctx.isCallerInRole("admin")) {
            repository.deleteByCode(code);
        } else {
            String login = currentLogin();
            Optional<Reservation> opt = repository.findByCodeAndUserLogin(code, login);
            if (opt.isPresent()) {
                repository.deleteByCode(code);
            } else {
                throw new SecurityException("Cannot delete reservation of another user");
            }
        }
    }

    @RolesAllowed({"admin", "user"})
    public void saveOrUpdate(Reservation reservation) {
        if (ctx.isCallerInRole("admin")) {
            repository.save(reservation);
        } else {
            String login = currentLogin();
            if (reservation.getCode() == null) {
                add(reservation);
            } else {
                Optional<Reservation> existingOpt =
                        repository.findByCodeAndUserLogin(reservation.getCode(), login);
                if (existingOpt.isEmpty()) {
                    throw new SecurityException("Cannot modify reservation of another user");
                }
                reservation.setUser(existingOpt.get().getUser());
                repository.save(reservation);
            }
        }
    }

    @RolesAllowed("admin")
    public void deleteByRoomTypeName(String roomTypeName) {
        repository.deleteByRoomTypeName(roomTypeName);
    }


    @PermitAll
    public List<Reservation> getAll() {
        return repository.findAll();
    }
}
