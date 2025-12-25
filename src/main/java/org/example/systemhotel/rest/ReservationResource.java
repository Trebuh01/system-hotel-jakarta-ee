package org.example.systemhotel.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.example.systemhotel.model.Reservation;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.service.ReservationService;
import org.example.systemhotel.service.RoomTypeService;
import jakarta.annotation.security.RolesAllowed;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@RequestScoped
@Path("/roomtypes/{name}/reservations")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ReservationResource {

    @Inject
    ReservationService reservationService;

    @Inject
    RoomTypeService roomTypeService;

    @PathParam("name")
    String roomTypeName;

    @GET
    @RolesAllowed({"admin", "user"})
    public Response list() {
        Optional<RoomType> rt = roomTypeService.getByName(roomTypeName);
        if (rt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        List<Reservation> list = reservationService.findByRoomTypeName(roomTypeName);
        return Response.ok(list).build();
    }

    @GET
    @Path("/{code}")
    @RolesAllowed({"admin", "user"})
    public Response getOne(@PathParam("code") String code) {
        Optional<Reservation> opt = reservationService.getByCode(code);
        if (opt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Reservation r = opt.get();
        if (r.getRoomType() == null || !roomTypeName.equals(r.getRoomType().getName())) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(r).build();
    }

    @POST
    @RolesAllowed({"user"})
    public Response create(Reservation incoming, @Context UriInfo uriInfo) {
        Optional<RoomType> rt = roomTypeService.getByName(roomTypeName);
        if (rt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).entity("RoomType not found").build();
        }

        incoming.setRoomType(rt.get());

        if (incoming.getCode() == null || incoming.getCode().isEmpty()) {
            incoming.setCode("RES-" + System.currentTimeMillis());
        } else {
            if (reservationService.getByCode(incoming.getCode()).isPresent()) {
                return Response.status(Response.Status.CONFLICT).entity("Reservation code already exists").build();
            }
        }

        reservationService.add(incoming);

        URI location = uriInfo.getAbsolutePathBuilder().path(incoming.getCode()).build();
        return Response.created(location).entity(incoming).build();
    }

    @PUT
    @Path("/{code}")
    @RolesAllowed({"admin", "user"})
    public Response update(@PathParam("code") String code, Reservation incoming) {
        Optional<Reservation> opt = reservationService.getByCode(code);
        if (opt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Reservation existing = opt.get();

        if (existing.getRoomType() == null || !roomTypeName.equals(existing.getRoomType().getName())) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Optional<RoomType> opt2 = roomTypeService.getByName(roomTypeName);
        if (opt2.isPresent()) {
            RoomType rt = opt2.get();
            existing.setRoomType(rt);
        }

        existing.setCode(code);

        existing.setCheckIn(incoming.getCheckIn());
        existing.setCheckOut(incoming.getCheckOut());
        existing.setStatus(incoming.getStatus());
        existing.setTotalPrice(incoming.getTotalPrice());

        reservationService.saveOrUpdate(existing);

        return Response.ok(existing).build();
    }

    @DELETE
    @Path("/{code}")
    @RolesAllowed({"admin", "user"})
    public Response delete(@PathParam("code") String code) {
        Optional<Reservation> opt = reservationService.getByCode(code);
        if (opt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Reservation r = opt.get();
        if (r.getRoomType() == null || !roomTypeName.equals(r.getRoomType().getName())) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        reservationService.deleteByCode(code);
        return Response.noContent().build();
    }
}
