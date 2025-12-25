package org.example.systemhotel.repository;

import jakarta.enterprise.context.ApplicationScoped;
import org.example.systemhotel.model.Reservation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.*;
import org.example.systemhotel.model.User;
import jakarta.enterprise.context.Dependent;

@Dependent
public class ReservationRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(Reservation reservation) {
        if (reservation.getCode() == null) {
            throw new IllegalArgumentException("Reservation.code must be set before persist/merge");
        }

        if (reservation.getUser() != null && reservation.getUser().getId() != null) {
            User managedUser = em.getReference(User.class, reservation.getUser().getId());
            reservation.setUser(managedUser);
        }

        if (em.find(Reservation.class, reservation.getCode()) == null) {
            em.persist(reservation);
        } else {
            em.merge(reservation);
        }
    }

    public List<Reservation> findAll() {
        return em.createQuery("SELECT r FROM Reservation r", Reservation.class).getResultList();
    }

    public void deleteByCode(String code) {
        Reservation managed = em.find(Reservation.class, code);
        if (managed != null) em.remove(managed);
    }

    public Optional<Reservation> findByCode(String code) {
        return Optional.ofNullable(em.find(Reservation.class, code));
    }

    public List<Reservation> findByRoomTypeName(String roomTypeName) {
        return em.createQuery(
                "SELECT r FROM Reservation r WHERE r.roomType.name = :name",
                Reservation.class
        ).setParameter("name", roomTypeName).getResultList();
    }

    public int deleteByRoomTypeName(String roomTypeName) {
        return em.createQuery(
                "DELETE FROM Reservation r WHERE r.roomType.name = :name"
        ).setParameter("name", roomTypeName).executeUpdate();
    }

    public void update(Reservation reservation) {
        if (reservation.getUser() != null && reservation.getUser().getId() != null) {
            User managedUser = em.getReference(User.class, reservation.getUser().getId());
            reservation.setUser(managedUser);
        }
        em.merge(reservation);
    }
    public List<Reservation> findByRoomTypeNameAndUserLogin(String roomTypeName, String login) {
        return em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.roomType.name = :name AND r.user.login = :login",
                        Reservation.class
                )
                .setParameter("name", roomTypeName)
                .setParameter("login", login)
                .getResultList();
    }

    public Optional<Reservation> findByCodeAndUserLogin(String code, String login) {
        List<Reservation> result = em.createQuery(
                        "SELECT r FROM Reservation r WHERE r.code = :code AND r.user.login = :login",
                        Reservation.class
                )
                .setParameter("code", code)
                .setParameter("login", login)
                .getResultList();
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(result.get(0));
    }
}
