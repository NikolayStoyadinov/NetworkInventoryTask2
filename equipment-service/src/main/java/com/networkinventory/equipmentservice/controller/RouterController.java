package com.networkinventory.equipmentservice.controller;

import com.networkinventory.equipmentservice.dto.request.RouterRequest;
import com.networkinventory.equipmentservice.dto.response.RouterResponse;
import com.networkinventory.equipmentservice.dto.response.RouterTreeResponse;
import com.networkinventory.equipmentservice.service.RouterService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/routers")
public class RouterController {

    private final RouterService routerService;

    public RouterController(RouterService routerService) {
        this.routerService = routerService;
    }

    @GetMapping
    public List<RouterResponse> getAllRouters() {

        return routerService.getAllRouters();
    }

    @GetMapping("/{id}")
    public RouterResponse getRouterById(
            @PathVariable Long id
    ) {
        return routerService.getRouterById(id);
    }

    @GetMapping("/site/{siteId}")
    public List<RouterResponse> getRoutersBySiteId(
            @PathVariable Long siteId
    ) {
        return routerService.getRoutersBySiteId(siteId);
    }

    @GetMapping("/{id}/tree")
    public RouterTreeResponse getRouterTree(
            @PathVariable Long id
    ) {
        return routerService.getRouterTree(id);
    }

    @GetMapping("/site/{siteId}/tree")
    public List<RouterTreeResponse> getRouterTreesBySiteId(
            @PathVariable Long siteId
    ) {
        return routerService.getRouterTreesBySiteId(siteId);
    }

    @PostMapping
    public ResponseEntity<RouterResponse> createRouter(
            @Valid @RequestBody RouterRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(routerService.createRouter(request));
    }

    @PutMapping("/{id}")
    public RouterResponse updateRouter(
            @PathVariable Long id,
            @Valid @RequestBody RouterRequest request
    ) {
        return routerService.updateRouter(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRouter(
            @PathVariable Long id
    ) {
        routerService.deleteRouter(id);

        return ResponseEntity.noContent().build();
    }
}