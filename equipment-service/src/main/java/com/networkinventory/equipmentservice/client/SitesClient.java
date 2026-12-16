package com.networkinventory.equipmentservice.client;

import com.networkinventory.equipmentservice.exception.ResourceNotFoundException;
import com.networkinventory.equipmentservice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;

@Component
public class SitesClient {

    private final RestClient restClient;

    public SitesClient(
            @Value("${services.sites.url}") String sitesUrl
    ) {
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(sitesUrl)
                .requestFactory(factory)
                .build();
    }

    public void validateSite(Long siteId) {

        try {
            restClient.get()
                    .uri("/api/v1/sites/{id}", siteId)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.NotFound e) {

            throw new ResourceNotFoundException(
                    "Network site not found: " + siteId
            );

        } catch (RestClientException e) {

            throw new ServiceUnavailableException(
                    "Unable to communicate with Sites Service"
            );
        }
    }
}