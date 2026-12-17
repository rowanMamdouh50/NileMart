package org.route.config;


import org.route.service.ProductService;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.time.Clock;

@Configuration
@ComponentScan("org.route")
@PropertySource("classpath:application.properties")

public class AppConfig {

  //  @Bean
//    PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
//        return new PropertySourcesPlaceholderConfigurer();
//    }

//    @Bean
//    @Scope("prototype")
//    ProductService productService(){
//        return new ProductService(inMemoryProductRepository(), standardPricingService());
//    }
//
//    @Bean
//    InMemoryProductRepository inMemoryProductRepository() {
//        return new InMemoryProductRepository();
//    }
//
//    @Bean
//    StandardPricingService standardPricingService() {
//        return new StandardPricingService();
//    }
//
//    @Bean
//    PromotionalPricingService promotionalPricingService() {
//        return new PromotionalPricingService(BigDecimal.valueOf(10));
//    }

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

}

