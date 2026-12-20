package edu.sst.homerepairservicehub.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerProfileService {

    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        String email = request.email().trim();

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        CustomerProfile profile = new CustomerProfile();

        profile.setName(request.name().trim());

        profile.setEmail(email);

        profile.setDescription(request.description().trim());

        profile.setTags(normalizeTags(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = getOrThrow(id);

        String email = request.email().trim();

        repository.findByEmailIgnoreCase(email).filter(
                existing -> !existing.getId().equals(id)).ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                });

        profile.setName(request.name().trim());

        profile.setEmail(email);

        profile.setDescription(request.description().trim());

        profile.setTags(normalizeTags(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = getOrThrow(id);

        if (request.name() != null) {
            if (request.name().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be empty");
            }

            profile.setName(request.name().trim());
        }
        if (request.email() != null) {
            if (request.email().isBlank())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");

            String email = request.email().trim();

            repository.findByEmailIgnoreCase(email)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
                    });

            profile.setEmail(email);
        }

        if (request.description() != null) {
            if (request.description().isBlank())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be empty");

            profile.setDescription(request.description().trim());
        }

        if (request.tags() != null) {
            if (request.tags().isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags cannot be empty");

            profile.setTags(normalizeTags(request.tags()));

        }
        return toResponse(repository.save(profile));

    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag)
    {
        if(tag==null || tag.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag query parameter is required");
        
        return repository.findDistinctByTag(tag.trim()).stream()
            .map(this::toResponse).toList();
    }

    private CustomerProfile getOrThrow(Long id){
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer profile not found: " + id));
    }

    private Set<String> normalizeTags(Set<String> tags){
        Set<String> cleaned = new LinkedHashSet<>();

        for(String t : tags)
        {
            cleaned.add(t.trim());
        }

        return cleaned;
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
            profile.getId(),
            profile.getName(),
            profile.getEmail(),
            profile.getDescription(),
            new LinkedHashSet<>(profile.getTags())
        );
    }
}
