package pt.utp.estg.pp.printhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI (Swagger UI disponível em {@code /swagger-ui.html}).
 * <p>
 * Define o título, a descrição e a versão da API, e o esquema de autenticação
 * por token JWT ({@code Bearer}), para se poderem testar os endpoints protegidos
 * diretamente no Swagger através do botão "Authorize".
 */
@Configuration
public class OpenApiConfig {

    /** Nome do esquema de segurança usado no Swagger. */
    private static final String BEARER_AUTH = "bearerAuth";

    /**
     * Cria a configuração da documentação da API.
     *
     * @return objeto {@link OpenAPI} com as informações da API e o esquema de autenticação JWT
     */
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("3D Print Hub API")
                        .description("API REST da loja online de impressão 3D: catálogo, pedidos de impressão personalizada, carrinho e encomendas.")
                        .version("1.0"))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH));
    }
}