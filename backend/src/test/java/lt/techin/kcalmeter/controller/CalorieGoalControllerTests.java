package lt.techin.kcalmeter.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import lt.techin.kcalmeter.model.User;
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

/** SCRUM-25: GET and PUT /api/users/{id}/goal */
@SpringBootTest
@AutoConfigureMockMvc
class CalorieGoalControllerTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserFoodRepository userFoodRepository;

	private Long userId;

	@BeforeEach
	void setUp() {
		userFoodRepository.deleteAll();
		userRepository.deleteAll();
		User user = new User();
		user.setEmail("jonas@example.com");
		user.setPassword("hash");
		userId = userRepository.save(user).getId();
	}

	private String url(Long id) {
		return "/api/users/" + id + "/goal";
	}

	@Test
	void goalIsEmptyUntilSet() throws Exception {
		mvc.perform(get(url(userId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.userId").value(userId))
			.andExpect(jsonPath("$.dailyCalorieGoal").isEmpty());
	}

	@Test
	void setsAndReadsGoal() throws Exception {
		mvc.perform(put(url(userId)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyCalorieGoal\":2200}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.dailyCalorieGoal").value(2200));

		mvc.perform(get(url(userId))).andExpect(status().isOk()).andExpect(jsonPath("$.dailyCalorieGoal").value(2200));
		assertThat(userRepository.findById(userId).orElseThrow().getDailyCalorieGoal()).isEqualTo(2200);
	}

	@Test
	void changesGoal() throws Exception {
		mvc.perform(put(url(userId)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyCalorieGoal\":2200}"))
			.andExpect(status().isOk());
		mvc.perform(put(url(userId)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyCalorieGoal\":1800}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.dailyCalorieGoal").value(1800));
	}

	@ParameterizedTest
	@ValueSource(ints = { 1200, 3500 })
	void acceptsSliderLimits(int goal) throws Exception {
		mvc.perform(put(url(userId)).contentType(MediaType.APPLICATION_JSON)
			.content("{\"dailyCalorieGoal\":" + goal + "}")).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "not json", "{\"dailyCalorieGoal\":null}", "{\"dailyCalorieGoal\":1150}",
			"{\"dailyCalorieGoal\":3550}", "{\"dailyCalorieGoal\":2234}", "{\"dailyCalorieGoal\":-100}",
			"{\"dailyCalorieGoal\":2200.5}", "{\"dailyCalorieGoal\":\"2200\"}",
			"{\"dailyCalorieGoal\":2200,\"userId\":5}" })
	void rejectsInvalidGoal(String body) throws Exception {
		mvc.perform(put(url(userId)).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		assertThat(userRepository.findById(userId).orElseThrow().getDailyCalorieGoal()).isNull();
	}

	@Test
	void rejectsUnknownUser() throws Exception {
		mvc.perform(get(url(999999L))).andExpect(status().isNotFound());
		mvc.perform(put(url(999999L)).contentType(MediaType.APPLICATION_JSON).content("{\"dailyCalorieGoal\":2200}"))
			.andExpect(status().isNotFound());
	}

}
