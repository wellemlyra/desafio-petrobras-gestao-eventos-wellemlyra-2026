package br.com.desafio.gestaoeventos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI gestaoEventosOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Gestão de Eventos")
                .description("""
                        Cadastro, consulta, atualização e remoção lógica de eventos.
                        Datas sem fuso representam o horário civil de America/Sao_Paulo.
                        A exclusão marca deleted = true e preserva a linha.
                        """)
                .version("1.0.0"));
    }
}
