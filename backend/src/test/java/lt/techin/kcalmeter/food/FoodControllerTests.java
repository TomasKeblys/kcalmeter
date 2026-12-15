package lt.techin.kcalmeter.food;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.repository.FoodRepository;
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

	private Long id;

	@BeforeEach
	void setUp() {
		repository.deleteAll();
		Food apple = new Food();
		apple.setName("Apple");
		apple.setCalories(52L);
		apple.setWeight(100L);
		id = repository.save(apple).getId();
	}

	@Test
	void createsFood() throws Exception {
		mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Bread\",\"calories\":265,\"weight\":100}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber());
		assertThat(repository.count()).isEqualTo(2);
	}

	@Test
	void updatesFood() throws Exception {
		mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\":\"Pear\",\"calories\":57,\"weight\":120}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.name").value("Pear"));
		assertThat(repository.findById(id).orElseThrow().getName()).isEqualTo("Pear");
	}

	@Test
	void getsFood() throws Exception {
		mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
		mvc.perform(get(URL + "/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Apple"));
	}

	@Test
	void deletesFood() throws Exception {
		mvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent());
		assertThat(repository.count()).isZero();
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "not json", "{\"name\":\"X\",\"calories\":\"abc\",\"weight\":1}",
			"{\"name\":\"X\",\"calories\":\"5\",\"weight\":1}", "{\"name\":\"X\",\"calories\":1.5,\"weight\":1}",
			"{\"name\":\"X\",\"calories\":-1,\"weight\":1}", "{\"name\":\"X\",\"calories\":1,\"weight\":1,\"foo\":1}",
			"{\"id\":1,\"name\":\"X\",\"calories\":1,\"weight\":1}" })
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
			.content("{\"name\":\"X\",\"calories\":1,\"weight\":1}"))
			.andExpect(status().isNotFound());
		assertThat(repository.count()).isEqualTo(1);
	}

}
