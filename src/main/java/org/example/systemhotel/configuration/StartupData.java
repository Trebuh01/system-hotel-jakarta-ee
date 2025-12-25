package org.example.systemhotel.configuration;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.example.systemhotel.model.*;
import org.example.systemhotel.service.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class StartupData {

    @Inject
    private UserService userService;

    @Inject
    private RoomTypeService roomTypeService;

    @Inject
    private ReservationService reservationService;

    public void onStart(@Observes @Initialized(ApplicationScoped.class) Object event) {

        RoomType single = new RoomType();
        single.setName("Pokoj jednoosobowy");
        single.setCapacity(1);
        single.setPricePerNight(BigDecimal.valueOf(200));

        RoomType doubleRoom = new RoomType();
        doubleRoom.setName("Pokoj dwuosobowy");
        doubleRoom.setCapacity(2);
        doubleRoom.setPricePerNight(BigDecimal.valueOf(350));

        RoomType suite = new RoomType();
        suite.setName("Apartament");
        suite.setCapacity(4);
        suite.setPricePerNight(BigDecimal.valueOf(600));

        roomTypeService.addInitial(single);
        roomTypeService.addInitial(doubleRoom);
        roomTypeService.addInitial(suite);

        User admin = userService.fetchByLogin("admin")
                .orElseGet(() -> userService.register(
                        new User(
                                "admin",
                                "Admin Adminowski",
                                LocalDate.of(1990, 1, 1),
                                "admin@example.com",
                                "admin",
                                "admin"
                        )
                ));

        User exampleUser1 = userService.fetchByLogin("user1")
                .orElseGet(() -> userService.register(
                        new User(
                                "user1",
                                "user1 user1nazwisko",
                                LocalDate.of(1991, 2, 5),
                                "user1@example.com",
                                "user",
                                "user"
                        )
                ));

        User exampleUser2 = userService.fetchByLogin("user2")
                .orElseGet(() -> userService.register(
                        new User(
                                "user2",
                                "user2 user2nazwisko",
                                LocalDate.of(1996, 5, 17),
                                "user2@example.com",
                                "user",
                                "user"
                        )
                ));

        if (reservationService.getByCodeInternal("RES-101").isEmpty()) {
            Reservation r1 = new Reservation();
            r1.setCode("RES-101");
            r1.setRoomType(single);
            r1.setUser(exampleUser1);
            r1.setCheckIn(LocalDate.of(2025, 11, 1));
            r1.setCheckOut(LocalDate.of(2025, 11, 3));
            r1.setStatus(ReservationStatus.CONFIRMED);
            r1.setTotalPrice(BigDecimal.valueOf(400));
            reservationService.addInitial(r1);
        }

        if (reservationService.getByCodeInternal("RES-102").isEmpty()) {
            Reservation r2 = new Reservation();
            r2.setCode("RES-102");
            r2.setRoomType(suite);
            r2.setUser(exampleUser2);
            r2.setCheckIn(LocalDate.of(2025, 12, 10));
            r2.setCheckOut(LocalDate.of(2025, 12, 15));
            r2.setStatus(ReservationStatus.NEW);
            r2.setTotalPrice(BigDecimal.valueOf(3000));
            reservationService.addInitial(r2);
        }

        System.out.println("Room types:");
        for (var rt : roomTypeService.getAllInternal()) {
            System.out.println("Name: " + rt.getName());
            System.out.println("Capacity: " + rt.getCapacity());
            System.out.println("Price per night: " + rt.getPricePerNight());
            System.out.println();
        }

        System.out.println("Reservations:");
        for (var r : reservationService.getAll()) {
            System.out.println("Code: " + r.getCode());
            System.out.println("Room type: " + r.getRoomType().getName());
            String userName = (r.getUser() != null) ? r.getUser().getFullName() : "(brak)";
            System.out.println("User: " + userName);
            System.out.println("Status: " + r.getStatus());
            System.out.println();
        }
    }
}
