package org.example.systemhotel.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.systemhotel.model.User;
import org.example.systemhotel.service.UserService;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import jakarta.enterprise.inject.spi.CDI;

import java.util.Optional;
import java.util.UUID;

@WebServlet("/api/users/*")
public class UserServlet extends HttpServlet {

    @Inject
    private UserService userService;

    private ObjectMapper jsonMapper;

    @Override
    public void init() throws ServletException {
        userService = CDI.current().select(UserService.class).get();
        jsonMapper = new ObjectMapper();
        jsonMapper.registerModule(new JavaTimeModule());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            sendAsJson(resp, userService.fetchAll(), HttpServletResponse.SC_OK);
        } else {
            handleSingleUserRequest(resp, path);
        }
    }

    private void handleSingleUserRequest(HttpServletResponse resp, String path) throws IOException {
        try {
            UUID id = UUID.fromString(path.substring(1));
            Optional<User> found = userService.fetchById(id);
            if (found.isPresent()) {
                sendAsJson(resp, found.get(), HttpServletResponse.SC_OK);
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void sendAsJson(HttpServletResponse resp, Object data, int status) throws IOException {
        resp.setStatus(status);
        jsonMapper.writeValue(resp.getOutputStream(), data);
    }
}
