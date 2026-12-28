package edu.sst.homerepairservicehub.dto;

import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RepairRequestReplaceRequest(
    @NotBlank(message = "Title is required")
    @Size(min = 2,max = 100, message = "Title must be between 2 and 100 characters")
    String title,
    @NotBlank(message = "Description is required")
    @Size(min = 5,max = 1000, message = "Description must be between 5 and 1000 characters")
    String description,
    @NotNull(message = "Tags cannot be null")
    @Size(max = 10,message = "At most 10 tags are allowed")
    Set<@NotBlank(message = "Tag cannot be blank") @Size(min = 1,max = 40, message = "Tag must be between 1 and 40 characters") String> tags,
    @NotNull(message = "Owner ID is required")
    @Positive(message = "Owner ID must be a positive number")
    Long ownerId
) {
    public RepairRequestReplaceRequest {
        title = title != null ? title.trim() : null;
        description = description != null ? description.trim() : null;

        if(tags != null)
        {
            Set<String> cleaned = new LinkedHashSet<>();
            for(String tag : tags)
            {
                cleaned.add(tag != null ? tag.trim() : null);
            }
            tags = cleaned;
        }
    }
}
