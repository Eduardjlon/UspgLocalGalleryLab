package com.darwinruiz.uspglocalgallerylab.services;

import com.darwinruiz.uspglocalgallerylab.dto.UploadResult;
import com.darwinruiz.uspglocalgallerylab.repositories.IFileRepository;
import com.darwinruiz.uspglocalgallerylab.util.ImageValidator;
import com.darwinruiz.uspglocalgallerylab.util.NamePolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ImageService {
    private final IFileRepository repo;

    public ImageService(IFileRepository repo) {
        this.repo = repo;
    }

    public UploadResult uploadLocalImages(Collection<Part> parts) throws IOException, ServletException {
        int ok = 0, bad = 0;
        List<String> saved = new ArrayList<>();
        String subdir = NamePolicy.datedSubdir(LocalDate.now());

        for (Part p : parts) {
            if (!"file".equals(p.getName()) || p.getSize() == 0) continue;
            String submitted = p.getSubmittedFileName();
            if (submitted == null || submitted.isEmpty()) {
                bad++;
                continue;
            }
            String fileName = NamePolicy.normalize(submitted);

            if (ImageValidator.isValid(p, fileName)) {
                try (InputStream in = p.getInputStream()) {
                    String savedPath = repo.save(subdir, fileName, in);
                    saved.add(savedPath);
                    ok++;
                } catch (IOException e) {
                    System.err.println("Error saving file: " + fileName + ", " + e.getMessage());
                    bad++;
                }
            } else {
                bad++;
            }
        }

        return new UploadResult(ok, bad, saved);
    }
}