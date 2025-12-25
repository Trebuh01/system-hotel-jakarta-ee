package org.example.systemhotel.view;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.service.RoomTypeService;
import jakarta.annotation.security.RolesAllowed;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
@RolesAllowed({"admin", "user"})
public class RoomTypeListView implements Serializable {

    @Inject
    private RoomTypeService roomTypeService;

    public List<RoomType> getRoomTypes() {
        return roomTypeService.getAll();
    }

    public String delete(String name) {
        roomTypeService.removeWithReservations(name);
        return null;
    }
}
