package com.networkinventory.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.web.servlet.function.RequestPredicates.path;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.removeRequestHeader;

@Configuration
public class GatewayConfig {

    @Value("${services.sites.url}")
    private String sitesUrl;

    @Value("${services.equipment.url}")
    private String equipmentUrl;

    @Bean
    public RouterFunction<ServerResponse> sitesRoutes() {

        return route("sites-service")
                .route(
                        path("/api/v1/sites")
                                .or(path("/api/v1/sites/**")),
                        http()
                )
                .before(uri(sitesUrl))
                .before(removeRequestHeader("Authorization"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> equipmentRoutes() {

        return route("equipment-service")
                .route(
                        path("/api/v1/routers")
                                .or(path("/api/v1/routers/**"))
                                .or(path("/api/v1/shelves"))
                                .or(path("/api/v1/shelves/**"))
                                .or(path("/api/v1/slots"))
                                .or(path("/api/v1/slots/**"))
                                .or(path("/api/v1/cards"))
                                .or(path("/api/v1/cards/**")),
                        http()
                )
                .before(uri(equipmentUrl))
                .before(removeRequestHeader("Authorization"))
                .build();
    }
}