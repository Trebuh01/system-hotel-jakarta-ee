package org.example.systemhotel.view;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.systemhotel.model.Reservation;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.service.ReservationService;
import org.example.systemhotel.service.RoomTypeService;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

@Named
@ViewScoped
public class RoomTypeDetailView implements Serializable {

    @Inject
    private RoomTypeService roomTypeService;

    @Inject
    private ReservationService reservationService;

    private String name;
    private RoomType roomType;
    private List<Reservation> reservations;

    @PostConstruct
    public void init() {
        name = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap().get("name");
        if (name != null) {
            Optional<RoomType> opt = roomTypeService.getByName(name);
            opt.ifPresent(rt -> {
                roomType = rt;
                reservations = reservationService.findByRoomTypeName(name);
            });
        }
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public String deleteReservation(String code) {
        reservationService.deleteByCode(code);
        // ooswiezam liste
        reservations = reservationService.findByRoomTypeName(name);
        return null;
    }
}
