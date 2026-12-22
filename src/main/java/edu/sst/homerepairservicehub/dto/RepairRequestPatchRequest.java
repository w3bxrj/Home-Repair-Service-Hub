package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RepairRequestPatchRequest(
    @Size(max = 255, message = "Title must be at most 255 characters")
    String title,
    @Size(max = 500, message = "Description must be at most 500 characters")
    String description,
    Set<@NotBlank(message = "Tag cannot be blank") @Size(max = 255, message = "Tag must be at most 255 characters") String> tags,
    Long ownerId
) {

}
