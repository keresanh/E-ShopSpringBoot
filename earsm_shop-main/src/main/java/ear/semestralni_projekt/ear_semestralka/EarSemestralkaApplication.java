package ear.semestralni_projekt.ear_semestralka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan("ear.semestralni_projekt.ear_semestralka.model")
public class EarSemestralkaApplication {

	public static void main(String[] args) {
		SpringApplication.run(EarSemestralkaApplication.class, args);
	}

}
