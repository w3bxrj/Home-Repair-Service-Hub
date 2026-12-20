package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;

public record RepairRequestPatchRequest(
    String title,
    String description,
    Set<@NotBlank(message = "Tag cannot be blank") String> tags,
    Long ownerId
) {

}
