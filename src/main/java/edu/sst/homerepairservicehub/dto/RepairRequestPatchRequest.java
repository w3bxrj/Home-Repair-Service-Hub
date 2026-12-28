package edu.sst.homerepairservicehub.dto;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class RepairRequestPatchRequest {
    @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
    private String title;
    private boolean isTitleProvided;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;
    private boolean descriptionProvided;
    
    @Size(max = 10, message = "At most 10 tags are allowed")
    private Set<@NotBlank(message = "Tag cannot be blank") @Size(min = 1, max = 40, message = "Tag must be at least 1 and at most 40 characters") String> tags;
    private boolean tagsProvided;

    @Positive(message = "Owner ID must be a positive number")
    private Long ownerId;
    private boolean ownerIdProvided;

    public String getTitle(){
        return title;
    }
    public void setTitle(String title){
        this.isTitleProvided = true;
        this.title = title != null ? title.trim() : null;
    }
    @JsonIgnore public boolean isTitleProvided(){
        return isTitleProvided;
    }

    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.descriptionProvided = true;
        this.description = description != null ? description.trim() : null;
    }
    @JsonIgnore public boolean isDescriptionProvided(){
        return descriptionProvided;
    }

    public Set<String> getTags(){
        return tags;
    }
    public void setTags(Set<String> tags){
        this.tagsProvided = true;

        if(tags == null)
            this.tags = null;
        else
        {
            Set<String> cleaned = new LinkedHashSet<>();
            for(String tag : tags)
            {
                cleaned.add(tag != null ? tag.trim() : null);
            }

            this.tags = cleaned;
        }
    }
    @JsonIgnore public boolean isTagsProvided(){
        return tagsProvided;
    }

    public Long getOwnerId(){
        return ownerId;
    }
    public void setOwnerId(Long ownerId){
        this.ownerIdProvided = true;
        this.ownerId = ownerId;
    }
    @JsonIgnore public boolean isOwnerIdProvided(){
        return ownerIdProvided;
    }
}
