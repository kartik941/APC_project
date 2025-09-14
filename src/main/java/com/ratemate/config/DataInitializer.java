package com.ratemate.config;

import com.ratemate.model.Item;
import com.ratemate.model.User;
import com.ratemate.repository.ItemRepository;
import com.ratemate.repository.UserRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
	@Bean
	CommandLineRunner initData(UserRepository userRepository, ItemRepository itemRepository, PasswordEncoder encoder) {
		return args -> {
			// Always ensure admin user exists with correct role
			userRepository.findByUsername("admin").ifPresentOrElse(
				existingAdmin -> {
					if (!"ADMIN".equals(existingAdmin.getRoles())) {
						existingAdmin.setRoles("ADMIN");
						userRepository.save(existingAdmin);
						System.out.println("Updated admin user role to ADMIN");
					}
				},
				() -> {
					User admin = new User();
					admin.setUsername("admin");
					admin.setPassword(encoder.encode("admin123"));
					admin.setRoles("ADMIN");
					userRepository.save(admin);
					System.out.println("Created admin user");
				}
			);

			if (userRepository.count() <= 1) { // Only create demo users if database is mostly empty
				// Create alice if she doesn't exist
				if (!userRepository.existsByUsername("alice")) {
					User alice = new User();
					alice.setUsername("alice");
					alice.setPassword(encoder.encode("password"));
					alice.setRoles("USER");
					userRepository.save(alice);
					System.out.println("Created alice user");
				}

				// Create bob if he doesn't exist
				if (!userRepository.existsByUsername("bob")) {
					User bob = new User();
					bob.setUsername("bob");
					bob.setPassword(encoder.encode("password"));
					bob.setRoles("USER");
					userRepository.save(bob);
					System.out.println("Created bob user");
				}
			}

			if (itemRepository.count() == 0) {
				itemRepository.saveAll(List.of(
					item("The Matrix", "Movie", "https://www.imdb.com/title/tt0133093/"),
					item("Inception", "Movie", "https://www.imdb.com/title/tt1375666/"),
					item("Interstellar", "Movie", "https://www.imdb.com/title/tt0816692/"),
					item("The Pragmatic Programmer", "Book", "https://www.amazon.com/Pragmatic-Programmer-journey-mastery-Anniversary/dp/0135957052"),
					item("Clean Code", "Book", "https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882")
				));
			}
		};
	}

	private Item item(String name, String desc, String url) {
		Item i = new Item();
		i.setName(name);
		i.setDescription(desc);
		i.setUrl(url);
		return i;
	}
}




