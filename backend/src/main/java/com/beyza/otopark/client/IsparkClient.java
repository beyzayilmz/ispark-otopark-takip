package com.beyza.otopark.client;

import com.beyza.otopark.dto.IsparkParkDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class IsparkClient {

    private final RestClient restClient;

    public IsparkClient(@Value("${ispark.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(20_000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public List<IsparkParkDto> fetchParks() {
        List<IsparkParkDto> parks = restClient.get()
                .uri("/Park")
                .retrieve()
                .body(new ParameterizedTypeReference<List<IsparkParkDto>>() {});
        return parks != null ? parks : List.of();
    }
}