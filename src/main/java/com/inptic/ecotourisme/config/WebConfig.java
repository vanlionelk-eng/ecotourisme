package com.inptic.ecotourisme.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** Sert les images des parcs depuis le disque d'abord (pas besoin que l'IDE les recopie), puis depuis le classpath. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/parcs/**")
                .addResourceLocations("file:src/main/resources/static/images/parcs/",
                        "classpath:/static/images/parcs/")
                .setCachePeriod(0);
    }
}
