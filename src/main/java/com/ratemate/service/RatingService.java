package com.ratemate.service;

import com.ratemate.model.Item;
import com.ratemate.model.Rating;
import com.ratemate.model.User;
import com.ratemate.repository.ItemRepository;
import com.ratemate.repository.RatingRepository;
import com.ratemate.repository.UserRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RatingService {
	private final RatingRepository ratingRepository;
	private final UserRepository userRepository;
	private final ItemRepository itemRepository;

	public RatingService(RatingRepository ratingRepository, UserRepository userRepository, ItemRepository itemRepository) {
		this.ratingRepository = ratingRepository;
		this.userRepository = userRepository;
		this.itemRepository = itemRepository;
	}

	@Transactional
	public Rating rateItem(String username, Long itemId, int score) {
		if (score < 1 || score > 5) throw new IllegalArgumentException("Score must be 1-5");
		User user = userRepository.findByUsername(username).orElseThrow(() -> new NoSuchElementException("User not found"));
		Item item = itemRepository.findById(itemId).orElseThrow(() -> new NoSuchElementException("Item not found"));
		Rating rating = ratingRepository.findByUserAndItem(user, item).orElseGet(() -> {
			Rating r = new Rating();
			r.setUser(user);
			r.setItem(item);
			return r;
		});
		rating.setScore(score);
		return ratingRepository.save(rating);
	}
}

