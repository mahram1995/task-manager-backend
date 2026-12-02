
package com.mislbd.sprint.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.OAuthScope;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Task Management API",
                version = "1.0",
                description = "REST API documentation for Task Manager"
        ),
        security = {
                @SecurityRequirement(
                        name = "TaskManagerOAuth",
                        scopes = {"api"}
                )
        }
)
@SecurityScheme(
        name = "TaskManagerOAuth",
        type = SecuritySchemeType.OAUTH2,
        flows = @OAuthFlows(
                password = @OAuthFlow(
                        tokenUrl = "/task-manager-service/api/auth/swagger-token",
                        scopes = {
                                @OAuthScope(
                                        name = "api",
                                        description = "Access Task Manager APIs"
                                )
                        }
                )
        )
)
public class OpenApiConfig {
}
