package lt.techin.kcalmeter.controller;

import java.util.List;

import jakarta.validation.Valid;
import lt.techin.kcalmeter.dto.FoodRequest;
import lt.techin.kcalmeter.dto.FoodResponse;
import lt.techin.kcalmeter.service.FoodService;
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

@RestController
@RequestMapping("/api/foods")
public class FoodController {

	private final FoodService foodService;

	public FoodController(FoodService foodService) {
		this.foodService = foodService;
	}

	@GetMapping
	public List<FoodResponse> getAll() {
		return foodService.foodAll();
	}

	@GetMapping("/{id}")
	public FoodResponse getOne(@PathVariable Long id) {
		return foodService.foodOne(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FoodResponse create(@Valid @RequestBody FoodRequest request) {
		return foodService.foodCreate(request);
	}

	@PutMapping("/{id}")
	public FoodResponse update(@PathVariable Long id, @Valid @RequestBody FoodRequest request) {
		return foodService.foodPut(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		foodService.foodDestroy(id);
	}
}
