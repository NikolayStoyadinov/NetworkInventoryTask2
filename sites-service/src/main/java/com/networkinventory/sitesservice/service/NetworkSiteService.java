
package com.networkinventory.sitesservice.service;


import com.networkinventory.sitesservice.dto.request.SiteRequest;
import com.networkinventory.sitesservice.dto.response.SiteResponse;
import com.networkinventory.sitesservice.entity.NetworkSite;
import com.networkinventory.sitesservice.repository.NetworkSiteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NetworkSiteService {

    private final NetworkSiteRepository repository;

    public NetworkSiteService(NetworkSiteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SiteResponse> getAllSites() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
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
        repository.delete(site);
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
