package com.networkinventory.equipmentservice.service;

import com.networkinventory.equipmentservice.client.SitesClient;
import com.networkinventory.equipmentservice.dto.request.RouterRequest;
import com.networkinventory.equipmentservice.dto.response.RouterResponse;
import com.networkinventory.equipmentservice.dto.response.RouterTreeResponse;
import com.networkinventory.equipmentservice.entity.Router;
import com.networkinventory.equipmentservice.exception.ConflictException;
import com.networkinventory.equipmentservice.exception.ResourceNotFoundException;
import com.networkinventory.equipmentservice.mapper.EquipmentMapper;
import com.networkinventory.equipmentservice.repository.RouterRepository;
import com.networkinventory.equipmentservice.repository.ShelfRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RouterService {

    private final RouterRepository routerRepository;
    private final ShelfRepository shelfRepository;
    private final SitesClient sitesClient;
    private final EquipmentMapper mapper;

    public RouterService(
            RouterRepository routerRepository,
            ShelfRepository shelfRepository,
            SitesClient sitesClient,
            EquipmentMapper mapper
    ) {
        this.routerRepository = routerRepository;
        this.shelfRepository = shelfRepository;
        this.sitesClient = sitesClient;
        this.mapper = mapper;
    }

    // GET ALL ROUTERS

    public List<RouterResponse> getAllRouters() {

        return routerRepository.findAll()
                .stream()
                .map(mapper::toRouterResponse)
                .toList();
    }

    // GET ROUTER BY ID

    public RouterResponse getRouterById(Long id) {

        Router router = findRouter(id);

        return mapper.toRouterResponse(router);
    }

    // GET ROUTERS BY SITE ID

    public List<RouterResponse> getRoutersBySiteId(Long siteId) {

        sitesClient.validateSite(siteId);

        return routerRepository.findBySiteId(siteId)
                .stream()
                .map(mapper::toRouterResponse)
                .toList();
    }

    // GET ROUTER TREE

    public RouterTreeResponse getRouterTree(Long id) {

        Router router = findRouter(id);

        return mapper.toRouterTreeResponse(router);
    }

    // GET ALL ROUTER TREES AT A SITE

    public List<RouterTreeResponse> getRouterTreesBySiteId(
            Long siteId
    ) {
        sitesClient.validateSite(siteId);

        return routerRepository.findBySiteId(siteId)
                .stream()
                .map(mapper::toRouterTreeResponse)
                .toList();
    }

    // CREATE ROUTER

    @Transactional
    public RouterResponse createRouter(RouterRequest request) {

        sitesClient.validateSite(request.getSiteId());

        if (routerRepository.existsByHostname(
                request.getHostname()
        )) {
            throw new ConflictException(
                    "Router hostname already exists"
            );
        }

        if (routerRepository.existsBySerialNumber(
                request.getSerialNumber()
        )) {
            throw new ConflictException(
                    "Router serial number already exists"
            );
        }

        Router router = new Router();

        applyRequest(router, request);

        Router savedRouter = routerRepository.saveAndFlush(router);

        return mapper.toRouterResponse(savedRouter);
    }

    // UPDATE ROUTER

    @Transactional
    public RouterResponse updateRouter(
            Long id,
            RouterRequest request
    ) {
        Router router = findRouter(id);

        sitesClient.validateSite(request.getSiteId());

        if (routerRepository.existsByHostnameAndIdNot(
                request.getHostname(), id
        )) {
            throw new ConflictException(
                    "Router hostname already exists"
            );
        }

        if (routerRepository.existsBySerialNumberAndIdNot(
                request.getSerialNumber(), id
        )) {
            throw new ConflictException(
                    "Router serial number already exists"
            );
        }

        applyRequest(router, request);

        Router updatedRouter = routerRepository.saveAndFlush(router);

        return mapper.toRouterResponse(updatedRouter);
    }

    // DELETE ROUTER

    @Transactional
    public void deleteRouter(Long id) {

        Router router = findRouter(id);

        if (shelfRepository.existsByRouterId(id)) {

            throw new ConflictException(
                    "Cannot delete router because it contains shelves"
            );
        }

        routerRepository.delete(router);
    }

    // HELPER: FIND ROUTER

    private Router findRouter(Long id) {

        return routerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Router not found: " + id
                        )
                );
    }

    // HELPER: MAP REQUEST TO ENTITY

    private void applyRequest(
            Router router,
            RouterRequest request
    ) {
        router.setSiteId(request.getSiteId());
        router.setHostname(request.getHostname());
        router.setVendor(request.getVendor());
        router.setModel(request.getModel());
        router.setSerialNumber(request.getSerialNumber());
        router.setManagementIp(request.getManagementIp());
        router.setSoftwareVersion(request.getSoftwareVersion());
        router.setStatus(request.getStatus());
    }
}