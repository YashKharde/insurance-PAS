package com.harbor.shared;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LocalServerConfig {
    @Bean
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> localConnector() {
        // NIO2 avoids a Java selector startup issue in the Windows development environment.
        return server -> server.setProtocol("org.apache.coyote.http11.Http11Nio2Protocol");
    }
}
