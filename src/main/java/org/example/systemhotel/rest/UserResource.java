package org.example.systemhotel.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.example.systemhotel.model.User;
import org.example.systemhotel.service.UserService;
import jakarta.annotation.security.PermitAll;
import java.net.URI;

@RequestScoped
@Path("/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    private UserService userService;

    @POST
    @PermitAll
    public Response register(User incoming, @Context UriInfo uriInfo) {
        if (incoming == null
                || incoming.getLogin() == null || incoming.getLogin().isBlank()
                || incoming.getEmail() == null || incoming.getEmail().isBlank()
                || incoming.getPassword() == null || incoming.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"login, email and password are required\"}")
                    .build();
        }

        incoming.setRole("user");

        User saved = userService.register(incoming);

        saved.setPassword(null);

        URI location = uriInfo.getAbsolutePathBuilder()
                .path(saved.getId().toString())
                .build();

        return Response.created(location).entity(saved).build();
    }
}
