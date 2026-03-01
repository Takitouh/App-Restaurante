package com.v1.restaurante.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Configuration
public class ConfigWebMVC implements WebMvcConfigurer {

    @Value("${ruta.imagenes}")
    private String rutaCarpetaImagenes;

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
        registry.addViewController("/menu").setViewName("forward:/index.html");
        registry.addViewController("/admin-menu/**").setViewName("forward:/index.html");
        registry.addViewController("/login").setViewName("forward:/index.html");


    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path path = Paths.get(rutaCarpetaImagenes).toAbsolutePath().normalize();
        registry.addResourceHandler("/imgs/**")
                .addResourceLocations("file:" + path + "/").setCacheControl(CacheControl.maxAge(Duration.ofDays(30))
                        .cachePublic());

        registry.addResourceHandler("/assets/**").addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic());
    }
}


