package com.darwinruiz.uspglocalgallerylab.controllers;

import com.darwinruiz.uspglocalgallerylab.repositories.LocalFileRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@WebServlet("/list")
public class ListServlet extends HttpServlet {
    private LocalFileRepository repo;

    @Override
    public void init() {
        repo = LocalFileRepository.createDefault();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        // Leer page y size
        int page = 1;
        try {
            page = Integer.parseInt(req.getParameter("page"));
            if (page < 1) page = 1;
        } catch (NumberFormatException e) {
            System.err.println("Invalid page parameter: " + req.getParameter("page"));
        }

        int size = 12;
        try {
            size = Integer.parseInt(req.getParameter("size"));
            if (size < 1 || size > 100) size = 12; // Límite razonable para evitar abusos
        } catch (NumberFormatException e) {
            System.err.println("Invalid size parameter: " + req.getParameter("size"));
        }

        // Obtener lista completa
        List<String> all = repo.listByExtensionsRecursive("imagenes", ".png", ".jpg", ".jpeg", ".gif", ".webp");

        // Calcular índices para sublista
        int total = all.size();
        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, total);
        List<String> pageItems = (fromIndex < total) ? all.subList(fromIndex, toIndex) : Collections.emptyList();

        // Setear atributos
        req.setAttribute("localImages", pageItems);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);
        req.setAttribute("isEmpty", pageItems.isEmpty()); // Opcional para manejar vistas vacías

        req.getRequestDispatcher("/gallery.jsp").forward(req, resp);
    }
}