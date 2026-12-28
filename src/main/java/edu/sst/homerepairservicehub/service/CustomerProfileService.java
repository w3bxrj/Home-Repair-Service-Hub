package edu.sst.homerepairservicehub.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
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
            throw new DuplicateCustomerProfileEmailException("Email already exists" + email);
        }

        CustomerProfile profile = new CustomerProfile();

        profile.setName(request.name().trim());

        profile.setEmail(email);

        profile.setDescription(request.description().trim());

        profile.setTags(normalizeTags(request.tags()));

        return toResponse(saveWithEmailCheck(profile));
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findAll(int page, int size) {
        return toResponse(repository.findAll(buildPageable(page, size)));
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = getOrThrow(id);

        String email = request.email().trim();

        checkAvailableForUpdate(id, email);

        profile.setName(request.name().trim());

        profile.setEmail(email);

        profile.setDescription(request.description().trim());

        profile.setTags(request.tags());

        return toResponse(saveWithEmailCheck(profile));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = getOrThrow(id);

        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new InvalidRequestException("Name cannot be null or blank");
            }

            profile.setName(request.getName());
        }
        if (request.isEmailProvided()) {
            if (request.getEmail() == null || request.getEmail().isBlank())
                throw new InvalidRequestException("Email cannot be null or blank");

            checkEmailAvailableForUpdate(id, request.getEmail());

            profile.setEmail(request.getEmail());
        }

        if (request.isDescriptionProvided()) {
            if (request.getDescription() == null || request.getDescription().isBlank())
                throw new InvalidRequestException("Description cannot be null or blank");

            profile.setDescription(request.getDescription());
        }

        if (request.isTagsProvided()) {
            if (request.getTags() == null || request.getTags().isEmpty())
                throw new InvalidRequestException("Tags cannot be null or empty");

            profile.setTags((request.getTags()));

        }
        return toResponse(saveWithEmailCheck(profile));

    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        String cleanedTag = tag == null ? "" : tag.trim();

        if (cleanedTag.isEmpty() || cleanedTag.length() > 40)
            throw new InvalidRequestException("Tag query parameter must be between 1 and 40 characters");

        return toPageResponse(repository.findDistinctByTag(cleanedTag, buildPageable(page, size)));
    }

    private void checkEmailAvailableForUpdate(Long id, String email) {
        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateCustomerProfileEmailException("Email already exists" + email);
                });
    }

    private CustomerProfile saveWithEmailCheck(CustomerProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
           String detail = ex.getMostSpecificCause().getMessage();

           if(detail != null && (detail.toLowerCase().contains("email") || detail.toLowerCase().contains("unique") || detail.toLowerCase().contains("duplicate"))){
            throw new DuplicateCustomerProfileEmailException("Email already exists: " + profile.getEmail());
           }else{
            throw ex;
           }
        }
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Invalid pagination parameters: page must be >= 0 and size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private CustomerProfile getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new CustomerProfileNotFoundException("Customer profile not found: " + id));
    }

    private CustomerProfilePageResponse toPageResponse(Page<CustomerProfile> pageResult) {
        boolean noMatches = pageResult.getTotalElements() == 0;
        
        return new CustomerProfilePageResponse(
            pageResult.getContent().stream().map(this::toResponse).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements(),
            pageResult.getTotalPages(),
            noMatches || pageResult.isFirst(),
            noMatches || pageResult.isLast()
        );
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile){
        return new CustomerProfileResponse(
            profile.getId(),
            profile.getName(),
            profile.getEmail(),
            profile.getDescription(),
            new LinkedHashSet<>(profile.getTags())
        );
    }
}
