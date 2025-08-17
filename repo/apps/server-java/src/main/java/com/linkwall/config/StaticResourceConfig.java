package com.linkwall.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Portal 静态资源 + SPA 回退
        registry.addResourceHandler("/portal/**")
                .addResourceLocations("classpath:/static/portal/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected org.springframework.core.io.Resource getResource(String resourcePath,
                                                                               org.springframework.core.io.Resource location)
                            throws IOException {
                        var requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        return new ClassPathResource("/static/portal/index.html");
                    }
                });

        // Admin 静态资源 + SPA 回退
        registry.addResourceHandler("/admin/**")
                .addResourceLocations("classpath:/static/admin/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected org.springframework.core.io.Resource getResource(String resourcePath,
                                                                               org.springframework.core.io.Resource location)
                            throws IOException {
                        var requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        return new ClassPathResource("/static/admin/index.html");
                    }
                });
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 根路径 -> 重定向到 /portal/
        registry.addViewController("/").setViewName("redirect:/portal/");
        // 规范化 /portal 和 /admin 末尾斜杠
        registry.addViewController("/portal").setViewName("redirect:/portal/");
        registry.addViewController("/admin").setViewName("redirect:/admin/");
        // 仅对根入口做单次 forward；不要对 /** 做 forward
        registry.addViewController("/portal/").setViewName("forward:/portal/index.html");
        registry.addViewController("/admin/").setViewName("forward:/admin/index.html");
    }
}
