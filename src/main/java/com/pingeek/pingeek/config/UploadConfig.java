package com.pingeek.pingeek.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadConfig implements WebMvcConfigurer {

    /** Carpeta donde se guardan las fotos de los productos (junto al pom.xml). */
    public static final Path CARPETA = Paths.get("uploads").toAbsolutePath().normalize();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Files.createDirectories(CARPETA);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo crear la carpeta de fotos: " + CARPETA, e);
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(CARPETA.toUri().toString());
    }
}