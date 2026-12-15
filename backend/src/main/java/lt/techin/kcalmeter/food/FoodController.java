package lt.techin.kcalmeter.food;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/user/food")
public class FoodController {

	private final FoodRepository foodRepository;

	public FoodController(FoodRepository foodRepository) {
		this.foodRepository = foodRepository;
	}

	@GetMapping
	public List<Food> getAll() {
		return foodRepository.findAll();
	}

	@GetMapping("/{id}")
	public Food getOne(@PathVariable Long id) {
		return findOrThrow(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Food create(@Valid @RequestBody Food food) {
		food.setId(null); // the database generates the id
		return foodRepository.save(food);
	}

	@PutMapping
	public Food update(@Valid @RequestBody Food food) {
		if (food.getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id is required");
		}
		findOrThrow(food.getId());
		return foodRepository.save(food);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		foodRepository.delete(findOrThrow(id));
	}

	private Food findOrThrow(Long id) {
		return foodRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food not found"));
	}

}
