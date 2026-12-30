package com.hemanth.booknook.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GenreModel {

    @NotBlank(message = "Genre name is required")
    @Size(max = 100, message = "Genre name must not exceed 100 characters")
    private String name;

    public GenreModel() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}