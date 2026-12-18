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
import com.networkinventory.equipmentservice.util.PatchUtils;
import com.networkinventory.equipmentservice.util.RequestValidator;

import java.util.Map;
import java.util.Set;
import com.networkinventory.equipmentservice.specification.EquipmentSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RouterService {

    private final RouterRepository routerRepository;
    private final ShelfRepository shelfRepository;
    private final SitesClient sitesClient;
    private final EquipmentMapper mapper;
    private final RequestValidator requestValidator;

    public RouterService(
            RouterRepository routerRepository,
            ShelfRepository shelfRepository,
            SitesClient sitesClient,
            EquipmentMapper mapper,
            RequestValidator requestValidator
    ) {
        this.routerRepository = routerRepository;
        this.shelfRepository = shelfRepository;
        this.sitesClient = sitesClient;
        this.mapper = mapper;
        this.requestValidator = requestValidator;
    }

    private static final Set<String> PATCHABLE_FIELDS = Set.of(
            "siteId",
            "hostname",
            "vendor",
            "model",
            "serialNumber",
            "managementIp",
            "softwareVersion",
            "status"
    );

    @Transactional
    public RouterResponse patchRouter(
            Long id,
            Map<String, Object> patch
    ) {

        Router router = findRouter(id);

        PatchUtils.validateFields(patch, PATCHABLE_FIELDS);

        RouterRequest request = new RouterRequest();

        request.setSiteId(
                PatchUtils.getLong(
                        patch, "siteId", router.getSiteId()
                )
        );

        request.setHostname(
                PatchUtils.getString(
                        patch, "hostname", router.getHostname()
                )
        );

        request.setVendor(
                PatchUtils.getString(
                        patch, "vendor", router.getVendor()
                )
        );

        request.setModel(
                PatchUtils.getString(
                        patch, "model", router.getModel()
                )
        );

        request.setSerialNumber(
                PatchUtils.getString(
                        patch, "serialNumber", router.getSerialNumber()
                )
        );

        request.setManagementIp(
                PatchUtils.getString(
                        patch, "managementIp", router.getManagementIp()
                )
        );

        request.setSoftwareVersion(
                PatchUtils.getString(
                        patch, "softwareVersion", router.getSoftwareVersion()
                )
        );

        request.setStatus(
                PatchUtils.getString(
                        patch, "status", router.getStatus()
                )
        );

        requestValidator.validate(request);

        return updateRouter(id, request);
    }

    @Transactional(readOnly = true)
    public Page<RouterResponse> getAllRouters(
            String status,
            Long siteId,
            Pageable pageable
    ) {

        Specification<Router> specification =
                EquipmentSpecifications
                        .<Router>textEquals("status", status)
                        .and(
                                EquipmentSpecifications
                                        .<Router>idEquals(
                                                "siteId", siteId
                                        )
                        );

        return routerRepository
                .findAll(specification, pageable)
                .map(mapper::toRouterResponse);
    }

    public RouterResponse getRouterById(Long id) {

        Router router = findRouter(id);

        return mapper.toRouterResponse(router);
    }

    public List<RouterResponse> getRoutersBySiteId(Long siteId) {

        sitesClient.validateSite(siteId);

        return routerRepository.findBySiteId(siteId)
                .stream()
                .map(mapper::toRouterResponse)
                .toList();
    }

    public RouterTreeResponse getRouterTree(Long id) {

        Router router = findRouter(id);

        return mapper.toRouterTreeResponse(router);
    }

    public List<RouterTreeResponse> getRouterTreesBySiteId(
            Long siteId
    ) {
        sitesClient.validateSite(siteId);

        return routerRepository.findBySiteId(siteId)
                .stream()
                .map(mapper::toRouterTreeResponse)
                .toList();
    }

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

    private Router findRouter(Long id) {

        return routerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Router not found: " + id
                        )
                );
    }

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

    public boolean existsBySiteId(Long siteId) {

        return routerRepository.existsBySiteId(siteId);
    }
}