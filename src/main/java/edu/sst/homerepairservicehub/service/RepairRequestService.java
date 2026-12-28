package edu.sst.homerepairservicehub.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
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

        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setTags(request.tags());
        listing.setOwner(owner);

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findAll(int page, int size) {
        return toPageResponse(repairRequestRepository.findAll(buildPageable(page, size)));
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest listing = getOrThrow(id);

        CustomerProfile owner = getOwnerOrThrow(request.ownerId());

        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setTags(request.tags());
        listing.setOwner(owner);

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest listing = getOrThrow(id);

        if (request.isTitleProvided()) {
            if (request.getTitle() == null || request.getTitle().isBlank()) {
                throw new InvalidRequestException("Title cannot be null or blank");
            }

            listing.setTitle(request.getTitle());
        }

        if (request.isDescriptionProvided()) {
            if (request.getDescription() == null || request.getDescription().isBlank()) {
                throw new InvalidRequestException("Description cannot be null or blank");
            }

            listing.setDescription(request.getDescription());
        }

        if (request.isTagsProvided()) {
            if (request.getTags() == null)
                throw new InvalidRequestException("Tags cannot be empty");

            listing.setTags(request.getTags());
        }

        if (request.isOwnerIdProvided()) {

            if(request.getOwnerId() == null)
                throw new InvalidRequestException("Owner Id cannot be null");

            listing.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        return toResponse(repairRequestRepository.save(listing));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {

        String cleanedTag = tag != null ? "" : tag.trim();

        if (cleanedTag.isEmpty() || cleanedTag.length() > 40)
            throw new InvalidRequestException("Tag must be between 1 and 40 characters.");

        return toPageResponse(repairRequestRepository.findDistinctByTag(cleanedTag, buildPageable(page, size)));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwnerOrThrow(ownerId);

        return toPageResponse(repairRequestRepository.findByOwner_Id(ownerId, buildPageable(page, size)));
    }

    private Pageable buildPageable(int page, int size) {
       if(page < 0 || size < 1 || size > 100)
        throw new InvalidRequestException("Page and size parameters are invalid");
    
        return PageRequest.of(page,size, Sort.Direction.ASC, "id");
    }

    private RepairRequest getOrThrow(Long id) {
        return repairRequestRepository.findById(id).orElseThrow(
                () -> new RepairRequestNotFoundException("Repair request not found: " + id));
    }

    private CustomerProfile getOwnerOrThrow(Long ownerId) {
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new CustomerProfileNotFoundException("Owner not found: " + ownerId));
    }

    private RepairRequestPageResponse toPageResponse(Page<RepairRequest> pageResult) {
        boolean noMatches = pageResult.getTotalElements() == 0;

        return new RepairRequestPageResponse(
            pageResult.getContent().stream().map(this::toResponse).toList(),
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements(),
            pageResult.getTotalPages(),
            noMatches || pageResult.isFirst(),
            noMatches || pageResult.isLast()
        );
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(
            listing.getId(),
            listing.getTitle(),
            listing.getDescription(),
            new LinkedHashSet<>(listing.getTags()),
            listing.getOwner().getId()
        );
    }

}
