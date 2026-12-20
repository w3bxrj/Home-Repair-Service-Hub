package edu.sst.homerepairservicehub.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.transaction.annotation.Transactional;
@Service
public class RepairRequestService {
    private final RepairRequestRepository repairRequestRepository;

    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        CustomerProfile owner = getOwnerOrThrow(request.ownerId());

        RepairRequest listing = new RepairRequest();

        listing.setTitle(request.title().trim());
        listing.setDescription(request.description().trim());
        listing.setTags(normalizeTags(request.tags()));
        listing.setOwner(owner);

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest listing = getOrThrow(id);

        CustomerProfile owner = getOwnerOrThrow(request.ownerId());

        listing.setTitle(request.title().trim());
        listing.setDescription(request.description().trim());
        listing.setTags(normalizeTags(request.tags()));
        listing.setOwner(owner);

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest listing = getOrThrow(id);

        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }

            listing.setTitle(request.title().trim());
        }

        if (request.description() != null) {
            if (request.description().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be blank");
            }

            listing.setDescription(request.description().trim());
        }

        if (request.tags() != null) {
            if (request.tags().isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tags cannot be empty");

            listing.setTags(normalizeTags(request.tags()));
        }

        if (request.ownerId() != null) {
            listing.setOwner(getOwnerOrThrow(request.ownerId()));
        }

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag query parameter is required");

        return repairRequestRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        getOwnerOrThrow(ownerId);

        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse).toList();
    }

    private RepairRequest getOrThrow(Long id) {
        return repairRequestRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repair request not found: " + id));
    }

    private CustomerProfile getOwnerOrThrow(Long ownerId) {
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found: " + ownerId));
    }

    private Set<String> normalizeTags(Set<String> tags) {
        Set<String> cleaned = new LinkedHashSet<>();

        for (String t : tags) {
            cleaned.add(t.trim());
        }

        return cleaned;
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                new LinkedHashSet<>(listing.getTags()),
                listing.getOwner().getId());
    }

}
