package com.nexustel.common.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexustel.common.ApiException;
import com.nexustel.common.AuthHeaders;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;

@Configuration
@ConditionalOnClass(RequestInterceptor.class)
public class FeignSupport {
    @Bean
    public RequestInterceptor internalToken(@Value("${tbs.internal-token}") String token) {
        return template -> template.header(AuthHeaders.INTERNAL, token);
    }

    @Bean
    public ErrorDecoder errorDecoder(ObjectMapper objectMapper) {
        return (methodKey, response) -> {
            String message = "Downstream call failed";
            try (InputStream in = response.body() == null ? null : response.body().asInputStream()) {
                if (in != null) {
                    JsonNode node = objectMapper.readTree(in);
                    if (node.hasNonNull("message")) {
                        message = node.get("message").asText();
                    }
                }
            } catch (Exception ignored) {
                message = "Downstream call failed with status " + response.status();
            }
            int status = response.status() > 0 ? response.status() : 502;
            return new ApiException(status, message);
        };
    }
}
