package com.example.postservice.util;

import com.example.microcore.component.AbstractWebClient;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class AsyncWebClientUtil extends AbstractWebClient {

    private final WebClient webClient;

    public <T> Mono<T> get(String url, Map<String, String> headers, Map<String, String> queryParams, Class<T> responseType) {
        return webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path(url);
                    if (!Objects.isNull(queryParams)) {
                        queryParams.forEach(uriBuilder::queryParam);
                    }
                    return uriBuilder.build();
                })
                .headers(httpHeaders -> {
                    if (!Objects.isNull(headers)) {
                        headers.forEach(httpHeaders::add);
                    }
                })
                .retrieve()
                .bodyToMono(responseType); // 동기 처리
    }

    public <T, B> Mono<T> post(String url, Map<String, String> headers, B body, Class<T> responseType) {
        return webClient.post()
                .uri(url)
                .headers(httpHeaders -> {
                    if (!Objects.isNull(headers)) {
                        headers.forEach(httpHeaders::add);
                    }
                })
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType);
    }

    public <T, B> Mono<T> put(String url, Map<String, String> headers, B body, Class<T> responseType) {
        return webClient.put()
                .uri(url)
                .headers(httpHeaders -> {
                    if (!Objects.isNull(headers)) {
                        headers.forEach(httpHeaders::add);
                    }
                })
                .bodyValue(body)
                .retrieve()
                .bodyToMono(responseType);
    }

    public <T> Mono<T> delete(String url, Map<String, String> headers, Map<String, String> queryParams, Class<T> responseType) {
        return webClient.delete()
                .uri(uriBuilder -> {
                    uriBuilder.path(url);
                    if (!Objects.isNull(queryParams)) {
                        queryParams.forEach(uriBuilder::queryParam);
                    }
                    return uriBuilder.build();
                })
                .headers(httpHeaders -> {
                    if (!Objects.isNull(headers)) {
                        headers.forEach(httpHeaders::add);
                    }
                })
                .retrieve()
                .bodyToMono(responseType);
    }
}
