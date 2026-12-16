package lt.techin.kcalmeter.service;

import jakarta.transaction.Transactional;
import lt.techin.kcalmeter.dto.FoodRequest;
import lt.techin.kcalmeter.dto.FoodResponse;
import lt.techin.kcalmeter.exceptions.FoodConflictException;
import lt.techin.kcalmeter.exceptions.FoodNotFoundException;
import lt.techin.kcalmeter.model.Food;
import lt.techin.kcalmeter.repository.FoodRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FoodService {

    private final FoodRepository foodRepository;

    public FoodService (FoodRepository foodRepository){
        this.foodRepository = foodRepository;
    }

    @Transactional
    public FoodResponse foodCreate (FoodRequest request){
        return FoodResponse.from(foodRepository.save(request.toEntity()));
    }

    @Transactional
    public List<FoodResponse> foodAll (){
        return foodRepository.findAll().stream().map(FoodResponse::from).toList();
    }

    @Transactional
    public FoodResponse foodOne(Long id){
        return FoodResponse.from(findOrThrow(id));
    }

    @Transactional
    public FoodResponse foodPut (Long id, FoodRequest request){
        Food food = findOrThrow(id);
        request.applyTo(food);
        return FoodResponse.from(foodRepository.save(food));
    }

    @Transactional
    public void foodDestroy (Long id){
        foodRepository.delete(findOrThrow(id));
    }


    private Food findOrThrow(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new FoodNotFoundException("Looks like food doesn't exist :("));
    }
}
