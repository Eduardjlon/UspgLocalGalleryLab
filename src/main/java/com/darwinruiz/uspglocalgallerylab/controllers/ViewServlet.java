package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.LocalFileRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;

@WebServlet("/view")
public class ViewServlet extends HttpServlet {
    private LocalFileRepository repo;

    @Override
    public void init() {
        repo = LocalFileRepository.createDefault();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rel = req.getParameter("path");
        if (rel == null || rel.isBlank() || rel.contains("..") || !rel.startsWith("imagenes/")) {
            System.err.println("Invalid path attempt: " + rel);
            resp.sendError(400, "path inválido");
            return;
        }

        // Determinar el Content-Type según la extensión
        String contentType;
        String ext = rel.substring(rel.lastIndexOf('.')).toLowerCase();
        switch (ext) {
            case ".png":
                contentType = "image/png";
                break;
            case ".jpg":
            case ".jpeg":
                contentType = "image/jpeg";
                break;
            case ".gif":
                contentType = "image/gif";
                break;
            case ".webp":
                contentType = "image/webp";
                break;
            default:
                System.err.println("Unsupported extension for path: " + rel);
                resp.sendError(400, "Extensión no soportada");
                return;
        }

        // Servir la imagen
        try (InputStream in = repo.read(rel)) {
            if (in == null) {
                System.err.println("Image not found: " + rel);
                resp.sendError(404, "Imagen no encontrada");
                return;
            }
            resp.setContentType(contentType);
            in.transferTo(resp.getOutputStream());
        } catch (IOException e) {
            System.err.println("Error serving image: " + rel + ", " + e.getMessage());
            resp.sendError(500, "Error al servir la imagen");
        }
    }
}