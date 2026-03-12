package at.ac.tgm.echoguard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI echoGuardOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EchoGuard API")
                        .version("1.0")
                        .description("Lärmmessung – Rohdaten, Aggregate, Live-WebSocket")
                        .contact(new Contact().name("Aron Handan")))
                .addServersItem(new Server().url("http://localhost:9080").description("Local"));
    }
}
