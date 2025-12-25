package org.example.systemhotel.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.systemhotel.model.RoomType;
import org.example.systemhotel.service.RoomTypeService;
import jakarta.annotation.security.RolesAllowed;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.HttpHeaders;

@RequestScoped
@Path("/roomtypes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomTypeResource {

    @Inject
    private RoomTypeService roomTypeService;

    @Context
    private SecurityContext securityContext;

    @Context
    private HttpHeaders httpHeaders;

    @GET
    @RolesAllowed({"admin", "user"})
    public Response getAll() {
        List<RoomType> list = roomTypeService.getAll();
        return Response.ok(list).build();
    }

    @GET
    @Path("/{name}")
    @RolesAllowed({"admin", "user"})
    public Response getOne(@PathParam("name") String name) {
        Optional<RoomType> opt = roomTypeService.getByName(name);
        if (opt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(opt.get()).build();
    }

    @POST
    @RolesAllowed("admin")
    public Response create(RoomType body, @Context UriInfo uriInfo) {
        if (body == null || body.getName() == null || body.getName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"name is required\"}").build();
        }
        if (roomTypeService.getByName(body.getName()).isPresent()) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"room type with this name already exists\"}")
                    .build();
        }

        roomTypeService.add(body);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(body.getName())
                .build();
        return Response.created(location).entity(body).build();
    }

    @PUT
    @Path("/{name}")
    @RolesAllowed("admin")
    public Response update(@PathParam("name") String name, RoomType body) {
        if (body == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"body is required\"}").build();
        }

        Optional<RoomType> existing = roomTypeService.getByName(name);
        if (existing.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        RoomType updated = new RoomType();
        updated.setName(name);
        updated.setCapacity(body.getCapacity());
        updated.setPricePerNight(body.getPricePerNight());

        roomTypeService.add(updated);

        return Response.ok(updated).build();
    }


    @DELETE
    @Path("/{name}")
    @RolesAllowed("admin")
    public Response delete(@PathParam("name") String name) {
        Optional<RoomType> existing = roomTypeService.getByName(name);
        if (existing.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        roomTypeService.removeWithReservations(name);
        return Response.noContent().build();
    }
}
