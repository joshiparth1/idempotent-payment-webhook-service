
package com.parth.paymentwebhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PaymentWebhookServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PaymentWebhookServiceApplication.class, args);
	}
}
