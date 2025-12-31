package org.can.projet_can;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProjetCanApplication {
    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job importSpectatorJob;

    @Autowired
    private Job statisticsJob;


    public static void main(String[] args) {
        SpringApplication.run(ProjetCanApplication.class, args);
    }

    @Bean
    public ApplicationRunner applicationRunner(JobLauncher jobLauncher, Job importSpectatorJob) {
        return args -> {
            System.out.println("=========================================");
            System.out.println("*** Projet CAN - Traitement Batch ****");
            System.out.println("=========================================");

            // Vérifiez que le job est bien injecté
            System.out.println("Job disponible: " + (importSpectatorJob != null ? "OUI" : "NON"));
            System.out.println("JobLauncher disponible: " + (jobLauncher != null ? "OUI" : "NON"));

            System.out.println("1. Lecture des fichiers JSON et XML");
            System.out.println("2. Validation et normalisation des données");
            System.out.println("3. Enregistrement dans la base de données");
            System.out.println("=========================================");

            try {
                JobParameters params = new JobParametersBuilder()
                        .addLong("startAt", System.currentTimeMillis())
                        .addString("jobId", "import_" + System.currentTimeMillis())
                        .toJobParameters();

                System.out.println("Démarrage du traitement batch...");
                jobLauncher.run(importSpectatorJob, params);
                System.out.println("Traitement batch terminé avec succès!");

                // 2. Lancer le job de calcul des statistiques
                Thread.sleep(2000);
                JobParameters statsParams = new JobParametersBuilder()
                        .addLong("startAt", System.currentTimeMillis())
                        .addString("jobId", "stats_" + System.currentTimeMillis())
                        .toJobParameters();

                System.out.println("\nDémarrage du calcul des statistiques...");
                jobLauncher.run(statisticsJob, statsParams);

                System.out.println("\n=========================================");
                System.out.println("*** Traitement terminé avec succès! ****");
                System.out.println("=========================================");
                System.out.println("\nAccédez aux statistiques via:");
                System.out.println("  - http://localhost:8080/api/statistics/top10");
                System.out.println("  - http://localhost:8080/api/statistics/report");
                System.out.println("=========================================");

            } catch (Exception e) {
                System.err.println("Erreur lors du traitement batch: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }


}