package ma.uca.mlia.graphql;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Autorise le client React (Vite, port 5174 en dev) a appeler /graphql.
 * En production, restreindre aux origines reelles et preferer un reverse proxy
 * (meme origine) plutot qu'un CORS ouvert.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/graphql")
                .allowedOrigins("http://localhost:5173", "http://localhost:5174")
                .allowedMethods("POST", "OPTIONS")
                .allowedHeaders("*");
    }
}