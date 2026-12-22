package edu.sst.homerepairservicehub.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerProfilePatchRequest(
    @Size(max = 255, message = "Name must be at most 255 characters")
    String name,
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must be at most 255 characters")
    String email,
    @Size(max = 255, message = "Description must be at most 255 characters")
    String description,
    Set<@NotBlank(message = "Tag cannot be blank") @Size(max = 255, message = "Tag must be at most 255 characters") String> tags
) {

}
