package org.example.systemhotel.view;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.systemhotel.model.Reservation;
import org.example.systemhotel.model.ReservationStatus;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.model.User;
import org.example.systemhotel.service.ReservationService;
import org.example.systemhotel.service.RoomTypeService;
import org.example.systemhotel.service.UserService;
import jakarta.ejb.EJBException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.OptimisticLockException;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

@Named
@ViewScoped
public class ReservationFormView implements Serializable {

    @Inject
    private ReservationService reservationService;

    @Inject
    private RoomTypeService roomTypeService;

    @Inject
    private UserService userService;

    @Inject
    private FacesContext facesContext;

    private Reservation reservation;
    private List<RoomType> allRoomTypes;
    private List<User> allUsers;
    private boolean editMode;

    private Reservation dbReservation;

    private boolean optimisticLockFailed;

    @PostConstruct
    public void init() {
        allRoomTypes = roomTypeService.getAll();
        allUsers = userService.fetchAll();

        var params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();

        String codeParam = params.get("code");

        if (codeParam != null && !codeParam.isEmpty()) {
            Optional<Reservation> opt = reservationService.getByCode(codeParam);
            if (opt.isPresent()) {
                reservation = opt.get();
                editMode = true;
            } else {
                createEmptyReservation();
                editMode = false;
            }
        } else {
            // tryb dodawania
            createEmptyReservation();
            editMode = false;
        }
    }

    private void createEmptyReservation() {
        reservation = new Reservation();
        reservation.setCheckIn(LocalDate.now());
        reservation.setCheckOut(LocalDate.now().plusDays(1));
        reservation.setStatus(ReservationStatus.NEW);
        reservation.setTotalPrice(BigDecimal.ZERO);
    }

    public Reservation getReservation() {
        return reservation;
    }

    public List<RoomType> getAllRoomTypes() {
        return allRoomTypes;
    }

    public List<User> getAllUsers() {
        return allUsers;
    }

    public ReservationStatus[] getAllStatuses() {
        return ReservationStatus.values();
    }

    public boolean isEditMode() {
        return editMode;
    }
    public boolean isOptimisticLockFailed() {
        return optimisticLockFailed;
    }

    public Reservation getDbReservation() {
        return dbReservation;
    }
    public String save() {
        if (reservation.getCode() == null || reservation.getCode().isEmpty()) {
            String generated = "RES-" + System.currentTimeMillis();
            reservation.setCode(generated);
        }

        try {
            reservationService.saveOrUpdate(reservation);

            optimisticLockFailed = false;
            dbReservation = null;
            return "roomtypes.xhtml?faces-redirect=true";

        } catch (EJBException e) {
            if (isOptimisticLockException(e)) {
                handleOptimisticLockConflict();
                return null;
            } else {
                throw e;
            }
        } catch (OptimisticLockException e) {
            handleOptimisticLockConflict();
            return null;
        }
    }

    private boolean isOptimisticLockException(EJBException e) {
        Throwable cause = e.getCause();
        if (cause instanceof OptimisticLockException) {
            return true;
        }
        return cause != null && cause.getCause() instanceof OptimisticLockException;
    }

    private void handleOptimisticLockConflict() {
        optimisticLockFailed = true;

        Optional<Reservation> dbOpt = reservationService.getByCode(reservation.getCode());
        if (dbOpt.isPresent()) {
            dbReservation = dbOpt.get();
        }

        facesContext.addMessage(null,
                new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        "Rezerwacja zostala zmieniona przez innego uzytkownika " +
                                "Twoich zmian nie zapisano ponizej widzisz stan w bazie oraz swoje dane",
                        null
                )
        );
    }
}
