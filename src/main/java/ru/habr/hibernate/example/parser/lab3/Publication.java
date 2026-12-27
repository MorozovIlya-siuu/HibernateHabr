package ru.habr.hibernate.example.parser.lab3;

import java.time.LocalDateTime;
import java.util.List;

public class Publication {
    private String title;
    private String author;
    private LocalDateTime publishedAt;
    private Integer readTimeMinutes;
    private Integer views;
    private String previewText;
    private String imageUrl;
    private String url;
    private List<String> hubs;

    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public Integer getReadTimeMinutes() { return readTimeMinutes; }
    public void setReadTimeMinutes(Integer readTimeMinutes) { this.readTimeMinutes = readTimeMinutes; }

    public Integer getViews() { return views; }
    public void setViews(Integer views) { this.views = views; }

    public String getPreviewText() { return previewText; }
    public void setPreviewText(String previewText) { this.previewText = previewText; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public List<String> getHubs() { return hubs; }
    public void setHubs(List<String> hubs) { this.hubs = hubs; }
}