package at.ac.tgm.echoguard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EchoGuard API")
                        .version("1.0")
                        .description("Lärmmessung – Rohdaten + Aggregate + Live-Stream"))
                .addServersItem(new Server().url("/").description("Lokaler Server"));
    }
}
