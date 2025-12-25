package org.example.systemhotel.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.*;

@WebServlet("/api/avatars/*")
@MultipartConfig
public class AvatarServlet extends HttpServlet {

    private Path avatarsPath;

    @Override
    public void init() throws ServletException {
        String folderName = getServletContext().getInitParameter("avatarDir");
        if (folderName == null || folderName.isEmpty()) {
            throw new ServletException("Missing 'avatarDir' parameter in web.xml");
        }

        avatarsPath = Paths.get(getServletContext().getRealPath("/"),
                getServletContext().getInitParameter("avatarDir"));
        try {
            Files.createDirectories(avatarsPath);
        } catch (IOException e) {
            throw new ServletException("Cannot initialize avatar directory", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Path avatar = getAvatarFile(req);
        if (Files.exists(avatar)) {
            serveImage(resp, avatar);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        Path avatar = getAvatarFile(req);
        Part filePart = req.getPart("file");

        if (filePart == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try (InputStream input = filePart.getInputStream()) {
            Files.copy(input, avatar, StandardCopyOption.REPLACE_EXISTING);
            resp.setStatus(HttpServletResponse.SC_CREATED);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Path avatar = getAvatarFile(req);
        if (Files.deleteIfExists(avatar)) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private Path getAvatarFile(HttpServletRequest req) {
        String userId = req.getPathInfo().substring(1);
        return avatarsPath.resolve(userId + ".png");
    }

    private void serveImage(HttpServletResponse resp, Path file) throws IOException {
        resp.setContentType("image/png");
        Files.copy(file, resp.getOutputStream());
    }
}
