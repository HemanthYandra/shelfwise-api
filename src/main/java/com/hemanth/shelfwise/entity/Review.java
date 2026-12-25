package com.hemanth.shelfwise.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(name = "uq_reviews_user_book", columnNames = { "user_id",
        "book_id" }))
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private int rating;

    @Column(name = "raw_notes", columnDefinition = "TEXT")
    private String rawNotes;

    @Column(name = "polished_review", columnDefinition = "TEXT")
    private String polishedReview;

    @Column(length = 255)
    private String tagline;

    @Column(name = "has_spoilers", nullable = false)
    private boolean hasSpoilers = false;

    @ElementCollection
    @CollectionTable(name = "review_mood_tags", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "tag", length = 50, nullable = false)
    private Set<String> moodTags = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Review() {
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getRawNotes() {
        return rawNotes;
    }

    public void setRawNotes(String rawNotes) {
        this.rawNotes = rawNotes;
    }

    public String getPolishedReview() {
        return polishedReview;
    }

    public void setPolishedReview(String polishedReview) {
        this.polishedReview = polishedReview;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public boolean isHasSpoilers() {
        return hasSpoilers;
    }

    public void setHasSpoilers(boolean hasSpoilers) {
        this.hasSpoilers = hasSpoilers;
    }

    public Set<String> getMoodTags() {
        return moodTags;
    }

    public void setMoodTags(Set<String> moodTags) {
        this.moodTags = moodTags;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}