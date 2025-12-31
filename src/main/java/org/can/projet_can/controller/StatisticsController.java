package org.can.projet_can.controller;


import org.can.projet_can.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/top10")
    public Object getTop10ActiveSpectators() {
        return statisticsService.getTop10MostActiveSpectators();
    }

    @GetMapping("/nationalities")
    public Map<String, Long> getNationalityDistribution() {
        return statisticsService.getNationalityDistribution();
    }

    @GetMapping("/ticket-types")
    public Map<String, Long> getTicketTypeDistribution() {
        return statisticsService.getTicketTypeDistribution();
    }

    @GetMapping("/behaviour-categories")
    public Map<String, Long> getBehaviourCategoryDistribution() {
        return statisticsService.getBehaviourCategoryDistribution();
    }

    @GetMapping("/report")
    public Map<String, Object> getCompleteReport() {
        return statisticsService.generateCompleteReport();
    }
}