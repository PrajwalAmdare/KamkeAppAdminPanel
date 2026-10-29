package com.KAMKEAPP.model;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "notification_campaigns")
public class PushNotificationCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    private String imageUrl;

    private String deepLink;

    @Column(nullable = false)
    private String targetAudience;

    private String targetValue;

    private LocalDateTime sentTime;

    private LocalDateTime scheduledTime;

    private int deliveredCount = 0;

    @Column(nullable = false)
    private String status = "DELIVERED";

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public PushNotificationCampaign() {
    }

    public PushNotificationCampaign(String title, String message, String imageUrl, String deepLink,
                                  String targetAudience, String targetValue, LocalDateTime sentTime,
                                  LocalDateTime scheduledTime, int deliveredCount, String status) {
        this.title = title;
        this.message = message;
        this.imageUrl = imageUrl;
        this.deepLink = deepLink;
        this.targetAudience = targetAudience;
        this.targetValue = targetValue;
        this.sentTime = sentTime;
        this.scheduledTime = scheduledTime;
        this.deliveredCount = deliveredCount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDeepLink() {
        return deepLink;
    }

    public void setDeepLink(String deepLink) {
        this.deepLink = deepLink;
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public String getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(String targetValue) {
        this.targetValue = targetValue;
    }

    public LocalDateTime getSentTime() {
        return sentTime;
    }

    public void setSentTime(LocalDateTime sentTime) {
        this.sentTime = sentTime;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public int getDeliveredCount() {
        return deliveredCount;
    }

    public void setDeliveredCount(int deliveredCount) {
        this.deliveredCount = deliveredCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getAudience() {
        return targetAudience;
    }

    public void setAudience(String audience) {
        this.targetAudience = audience;
    }

    public LocalDateTime getSentAt() {
        return sentTime;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentTime = sentAt;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledTime;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledTime = scheduledAt;
    }
}
