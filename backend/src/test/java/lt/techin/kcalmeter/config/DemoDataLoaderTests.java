package lt.techin.kcalmeter.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import lt.techin.kcalmeter.model.User;
import lt.techin.kcalmeter.repository.FoodRepository;
import lt.techin.kcalmeter.repository.UserFoodRepository;
import lt.techin.kcalmeter.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

/** SCRUM-31: the demo data the frontend relies on. */
@SpringBootTest
class DemoDataLoaderTests {

	@Autowired
	private DemoDataLoader loader;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private FoodRepository foodRepository;

	@Autowired
	private UserFoodRepository userFoodRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@BeforeEach
	void emptyDatabase() {
		userFoodRepository.deleteAll();
		userRepository.deleteAll();
		foodRepository.deleteAll();
	}

	@Test
	void loadsDemoUserFoodsAndTodaysItems() {
		loader.run(null);

		assertThat(userRepository.count()).isEqualTo(1);
		User demo = userRepository.findAll().getFirst();
		assertThat(demo.getEmail()).isEqualTo(DemoDataLoader.DEMO_EMAIL);
		assertThat(passwordEncoder.matches(DemoDataLoader.DEMO_PASSWORD, demo.getPassword())).isTrue();
		assertThat(demo.getDailyCalorieGoal()).isEqualTo(2200);

		assertThat(foodRepository.count()).isEqualTo(16);
		assertThat(userFoodRepository.findByUserIdAndCreatedAt(demo.getId(), LocalDate.now())).hasSize(2);
	}

	@Test
	void doesNothingWhenDataAlreadyExists() {
		loader.run(null);
		loader.run(null); // second run must not add duplicates

		assertThat(userRepository.count()).isEqualTo(1);
		assertThat(foodRepository.count()).isEqualTo(16);
		assertThat(userFoodRepository.count()).isEqualTo(2);
	}

}
