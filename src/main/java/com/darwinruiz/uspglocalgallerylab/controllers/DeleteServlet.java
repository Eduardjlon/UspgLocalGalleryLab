package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.LocalFileRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/delete")
public class DeleteServlet extends HttpServlet {
    private LocalFileRepository repo;

    @Override
    public void init() {
        repo = LocalFileRepository.createDefault();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rel = req.getParameter("path");
        if (rel == null || rel.isBlank() || rel.contains("..") || !rel.startsWith("imagenes/")) {
            System.err.println("Invalid path attempt: " + rel);
            resp.sendError(400, "path inválido");
            return;
        }

        try {
            // Borrar archivo
            repo.delete(rel);
        } catch (IOException e) {
            System.err.println("Error deleting file: " + rel + ", " + e.getMessage());
            resp.sendError(500, "Error al borrar el archivo");
            return;
        }

        // Redirigir preservando page/size
        String page = req.getParameter("page");
        String size = req.getParameter("size");
        String redirectUrl = req.getContextPath() + "/list";
        if (page != null || size != null) {
            redirectUrl += "?";
            if (page != null) redirectUrl += "page=" + page + "&";
            if (size != null) redirectUrl += "size=" + size;
            redirectUrl = redirectUrl.replace("?&", "?").replace("&&", "&");
        }
        resp.sendRedirect(redirectUrl);
    }
}