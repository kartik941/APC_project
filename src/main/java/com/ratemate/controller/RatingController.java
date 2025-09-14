package com.ratemate.controller;

import com.ratemate.model.Item;
import com.ratemate.model.User;
import com.ratemate.repository.ItemRepository;
import com.ratemate.repository.UserRepository;
import com.ratemate.repository.RatingRepository;
import com.ratemate.service.RatingService;
import com.ratemate.service.RecommendationService;

import java.io.Serializable;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class RatingController {
	private final RatingService ratingService;
	private final RecommendationService recommendationService;
	private final UserRepository userRepository;
	private final ItemRepository itemRepository;
	private final RatingRepository ratingRepository;

	public RatingController(RatingService ratingService, RecommendationService recommendationService, UserRepository userRepository, ItemRepository itemRepository, RatingRepository ratingRepository) {
		this.ratingService = ratingService;
		this.recommendationService = recommendationService;
		this.userRepository = userRepository;
		this.itemRepository = itemRepository;
		this.ratingRepository = ratingRepository;
	}

	@PostMapping("/ratings")
	public ResponseEntity<Void> rate(@RequestBody Map<String, Object> payload, Principal principal) {
		Long itemId = ((Number) payload.get("itemId")).longValue();
		int score = ((Number) payload.get("score")).intValue();
		ratingService.rateItem(principal.getName(), itemId, score);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/recommendations")
	public ResponseEntity<List<Item>> recommend(@RequestParam(defaultValue = "10") int limit, Principal principal) {
		User user = userRepository.findByUsername(principal.getName()).orElseThrow();
		List<Item> items = recommendationService.recommendForUser(user, limit);
		return ResponseEntity.ok(items);
	}

	@GetMapping("/public/items")
	public List<Item> listItems() {
		return itemRepository.findAll();
	}

	@GetMapping("/my/ratings")
	public List<Map<String, Object>> myRatings(Principal principal) {
		User user = userRepository.findByUsername(principal.getName()).orElseThrow();
		return ratingRepository.findAllByUser(user).stream()
				.map(r -> {
					HashMap<String, Object> m = new HashMap<>();
					m.put("itemId", r.getItem().getId());
					m.put("score", r.getScore());
					return m;
				})
				.collect(java.util.stream.Collectors.toList());
	}

}



