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
@RequestMapping("/api/foods")
public class FoodController {

	private final FoodRepository foodRepository;

	public FoodController(FoodRepository foodRepository) {
		this.foodRepository = foodRepository;
	}

	@GetMapping
	public List<FoodResponse> getAll() {
		return foodRepository.findAll().stream().map(FoodResponse::from).toList();
	}

	@GetMapping("/{id}")
	public FoodResponse getOne(@PathVariable Long id) {
		return FoodResponse.from(findOrThrow(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FoodResponse create(@Valid @RequestBody FoodRequest request) {
		return FoodResponse.from(foodRepository.save(request.toEntity()));
	}

	@PutMapping("/{id}")
	public FoodResponse update(@PathVariable Long id, @Valid @RequestBody FoodRequest request) {
		Food food = findOrThrow(id);
		request.applyTo(food);
		return FoodResponse.from(foodRepository.save(food));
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
