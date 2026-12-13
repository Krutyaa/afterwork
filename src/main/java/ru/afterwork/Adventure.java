package ru.afterwork;

import jakarta.persistence.*;

@Entity
public class Adventure {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 700) private String description;
    private String category;
    private int minutes;
    private boolean completed;

    protected Adventure() {}
    public Adventure(String title, String description, String category, int minutes) {
        this.title = title; this.description = description; this.category = category; this.minutes = minutes;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public int getMinutes() { return minutes; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
