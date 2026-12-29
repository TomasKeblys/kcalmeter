package lt.techin.kcalmeter.config;

import java.time.LocalDate;
import java.util.List;

import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.model.User;
import lt.techin.kcalmeter.model.UserFood;
import lt.techin.kcalmeter.repository.FoodRepository;
import lt.techin.kcalmeter.repository.UserFoodRepository;
import lt.techin.kcalmeter.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * SCRUM-31: test data for the frontend. The H2 database is in memory and empty after
 * every restart, so this fills it with a demo user (id 1, used by the frontend until
 * login exists), a calorie goal, a food catalog and two items for today.
 *
 * Runs only when kcalmeter.demo-data=true (application.properties) and only into an
 * empty database. Written in Java instead of data.sql, so the password is hashed by
 * the same PasswordEncoder and the ratio and calories are calculated by the entities.
 */
@Component
@ConditionalOnProperty(name = "kcalmeter.demo-data", havingValue = "true")
public class DemoDataLoader implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

	public static final String DEMO_EMAIL = "demo@kcalmeter.lt";

	public static final String DEMO_PASSWORD = "demo12345";

	private final UserRepository userRepository;

	private final FoodRepository foodRepository;

	private final UserFoodRepository userFoodRepository;

	private final PasswordEncoder passwordEncoder;

	public DemoDataLoader(UserRepository userRepository, FoodRepository foodRepository,
			UserFoodRepository userFoodRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.foodRepository = foodRepository;
		this.userFoodRepository = userFoodRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		// Never add demo data on top of real data
		if (userRepository.count() > 0 || foodRepository.count() > 0) {
			return;
		}

		User demo = new User();
		demo.setEmail(DEMO_EMAIL);
		demo.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
		demo.setDailyCalorieGoal(2200);
		demo = userRepository.save(demo);

		// name, typical portion in grams, kcal in that portion
		List<Food> foods = List.of(food("Oatmeal (dry)", 60, 228), food("Milk (2%)", 200, 100),
				food("Banana", 120, 107), food("Almonds", 10, 58), food("Greek yogurt (2%)", 170, 124),
				food("Blueberries", 100, 57), food("Chicken breast (cooked)", 150, 248),
				food("Brown rice (cooked)", 180, 200), food("Broccoli", 150, 53), food("Olive oil", 10, 90),
				food("Apple", 150, 78), food("Peanut butter", 20, 118), food("Salmon (cooked)", 130, 270),
				food("Sweet potato (baked)", 200, 180), food("Green salad", 100, 20),
				food("Whole-grain bread", 60, 224));
		foods = foodRepository.saveAll(foods);

		// Two items for today, so the food list isn't empty on first load
		userFoodRepository.save(new UserFood(demo, foods.get(0), LocalDate.now(), 60)); // oatmeal
		userFoodRepository.save(new UserFood(demo, foods.get(2), LocalDate.now(), 120)); // banana

		log.info("Demo data loaded: user id {} ({} / {}), {} foods", demo.getId(), DEMO_EMAIL, DEMO_PASSWORD,
				foods.size());
	}

	private static Food food(String name, int weight, int calories) {
		Food food = new Food();
		food.setName(name);
		food.setSuggestedWeight(weight);
		food.setSuggestedCalories(calories);
		return food;
	}

}
