package com.ratemate.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "ratings", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "item_id"}))
public class Rating {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "user_id")
	@JsonIgnore
	private User user;

	@ManyToOne(optional = false)
	@JoinColumn(name = "item_id")
	@JsonIgnore
	private Item item;

	@Column(nullable = false)
	private int score; // 1-5

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }
	public Item getItem() { return item; }
	public void setItem(Item item) { this.item = item; }
	public int getScore() { return score; }
	public void setScore(int score) { this.score = score; }
}

