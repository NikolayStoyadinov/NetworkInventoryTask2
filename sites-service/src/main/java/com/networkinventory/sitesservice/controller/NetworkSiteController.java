
package com.networkinventory.sitesservice.controller;

import com.networkinventory.sitesservice.dto.request.SiteRequest;
import com.networkinventory.sitesservice.dto.response.SiteResponse;
import com.networkinventory.sitesservice.service.NetworkSiteService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/v1/sites")
public class NetworkSiteController {

    private final NetworkSiteService siteService;

    public NetworkSiteController(NetworkSiteService siteService) {
        this.siteService = siteService;
    }

    // PARTIALLY UPDATE A SITE

    @PatchMapping("/{id}")
    public SiteResponse patchSite(
            @PathVariable Long id,
            @RequestBody Map<String, Object> patch
    ) {

        return siteService.patchSite(id, patch);
    }

// GET ALL SITES WITH PAGINATION AND FILTERING

    @GetMapping
    public PagedModel<SiteResponse> getAllSites(

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String city,

            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC
            )
            Pageable pageable
    ) {

        return new PagedModel<>(
                siteService.getAllSites(
                        status,
                        city,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SiteResponse> getSiteById(
            @PathVariable Long id) {
        return ResponseEntity.ok(siteService.getSiteById(id));
    }

    @PostMapping
    public ResponseEntity<SiteResponse> createSite(
            @Valid @RequestBody SiteRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(siteService.createSite(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SiteResponse> updateSite(
            @PathVariable Long id,
            @Valid @RequestBody SiteRequest request) {

        return ResponseEntity.ok(
                siteService.updateSite(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSite(
            @PathVariable Long id) {

        siteService.deleteSite(id);

        return ResponseEntity.noContent().build();
    }
}
