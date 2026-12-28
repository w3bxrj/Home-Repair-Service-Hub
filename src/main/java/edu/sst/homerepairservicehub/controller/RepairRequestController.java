package edu.sst.homerepairservicehub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.service.RepairRequestService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/listings")
@Validated
public class RepairRequestController {

    private final RepairRequestService service;

    public RepairRequestController(RepairRequestService service){
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairRequestResponse create(@Valid @RequestBody RepairRequestCreateRequest request){
        return service.create(request);
    }

    @GetMapping
    public RepairRequestPageResponse findAll(
        @RequestParam(defaultValue = "0")
        @Min(value = 0, message = "Page must be >= 0") 
        int page,

        @RequestParam(defaultValue = "10")
        @Min(value = 1, message = "Size must be >= 1")
        @Max(value = 100, message = "Size must be <=100")
        int size
    ){
        return service.findAll(page, size);
    }

    @GetMapping("/{id}")
    public RepairRequestResponse findById(@PathVariable 
    @Positive(message = "ID must be positive") Long id){
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public RepairRequestResponse replace(
        @PathVariable @Positive(message = "ID must be positive") Long id,
        @Valid @RequestBody RepairRequestReplaceRequest request
    ){
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public RepairRequestResponse patch(
        @PathVariable @Positive(message = "ID must be positive") Long id,
        @Valid @RequestBody RepairRequestPatchRequest request
    ){
        return service.patch(id, request);
    }

    @GetMapping("/search")
    public RepairRequestPageResponse searchByTag(@RequestParam 
        @NotBlank(message = "Tag cannot be empty")
        String tag,
    
        @RequestParam(defaultValue = "0")@Min(value = 0, message = "Page must be >= 0") int page,  

        @RequestParam(defaultValue = "10")@Min(value = 1, message = "Size must be >= 1")
        @Max(value = 100, message = "Size must be <=100") int size){
        return service.searchByTag(tag, page, size);
    }

    @GetMapping("/by-owner/{ownerId}")
    public RepairRequestPageResponse findByOwnerId(
        @PathVariable 
        @Positive(message = "ID must be positive")
        Long ownerId,

        @RequestParam(defaultValue = "0")
        @Min(value = 0, message = "Page must be >= 0")
        int page,

        @RequestParam(defaultValue = "10")
        @Min(value = 1, message = "Size must be >= 1")
        @Max(value = 100, message = "Size must be <=100") int size
    ){
        return  service.findByOwnerId(ownerId,page,size);
    }
    
}
