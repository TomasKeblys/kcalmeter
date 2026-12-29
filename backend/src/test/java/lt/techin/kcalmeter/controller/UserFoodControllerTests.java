package lt.techin.kcalmeter.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.model.User;
import lt.techin.kcalmeter.model.UserFood;
import lt.techin.kcalmeter.repository.FoodRepository;
import lt.techin.kcalmeter.repository.UserFoodRepository;
import lt.techin.kcalmeter.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserFoodControllerTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private FoodRepository foodRepository;

	@Autowired
	private UserFoodRepository userFoodRepository;

	private Long userId;

	private Long appleId;

	@BeforeEach
	void setUp() {
		userFoodRepository.deleteAll();
		userRepository.deleteAll();
		foodRepository.deleteAll();

		User user = new User();
		user.setEmail("jonas@example.com");
		user.setPassword("hash");
		userId = userRepository.save(user).getId();

		Food apple = new Food();
		apple.setName("Apple");
		apple.setSuggestedWeight(100);
		apple.setSuggestedCalories(52);
		appleId = foodRepository.save(apple).getId();
	}

	private String url(Long userId) {
		return "/api/users/" + userId + "/foods";
	}

	private String body(Object foodId, Object weight) {
		return "{\"foodId\":" + foodId + ",\"weight\":" + weight + "}";
	}

	// ---------- SCRUM-26: add a food item ----------

	@Test
	void addsFoodForTodayWithCalculatedCalories() throws Exception {
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body(appleId, 150)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.foodId").value(appleId))
			.andExpect(jsonPath("$.foodName").value("Apple"))
			.andExpect(jsonPath("$.createdAt").value(LocalDate.now().toString()))
			.andExpect(jsonPath("$.weight").value(150))
			.andExpect(jsonPath("$.calories").value(78)); // 150 g x 0.52 kcal/g

		assertThat(userFoodRepository.findByUserIdAndCreatedAt(userId, LocalDate.now())).hasSize(1);
	}

	@Test
	void acceptsMaximumWeight() throws Exception {
		// SCRUM-28: 5000 g is the largest allowed weight
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body(appleId, 5000)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.calories").value(2600)); // 5000 g x 0.52 kcal/g
	}

	@Test
	void addsSameFoodTwiceOnSameDay() throws Exception {
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body(appleId, 150)))
			.andExpect(status().isCreated());
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body(appleId, 100)))
			.andExpect(status().isCreated());

		assertThat(userFoodRepository.findByUserIdAndCreatedAt(userId, LocalDate.now())).hasSize(2);
	}

	@Test
	void rejectsUnknownUserOrFood() throws Exception {
		mvc.perform(post(url(999999L)).contentType(MediaType.APPLICATION_JSON).content(body(appleId, 150)))
			.andExpect(status().isNotFound());
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body(999999, 150)))
			.andExpect(status().isNotFound());
		assertThat(userFoodRepository.count()).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "not json", "{\"foodId\":1}", "{\"weight\":100}", "{\"foodId\":1,\"weight\":0}",
			"{\"foodId\":1,\"weight\":-5}",
			"{\"foodId\":1,\"weight\":5001}", "{\"foodId\":1,\"weight\":2000000000}", // SCRUM-28: upper limit "{\"foodId\":1,\"weight\":1.5}", "{\"foodId\":1,\"weight\":\"100\"}",
			"{\"foodId\":1,\"weight\":100,\"calories\":999}", "{\"foodId\":1,\"weight\":100,\"createdAt\":\"2020-01-01\"}" })
	void rejectsInvalidData(String body) throws Exception {
		mvc.perform(post(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		assertThat(userFoodRepository.count()).isZero();
	}

	// ---------- SCRUM-27: display today's food list ----------

	@Test
	void listsTodaysItemsInOrderAdded() throws Exception {
		addApple(userId, 150);
		addApple(userId, 100);
		addApple(userId, 50);

		mvc.perform(get(url(userId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(3))
			.andExpect(jsonPath("$[0].foodName").value("Apple"))
			.andExpect(jsonPath("$[0].weight").value(150))
			.andExpect(jsonPath("$[0].calories").value(78))
			.andExpect(jsonPath("$[2].weight").value(50));
	}

	@Test
	void returnsEmptyListWhenNothingAddedToday() throws Exception {
		mvc.perform(get(url(userId))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void listsOnlyThisUsersItemsForTheDay() throws Exception {
		addApple(userId, 150);

		User other = new User();
		other.setEmail("ona@example.com");
		other.setPassword("hash");
		Long otherId = userRepository.save(other).getId();
		addApple(otherId, 200);

		// an item from yesterday must not show up in today's list
		User user = userRepository.findById(userId).orElseThrow();
		Food apple = foodRepository.findById(appleId).orElseThrow();
		userFoodRepository.save(new UserFood(user, apple, LocalDate.now().minusDays(1), 300));

		mvc.perform(get(url(userId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].weight").value(150));

		mvc.perform(get(url(userId)).param("date", LocalDate.now().minusDays(1).toString()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].weight").value(300));
	}

	@Test
	void listRejectsUnknownUserOrBadDate() throws Exception {
		mvc.perform(get(url(999999L))).andExpect(status().isNotFound());
		mvc.perform(get(url(userId)).param("date", "not-a-date")).andExpect(status().isBadRequest());
	}

	// ---------- SCRUM-29: remove a food item ----------

	private Long addApple(Long forUserId, int weight) {
		User user = userRepository.findById(forUserId).orElseThrow();
		Food apple = foodRepository.findById(appleId).orElseThrow();
		return userFoodRepository.save(new UserFood(user, apple, LocalDate.now(), weight)).getId();
	}

	@Test
	void removesOneItemAndKeepsTheOthers() throws Exception {
		Long breakfast = addApple(userId, 150);
		Long lunch = addApple(userId, 100);

		mvc.perform(delete(url(userId) + "/" + breakfast)).andExpect(status().isNoContent());

		assertThat(userFoodRepository.findById(breakfast)).isEmpty();
		assertThat(userFoodRepository.findById(lunch)).isPresent();
		assertThat(foodRepository.findById(appleId)).isPresent(); // the food itself stays in the catalog
		assertThat(userRepository.findById(userId)).isPresent();
	}

	@Test
	void removesTheLastItem() throws Exception {
		Long only = addApple(userId, 150);

		mvc.perform(delete(url(userId) + "/" + only)).andExpect(status().isNoContent());

		assertThat(userFoodRepository.findByUserIdAndCreatedAt(userId, LocalDate.now())).isEmpty();
	}

	@Test
	void rejectsUnknownItem() throws Exception {
		mvc.perform(delete(url(userId) + "/999999")).andExpect(status().isNotFound());
		mvc.perform(delete(url(userId) + "/abc")).andExpect(status().isBadRequest());
	}

	@Test
	void cannotRemoveAnotherUsersItem() throws Exception {
		User other = new User();
		other.setEmail("ona@example.com");
		other.setPassword("hash");
		Long otherId = userRepository.save(other).getId();
		Long othersItem = addApple(otherId, 150);

		mvc.perform(delete(url(userId) + "/" + othersItem)).andExpect(status().isNotFound());

		assertThat(userFoodRepository.findById(othersItem)).isPresent();
	}

}
