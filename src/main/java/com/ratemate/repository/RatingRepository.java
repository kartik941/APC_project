package com.ratemate.repository;

import com.ratemate.model.Item;
import com.ratemate.model.Rating;
import com.ratemate.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {
	Optional<Rating> findByUserAndItem(User user, Item item);
	List<Rating> findAllByUser(User user);
	List<Rating> findAllByItem(Item item);

	@Query("select r.item.id as itemId, avg(r.score) as avgScore from Rating r group by r.item.id order by avgScore desc")
	List<Object[]> findItemsByAverageScoreDesc();

	@Query("select r.item as item, avg(r.score) as avgScore from Rating r where r.user <> :user group by r.item order by avgScore desc")
	List<Object[]> findGlobalRecommendationsExcludingUser(@Param("user") User user);
}

