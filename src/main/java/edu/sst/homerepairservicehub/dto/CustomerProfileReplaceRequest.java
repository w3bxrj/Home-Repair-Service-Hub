package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record CustomerProfileReplaceRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required") String email,
        @NotBlank(message = "Description is required") String description,
        @NotEmpty(message = "At least one tag is required") Set<@NotBlank(message = "Tag cannot be blank") String> tags) {

}
