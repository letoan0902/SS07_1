package org.example.ss07_1;

import com.bank.digital.transaction.service.TransactionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {
        "org.example.ss07_1",
        "com.bank.digital"
})
public class Ss071Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss071Application.class, args);
    }

    @Bean
    public CommandLineRunner demo(TransactionService transactionService) {
        return args -> {
            System.out.println("===== DEMO: AOP Performance Logging =====");
            transactionService.processPayment("ACC-001", 500_000);
            transactionService.transferMoney("ACC-001", "ACC-002", 200_000);
            transactionService.checkBalance("ACC-001");
            System.out.println("===== END DEMO =====");
        };
    }
}
