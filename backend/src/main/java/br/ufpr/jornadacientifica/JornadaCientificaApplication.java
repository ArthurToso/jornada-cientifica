package br.ufpr.jornadacientifica;

import me.paulschwarz.springdotenv.spring.DotenvApplicationInitializer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class JornadaCientificaApplication {

    public static void main(String[] args) {
        // O spring-dotenv 5.x nao se auto-registra: o jar dele nao traz spring.factories
        // nem AutoConfiguration.imports, diferente da maioria das libs do ecossistema
        // Spring. Sem registrar este initializer aqui, backend/.env e simplesmente
        // ignorado e ${JORNADA_JWT_SEGREDO} quebra o start.
        //
        // O initializer roda antes de qualquer bean ser criado, entao o valor do .env
        // ja esta disponivel quando o @Value do JwtService e resolvido.
        //
        // (Registrar via a propriedade context.initializer.classes nao funciona no
        // Spring Boot 3.5: DelegatingApplicationContextInitializer, que lia essa
        // propriedade, foi removido do spring.factories do framework.)
        new SpringApplicationBuilder(JornadaCientificaApplication.class)
                .initializers(new DotenvApplicationInitializer())
                .run(args);
    }
}
