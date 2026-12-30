package com.hemanth.booknook.service.impl;

import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.exception.ConflictException;
import com.hemanth.booknook.model.GenreModel;
import com.hemanth.booknook.repository.GenreRepository;
import com.hemanth.booknook.service.GenreService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;

    public GenreServiceImpl(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Override
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    @Override
    public Genre addGenre(GenreModel model) {
        String normalized = model.getName().trim();
        genreRepository.findByNameIgnoreCase(normalized).ifPresent(g -> {
            throw new ConflictException("Genre already exists: " + normalized);
        });
        return genreRepository.save(new Genre(normalized));
    }
}