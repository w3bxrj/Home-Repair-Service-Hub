package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RepairRequestReplaceRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be at most 255 characters")
    String title,
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must be at most 500 characters")
    String description,
    @NotEmpty(message = "At least one tag is required")
    Set<@NotBlank(message = "Tag cannot be blank") @Size(max = 255, message = "Tag must be at most 255 characters") String> tags,
    @NotNull(message = "Owner ID is required")
    Long ownerId
) {

}
