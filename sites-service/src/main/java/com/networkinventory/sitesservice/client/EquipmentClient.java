package com.networkinventory.sitesservice.client;

import com.networkinventory.sitesservice.exception.ServiceUnavailableException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class EquipmentClient {

    private final RestClient restClient;

    public EquipmentClient(
            @Value("${services.equipment.url:http://localhost:8084}")
            String equipmentUrl
    ) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(equipmentUrl)
                .requestFactory(factory)
                .build();
    }

    public boolean siteHasRouters(Long siteId) {

        try {

            Boolean result = restClient.get()
                    .uri(
                            "/internal/sites/{siteId}/routers/exists",
                            siteId
                    )
                    .retrieve()
                    .body(Boolean.class);

            if (result == null) {
                throw new ServiceUnavailableException(
                        "Invalid response from Equipment Service"
                );
            }

            return result;

        } catch (RestClientException e) {

            throw new ServiceUnavailableException(
                    "Unable to communicate with Equipment Service"
            );
        }
    }
}