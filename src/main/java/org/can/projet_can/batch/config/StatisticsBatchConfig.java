package org.can.projet_can.batch.config;

import org.can.projet_can.batch.processor.StatisticsProcessor;
import org.can.projet_can.batch.reader.SpectatorIdReader;
import org.can.projet_can.batch.writer.StatisticsWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class StatisticsBatchConfig {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private SpectatorIdReader spectatorIdReader;

    @Autowired
    private StatisticsProcessor statisticsProcessor;

    @Autowired
    private StatisticsWriter statisticsWriter;

    @Bean
    public ItemReader<String> statisticsItemReader() {
        return spectatorIdReader;
    }
    @Bean
    public Step calculateStatisticsStep() {
        return new StepBuilder("calculateStatisticsStep", jobRepository)
                .<String, org.can.projet_can.model.entity.SpectatorStats>chunk(10, transactionManager)
                .reader(statisticsItemReader())
                .processor(statisticsProcessor)
                .writer(statisticsWriter)

                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(10)

                .build();
    }


    @Bean
    public Job statisticsJob() {
        return new JobBuilder("statisticsJob", jobRepository)
                .start(calculateStatisticsStep())
                .build();
    }
}