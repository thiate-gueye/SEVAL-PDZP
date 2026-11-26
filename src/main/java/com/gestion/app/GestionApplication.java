package com.gestion.app;

import com.gestion.app.model.Roles;
import com.gestion.app.model.User;
import com.gestion.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class GestionApplication {
	@Autowired
	private UserRepository userRepository;
	public static void main(String[] args) {
		SpringApplication.run(GestionApplication.class, args);
	}

	@Bean
	CommandLineRunner runner() {
		return args -> {
			if (userRepository.countUsers() < 1) {
				User user = new User();
				user.setId(0L);
				user.setActif(true);
				user.setAdmin(true);
				user.setRole(Roles.Visiteur);
				user.setFirstName("Khadim");
				user.setLastName("GUEYE");
				user.setUsername("gsi.pdzp@gmail.com");
				user.setPassword("$2a$10$1cq0dlFrkjP2MyTwjjkOIeQJKKKFcO/Wby28jvtb1Rp5HDawnX1oK");
				userRepository.save(user);
			}
		};
	}
	@Bean
	public static PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}