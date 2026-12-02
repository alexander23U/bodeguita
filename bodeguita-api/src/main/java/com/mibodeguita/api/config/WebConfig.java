package com.mibodeguita.api.config;

import com.mibodeguita.api.service.ImagenProductoService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Publica las imágenes guardadas en disco: GET /uploads/productos/{archivo}. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ImagenProductoService imagenService;

    public WebConfig(ImagenProductoService imagenService) {
        this.imagenService = imagenService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/productos/**")
                .addResourceLocations(imagenService.getCarpeta().toUri().toString());
    }
}
