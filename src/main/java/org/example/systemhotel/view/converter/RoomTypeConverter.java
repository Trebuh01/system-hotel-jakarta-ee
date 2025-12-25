package org.example.systemhotel.view.converter;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Inject;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.service.RoomTypeService;

import java.util.Optional;

@FacesConverter(value = "roomTypeConverter", managed = true)
@ApplicationScoped
public class RoomTypeConverter implements Converter<RoomType> {

    @Inject
    private RoomTypeService roomTypeService;

    @Override
    public RoomType getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        Optional<RoomType> opt = roomTypeService.getByName(value);
        return opt.orElse(null);
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, RoomType value) {
        if (value == null) {
            return "";
        }
        return value.getName();
    }
}
