package lt.techin.kcalmeter.food;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.repository.FoodRepository;
import lt.techin.kcalmeter.repository.UserFoodRepository;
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
class FoodControllerTests {

	private static final String URL = "/api/foods";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private FoodRepository repository;

	@Autowired
	private UserFoodRepository userFoodRepository;

	private Long id;

	@BeforeEach
	void setUp() {
		userFoodRepository.deleteAll(); // rows here point to foods, so they go first
		repository.deleteAll();
		Food apple = new Food();
		apple.setName("Apple");
		apple.setSuggestedWeight(100);
		apple.setSuggestedCalories(52);
		id = repository.save(apple).getId();
	}

	@Test
	void createsFoodAndCalculatesRatio() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Bread\",\"suggestedWeight\":50,\"suggestedCalories\":130}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.suggestedWeight").value(50))
			.andExpect(jsonPath("$.suggestedCalories").value(130))
			.andExpect(jsonPath("$.weightToCaloriesRatio").value(2.6))
			.andExpect(jsonPath("$.createdAt").value(LocalDate.now().toString()));
		assertThat(repository.count()).isEqualTo(2);
	}

	@Test
	void acceptsValuesAtTheLimits() throws Exception {
		// SCRUM-28: the largest allowed values still pass
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Big pot of soup\",\"suggestedWeight\":5000,\"suggestedCalories\":10000}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.weightToCaloriesRatio").value(2.0));
	}

	@Test
	void updatesFoodAndRecalculatesRatio() throws Exception {
		mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Pear\",\"suggestedWeight\":200,\"suggestedCalories\":114}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.name").value("Pear"))
			.andExpect(jsonPath("$.weightToCaloriesRatio").value(0.57));
		assertThat(repository.findById(id).orElseThrow().getName()).isEqualTo("Pear");
	}

	@Test
	void getsFood() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
		mvc.perform(get(URL + "/" + id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Apple"))
			.andExpect(jsonPath("$.weightToCaloriesRatio").value(0.52));
	}

	@Test
	void deletesFood() throws Exception {
		mvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());
		assertThat(repository.count()).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "not json",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":\"abc\"}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":\"5\"}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":1.5}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":-1}",
			"{\"name\":\"X\",\"suggestedWeight\":0,\"suggestedCalories\":10}",
			// SCRUM-28: upper limits
			"{\"name\":\"X\",\"suggestedWeight\":5001,\"suggestedCalories\":10}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":10001}",
			"{\"name\":\"X\",\"suggestedWeight\":100}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":1,\"foo\":1}",
			"{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":1,\"weightToCaloriesRatio\":9.9}",
			"{\"id\":1,\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":1}" })
	void rejectsInvalidData(String body) throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isBadRequest());
		assertThat(repository.findById(id).orElseThrow().getName()).isEqualTo("Apple");
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void rejectsUnknownOrInvalidId() throws Exception {
		mvc.perform(get(URL + "/999999")).andExpect(status().isNotFound());
		mvc.perform(delete(URL + "/999999")).andExpect(status().isNotFound());
		mvc.perform(get(URL + "/abc")).andExpect(status().isBadRequest());
		mvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"X\",\"suggestedWeight\":100,\"suggestedCalories\":1}"))
			.andExpect(status().isNotFound());
		assertThat(repository.count()).isEqualTo(1);
	}

}
