package edu.sst.homerepairservicehub.dto;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerProfilePatchRequest {
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    private boolean nameProvided;

    @Email(message = "Email must be valid")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;
    private boolean emailProvided;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionProvided;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<@NotBlank(message = "Tag cannot be blank") @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters") String> tags;
    private boolean tagsProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.nameProvided = true;
        this.name = name != null ? name.trim() : null;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.emailProvided = true;
        this.email = email != null ? email.trim() : null;
    }

    @JsonIgnore
    public boolean isEmailProvided() {
        return emailProvided;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.descriptionProvided = true;
        this.description = description != null ? description.trim() : null;
    }

    @JsonIgnore
    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tagsProvided = true;

        if (tags == null) {
            this.tags = null;
        } else {
            Set<String> cleaned = new LinkedHashSet<>();
            for (String tag : tags) {
                cleaned.add(tag != null ? tag.trim() : null);
            }
            this.tags = cleaned;
        }
    }
    @JsonIgnore public boolean isTagsProvided() {
        return tagsProvided;
    }
}
