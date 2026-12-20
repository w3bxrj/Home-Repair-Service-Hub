package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record RepairRequestReplaceRequest(
    @NotBlank(message = "Title is required")
    String title,
    @NotBlank(message = "Description is required")
    String description,
    @NotEmpty(message = "At least one tag is required")
    Set<@NotBlank(message = "Tag cannot be blank") String> tags,
    @NotNull(message = "Owner ID is required")
    Long ownerId
) {

}
