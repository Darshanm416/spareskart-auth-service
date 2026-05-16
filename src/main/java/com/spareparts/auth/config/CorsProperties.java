package com.spareparts.auth.config;

import java.util.Arrays;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.cors")
public class CorsProperties {

    /** Comma-separated origins, e.g. {@code http://localhost:5173,http://localhost:3000} */
    private String allowedOrigins = "http://localhost:5173";

    public List<String> allowedOriginList() {
        return Arrays.stream(StringUtils.commaDelimitedListToStringArray(allowedOrigins))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }
}
