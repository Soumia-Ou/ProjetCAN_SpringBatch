package org.can.projet_can.batch.config;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.batch.BatchAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing //Active Spring Batch
public class BatchConfig {

    @Bean
    //Injecte les tables batch dans la DB
    public DataSourceInitializer dataSourceInitializer(DataSource dataSource) {
        System.out.println("=== CONFIGURATION BATCH - Initialisation des tables ===");

        DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(dataSource);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        //Script SQL générant la structure batch
        populator.addScript(new ClassPathResource("org/springframework/batch/core/schema-mysql.sql"));
        populator.setContinueOnError(true);

        initializer.setDatabasePopulator(populator);
        initializer.setEnabled(true);

        return initializer;
    }
}