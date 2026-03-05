package com.alituran;

import com.alituran.service.AmazonScrapperService;
import com.alituran.service.HepsiburadaScrapperService;
import com.alituran.service.TrendyolScrapperService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DropifyApplication implements CommandLineRunner {

    public DropifyApplication(TrendyolScrapperService scrapperService, HepsiburadaScrapperService hepsiburadaScrapperService, AmazonScrapperService amazonScrapperService, TrendyolScrapperService trendyolScrapperService) {
        this.scrapperService = scrapperService;
        this.hepsiburadaScrapperService = hepsiburadaScrapperService;
        this.amazonScrapperService = amazonScrapperService;
        this.trendyolScrapperService = trendyolScrapperService;
    }

    public static void main(String[] args) {
        SpringApplication.run(DropifyApplication.class, args);
    }


    private final TrendyolScrapperService scrapperService;

    private final HepsiburadaScrapperService  hepsiburadaScrapperService;

    private final AmazonScrapperService amazonScrapperService;

    private final TrendyolScrapperService trendyolScrapperService;

    @Override
    public void run(String... args) throws Exception {

      /*amazonScrapperService.searchProduct("laptop");*/


    }
}
