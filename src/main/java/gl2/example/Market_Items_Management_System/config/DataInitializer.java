package gl2.example.Market_Items_Management_System.config;

import gl2.example.Market_Items_Management_System.service.ItemsService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(ItemsService itemsService) {
        return args -> {
            itemsService.resetData();
        };
    }
}
