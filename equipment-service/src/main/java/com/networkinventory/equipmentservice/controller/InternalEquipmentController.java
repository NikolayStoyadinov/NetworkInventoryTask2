package com.networkinventory.equipmentservice.controller;

import com.networkinventory.equipmentservice.service.RouterService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
public class InternalEquipmentController {

    private final RouterService routerService;

    public InternalEquipmentController(
            RouterService routerService
    ) {
        this.routerService = routerService;
    }

    // CHECK WHETHER A SITE CONTAINS ROUTERS

    @GetMapping("/sites/{siteId}/routers/exists")
    public boolean siteHasRouters(
            @PathVariable Long siteId
    ) {
        return routerService.existsBySiteId(siteId);
    }
}