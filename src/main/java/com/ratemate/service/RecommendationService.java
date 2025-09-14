package com.ratemate.service;

import com.ratemate.model.Item;
import com.ratemate.model.Rating;
import com.ratemate.model.User;
import com.ratemate.repository.ItemRepository;
import com.ratemate.repository.RatingRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecommendationService {
	private final RatingRepository ratingRepository;
	private final ItemRepository itemRepository;

	public RecommendationService(RatingRepository ratingRepository, ItemRepository itemRepository) {
		this.ratingRepository = ratingRepository;
		this.itemRepository = itemRepository;
	}

	@Transactional(readOnly = true)
	public List<Item> recommendForUser(User user, int limit) {
		Set<Long> ratedItemIds = ratingRepository.findAllByUser(user)
			.stream().map(r -> r.getItem().getId()).collect(Collectors.toSet());

		return itemRepository.findAll().stream()
			.filter(i -> !ratedItemIds.contains(i.getId()))
			.sorted(Comparator.comparingDouble(this::averageScoreForItem).reversed())
			.limit(limit)
			.collect(Collectors.toList());
	}

	private double averageScoreForItem(Item item) {
		List<Rating> ratings = ratingRepository.findAllByItem(item);
		if (ratings.isEmpty()) return 0.0;
		return ratings.stream().mapToInt(Rating::getScore).average().orElse(0.0);
	}
}

