package com.hemanth.booknook.service;

import com.hemanth.booknook.entity.Genre;
import com.hemanth.booknook.model.GenreModel;
import java.util.List;

public interface GenreService {
    List<Genre> getAllGenres();

    Genre addGenre(GenreModel model);
}