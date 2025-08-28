package bot.preco.pricebot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableCaching
public class PricebotApplication {

	public static void main(String[] args) {
		SpringApplication.run(PricebotApplication.class, args);
	}

}
