package com.pharmacovigilance.mailworkflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pharmacovigilanceOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Development Server");

        Server prodServer = new Server();
        prodServer.setUrl("https://api.pharmacovigilance.com");
        prodServer.setDescription("Production Server");

        Contact contact = new Contact();
        contact.setEmail("support@pharmacovigilance.com");
        contact.setName("Pharmacovigilance Support Team");

        License license = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Mail Workflow Pharmacovigilance API")
                .version("1.0.0")
                .contact(contact)
                .description("REST API for email monitoring and pharmacovigilance workflow management. " +
                        "This API automatically monitors email inboxes, parses incoming emails for " +
                        "adverse events and safety reports, and creates structured workflow items for " +
                        "pharmacovigilance case management.")
                .termsOfService("https://pharmacovigilance.com/terms")
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}

