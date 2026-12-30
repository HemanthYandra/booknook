package com.hemanth.booknook.model;

import jakarta.validation.constraints.NotBlank;

public class GenreModel {

    @NotBlank(message = "Genre name is required")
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