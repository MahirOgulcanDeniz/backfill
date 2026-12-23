package com.backfill;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BackfillApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackfillApplication.class, args);
    }
}
