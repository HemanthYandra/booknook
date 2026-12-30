package com.hemanth.booknook.controller;

import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.model.GenreModel;
import com.hemanth.booknook.service.GenreService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/genres")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public List<Genre> getAllGenres() {
        return genreService.getAllGenres();
    }

    @PostMapping
    public Genre addGenre(@Valid @RequestBody GenreModel model) {
        return genreService.addGenre(model);
    }
}