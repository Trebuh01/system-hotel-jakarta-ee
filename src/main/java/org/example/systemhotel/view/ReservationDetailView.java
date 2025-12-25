package org.example.systemhotel.view;

import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.systemhotel.model.Reservation;
import org.example.systemhotel.service.ReservationService;

import java.io.Serializable;
import java.util.Optional;

@Named
@ViewScoped
public class ReservationDetailView implements Serializable {

    @Inject
    private ReservationService reservationService;

    private String code;
    private Reservation reservation;

    @PostConstruct
    public void init() {
        code = FacesContext.getCurrentInstance()
                .getExternalContext().getRequestParameterMap().get("code");
        if (code != null) {
            Optional<Reservation> opt = reservationService.getByCode(code);
            opt.ifPresent(r -> reservation = r);
        }
    }

    public Reservation getReservation() {
        return reservation;
    }
}
