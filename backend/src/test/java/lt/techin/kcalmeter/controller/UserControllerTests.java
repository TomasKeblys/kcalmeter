package lt.techin.kcalmeter.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTests {

	private static final String URL = "/api/users";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private FoodRepository foodRepository;

	@Autowired
	private UserFoodRepository userFoodRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private Long id;

	@BeforeEach
	void setUp() {
		userFoodRepository.deleteAll();
		userRepository.deleteAll();
		foodRepository.deleteAll();
		User user = new User();
		user.setEmail("jonas@example.com");
		user.setPassword(passwordEncoder.encode("password123"));
		id = userRepository.save(user).getId();
	}

	@Test
	void createsUserWithHashedPasswordAndUserRole() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
			.content("{\"email\":\"ona@example.com\",\"password\":\"secret123\"}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.email").value("ona@example.com"))
			.andExpect(jsonPath("$.role").value("USER"))
			.andExpect(jsonPath("$.createdAt").isNotEmpty())
			.andExpect(jsonPath("$.password").doesNotExist());

		User saved = userRepository.findAll().stream()
			.filter(u -> u.getEmail().equals("ona@example.com"))
			.findFirst()
			.orElseThrow();
		assertThat(saved.getPassword()).isNotEqualTo("secret123");
		assertThat(passwordEncoder.matches("secret123", saved.getPassword())).isTrue();
	}

	@Test
	void getsUsers() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
		mvc.perform(get(URL + "/" + id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.email").value("jonas@example.com"))
			.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void updatesUser() throws Exception {
		mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON)
			.content("{\"email\":\"jonas.new@example.com\",\"password\":\"newpassword\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.email").value("jonas.new@example.com"));
		User updated = userRepository.findById(id).orElseThrow();
		assertThat(passwordEncoder.matches("newpassword", updated.getPassword())).isTrue();
	}

	@Test
	void savesUserFoodWithCalculatedCalories() {
		User user = userRepository.findById(id).orElseThrow();
		Food apple = saveApple();

		userFoodRepository.save(new UserFood(user, apple, LocalDate.now(), 150));

		UserFood saved = userFoodRepository.findByUserIdAndCreatedAt(id, LocalDate.now()).getFirst();
		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getWeight()).isEqualTo(150);
		assertThat(saved.getUserWeightToCaloriesRatio()).isEqualTo(0.52);
		assertThat(saved.getCalories()).isEqualTo(78); // 150 g x 0.52 kcal/g
	}

	@Test
	void savesSameFoodTwiceOnSameDay() {
		User user = userRepository.findById(id).orElseThrow();
		Food apple = saveApple();

		userFoodRepository.save(new UserFood(user, apple, LocalDate.now(), 150)); // breakfast
		userFoodRepository.save(new UserFood(user, apple, LocalDate.now(), 100)); // lunch

		assertThat(userFoodRepository.findByUserIdAndCreatedAt(id, LocalDate.now())).hasSize(2);
		assertThat(userFoodRepository.findByUserIdAndCreatedAt(id, LocalDate.now().minusDays(1))).isEmpty();
	}

	@Test
	void deletesUserAndTheirFoods() throws Exception {
		User user = userRepository.findById(id).orElseThrow();
		userFoodRepository.save(new UserFood(user, saveApple(), LocalDate.now(), 150));

		mvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());
		assertThat(userRepository.count()).isZero();
		assertThat(userFoodRepository.count()).isZero();
		assertThat(foodRepository.count()).isEqualTo(1);
	}

	private Food saveApple() {
		Food apple = new Food();
		apple.setName("Apple");
		apple.setSuggestedWeight(100);
		apple.setSuggestedCalories(52);
		return foodRepository.save(apple);
	}

	@Test
	void rejectsDuplicateEmail() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
			.content("{\"email\":\"jonas@example.com\",\"password\":\"password123\"}"))
			.andExpect(status().isConflict());
		assertThat(userRepository.count()).isEqualTo(1);
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "not json", "{\"email\":\"not-an-email\",\"password\":\"password123\"}",
			"{\"email\":\"\",\"password\":\"password123\"}", "{\"email\":\"a@example.com\",\"password\":\"short\"}",
			"{\"email\":\"a@example.com\"}", "{\"email\":\"a@example.com\",\"password\":\"password123\",\"role\":\"ADMIN\"}",
			"{\"id\":1,\"email\":\"a@example.com\",\"password\":\"password123\"}" })
	void rejectsInvalidData(String body) throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		assertThat(userRepository.count()).isEqualTo(1);
		assertThat(userRepository.findById(id).orElseThrow().getEmail()).isEqualTo("jonas@example.com");
	}

	@Test
	void rejectsUnknownOrInvalidId() throws Exception {
		mvc.perform(get(URL + "/999999")).andExpect(status().isNotFound());
		mvc.perform(delete(URL + "/999999")).andExpect(status().isNotFound());
		mvc.perform(get(URL + "/abc")).andExpect(status().isBadRequest());
		mvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON)
			.content("{\"email\":\"x@example.com\",\"password\":\"password123\"}"))
			.andExpect(status().isNotFound());
	}

}
