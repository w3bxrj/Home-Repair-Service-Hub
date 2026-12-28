package edu.sst.homerepairservicehub.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.service.CustomerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/profiles")
@Validated
public class CustomerProfileController {
    private final CustomerProfileService service;

    public CustomerProfileController(CustomerProfileService service) {
        this.service = service;
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerProfileResponse create(@Valid @RequestBody CustomerProfileCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public CustomerProfilePageResponse findAll(
        @RequestParam(defaultValue = "0") 
        @Min(value = 0, message = "Page must be >= 0") 
        int page,
        @RequestParam(defaultValue = "10") 
        @Min(value = 1, message = "Size must be >= 1")
        @Max(value = 100, message = "Size must be <= 100")
        int size
    ){
        return service.findAll(page,size);
    }

    @GetMapping("/{id}")
    public CustomerProfileResponse findById(@PathVariable @Positive(message = "Id must be positive") Long id){
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerProfileResponse replace(
        @PathVariable @Positive(message = "Id must be positive") Long id,
        @Valid @RequestBody CustomerProfileReplaceRequest request
    ){
        return service.replace(id, request);
    }
    
    @PatchMapping("/{id}")
    public CustomerProfileResponse patch(
        @PathVariable @Positive(message = "Id must be positive") Long id,
        @Valid @RequestBody CustomerProfilePatchRequest request
    ){
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public CustomerProfilePageResponse searchByTag(@RequestParam 
        @NotBlank(message = "Tag cannot be empty") String tag,

        @RequestParam(defaultValue = "0")
        @Min(value = 0, message = "Page must be >= 0") 
        int page,
        
        @RequestParam(defaultValue = "10")
        @Min(value = 1, message = "Size must be >= 1")
        @Max(value = 100, message = "Size must be <=100")
        int size
        ){
        return service.searchByTag(tag, page, size);
    }
}
