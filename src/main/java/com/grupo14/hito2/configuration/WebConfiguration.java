package com.grupo14.hito2.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfiguration implements WebMvcConfigurer {

    private final CuentaActivaInterceptor cuentaActivaInterceptor;
    private final UnidadDelResponsableResolver unidadDelResponsableResolver;

        @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cuentaActivaInterceptor)
                .excludePathPatterns("/cambiar-password", "/login", "/logout", "/", "/registro",
                        "/error", "/css/**", "/js/**", "/imgs/**", "/vendor/**",
                        "/api/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(unidadDelResponsableResolver);
    }
}
