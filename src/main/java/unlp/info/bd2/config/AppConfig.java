package unlp.info.bd2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import unlp.info.bd2.repositories.*;
import unlp.info.bd2.services.*;

@Configuration
public class AppConfig {

    @Bean
    @Primary
    public ToursService createService() {
        ToursRepositoryImpl repository = this.createRepository();
        return new ToursServiceImpl(repository);
    }

    @Bean
    @Primary
    public ToursRepositoryImpl createRepository() {
        return new ToursRepositoryImpl();
    }
}
