package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerProfilePatchRequest(
    String name,
    @Email(message = "Email must be valid")
    String email,
    String description,
    Set<@NotBlank(message = "Tag cannot be blank") String> tags
) {

}
