package com.example.loveplayer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.upload.dir}") private String uploadDir;

    @Override public void addResourceHandlers(ResourceHandlerRegistry r) {
        Path path = Path.of(uploadDir).toAbsolutePath().normalize();
        r.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + path + "/");
    }
}