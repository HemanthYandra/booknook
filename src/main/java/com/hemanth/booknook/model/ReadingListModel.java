package com.hemanth.booknook.model;

import jakarta.validation.constraints.NotBlank;

public class ReadingListModel {

    @NotBlank(message = "Status is required (READING or FINISHED)")
    private String status;

    public ReadingListModel() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}