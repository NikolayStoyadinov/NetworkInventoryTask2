
package com.networkinventory.sitesservice.service;


import com.networkinventory.sitesservice.dto.request.SiteRequest;
import com.networkinventory.sitesservice.dto.response.SiteResponse;
import com.networkinventory.sitesservice.entity.NetworkSite;
import com.networkinventory.sitesservice.repository.NetworkSiteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.networkinventory.sitesservice.client.EquipmentClient;
import com.networkinventory.sitesservice.exception.ConflictException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.networkinventory.sitesservice.util.PatchUtils;

import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NetworkSiteService {

    private final NetworkSiteRepository repository;

    private final EquipmentClient equipmentClient;

    private final Validator validator;

    public NetworkSiteService(NetworkSiteRepository repository, EquipmentClient equipmentClient, Validator validator) {
        this.repository = repository;
        this.equipmentClient = equipmentClient;
        this.validator = validator;
    }

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "siteCode",
            "name",
            "address",
            "city",
            "countryCode",
            "latitude",
            "longitude",
            "status"
    );

    // PARTIALLY UPDATE A SITE

    @Transactional
    public SiteResponse patchSite(
            Long id,
            Map<String, Object> patch
    ) {

        NetworkSite site = findSite(id);

        PatchUtils.validateFields(
                patch,
                PATCHABLE_FIELDS
        );

        SiteRequest request = new SiteRequest();

        request.setSiteCode(
                PatchUtils.getString(
                        patch, "siteCode", site.getSiteCode()
                )
        );

        request.setName(
                PatchUtils.getString(
                        patch, "name", site.getName()
                )
        );

        request.setAddress(
                PatchUtils.getString(
                        patch, "address", site.getAddress()
                )
        );

        request.setCity(
                PatchUtils.getString(
                        patch, "city", site.getCity()
                )
        );

        request.setCountryCode(
                PatchUtils.getString(
                        patch, "countryCode", site.getCountryCode()
                )
        );

        request.setLatitude(
                PatchUtils.getBigDecimal(
                        patch, "latitude", site.getLatitude()
                )
        );

        request.setLongitude(
                PatchUtils.getBigDecimal(
                        patch, "longitude", site.getLongitude()
                )
        );

        request.setStatus(
                PatchUtils.getString(
                        patch, "status", site.getStatus()
                )
        );

        Set<ConstraintViolation<SiteRequest>> violations =
                validator.validate(request);

        if (!violations.isEmpty()) {

            String message = violations.stream()
                    .map(violation ->
                            violation.getPropertyPath()
                                    + ": "
                                    + violation.getMessage()
                    )
                    .collect(Collectors.joining(", "));

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    message
            );
        }

        return updateSite(id, request);
    }

// GET ALL SITES WITH PAGINATION AND FILTERING

    @Transactional(readOnly = true)
    public Page<SiteResponse> getAllSites(
            String status,
            String city,
            Pageable pageable
    ) {

        boolean hasStatus =
                status != null && !status.isBlank();

        boolean hasCity =
                city != null && !city.isBlank();

        Page<NetworkSite> sites;

        if (hasStatus && hasCity) {

            sites = repository
                    .findByStatusIgnoreCaseAndCityIgnoreCase(
                            status.trim(),
                            city.trim(),
                            pageable
                    );

        } else if (hasStatus) {

            sites = repository.findByStatusIgnoreCase(
                    status.trim(),
                    pageable
            );

        } else if (hasCity) {

            sites = repository.findByCityIgnoreCase(
                    city.trim(),
                    pageable
            );

        } else {

            sites = repository.findAll(pageable);
        }

        return sites.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public SiteResponse getSiteById(Long id) {
        NetworkSite site = findSite(id);
        return mapToResponse(site);
    }

    @Transactional
    public SiteResponse createSite(SiteRequest request) {

        if (repository.existsBySiteCode(request.getSiteCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A site with this site code already exists."
            );
        }

        NetworkSite site = new NetworkSite();
        updateSiteFields(site, request);

        NetworkSite savedSite = repository.save(site);

        return mapToResponse(savedSite);
    }

    @Transactional
    public SiteResponse updateSite(Long id, SiteRequest request) {

        NetworkSite site = findSite(id);

        if (repository.existsBySiteCodeAndIdNot(
                request.getSiteCode(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another site already uses this site code."
            );
        }

        updateSiteFields(site, request);

        NetworkSite updatedSite = repository.save(site);

        return mapToResponse(updatedSite);
    }

    @Transactional
    public void deleteSite(Long id) {

        NetworkSite site = findSite(id);

        if (equipmentClient.siteHasRouters(id)) {
            throw new ConflictException(
                    "Cannot delete site because it contains routers"
            );
        }

        try {
            repository.delete(site);
            repository.flush();

        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                    "Cannot delete site because it has dependent records"
            );
        }
    }
    private NetworkSite findSite(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Site not found with ID: " + id
                ));
    }

    private void updateSiteFields(
            NetworkSite site, SiteRequest request) {

        site.setSiteCode(request.getSiteCode());
        site.setName(request.getName());
        site.setAddress(request.getAddress());
        site.setCity(request.getCity());
        site.setCountryCode(request.getCountryCode());
        site.setLatitude(request.getLatitude());
        site.setLongitude(request.getLongitude());
        site.setStatus(request.getStatus());
    }

    private SiteResponse mapToResponse(NetworkSite site) {
        return new SiteResponse(
                site.getId(),
                site.getSiteCode(),
                site.getName(),
                site.getAddress(),
                site.getCity(),
                site.getCountryCode(),
                site.getLatitude(),
                site.getLongitude(),
                site.getStatus(),
                site.getCreatedAt(),
                site.getUpdatedAt()
        );
    }
}
