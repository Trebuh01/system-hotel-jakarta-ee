package org.example.systemhotel.repository;

import jakarta.enterprise.context.ApplicationScoped;
import org.example.systemhotel.model.RoomType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.*;
import jakarta.enterprise.context.Dependent;

@Dependent
public class RoomTypeRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(RoomType type) {
        RoomType existing = em.find(RoomType.class, type.getName());
        if (existing == null) {
            em.persist(type);
        } else {
            existing.setCapacity(type.getCapacity());
            existing.setPricePerNight(type.getPricePerNight());
        }
    }

    public List<RoomType> findAll() {
        return em.createQuery("SELECT r FROM RoomType r", RoomType.class).getResultList();
    }

    public Optional<RoomType> findByName(String name) {
        return Optional.ofNullable(em.find(RoomType.class, name));
    }

    public void deleteByName(String name) {
        RoomType managed = em.find(RoomType.class, name);
        if (managed != null) {
            em.remove(managed);
        }
    }

}
