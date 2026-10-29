package com.KAMKEAPP.model;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

@Entity
@Table(
    name = "notification",
    indexes = {
        @Index(name = "idx_notification_user_created", columnList = "user_id, created_at")
    }
)
public class Notification {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String role;
    private String type;
    private String title;
    
    @Column(name = "message", length = 1000)
    private String message;
    
    @Column(name = "data", columnDefinition = "TEXT")
    private String data;
    
    @Column(name = "read_flag")
    private boolean readFlag = false;
    
    @Column(name = "is_read")
    private boolean isRead = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Notification() {
    }

    public Notification(Long userId, String role, String title, String message) {
        this();
        this.userId = userId;
        this.role = role;
        this.title = title;
        this.message = message;
    }

    public Notification(Long userId, String type, String title, String body, String data) {
        this();
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = body;
        this.data = data;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRole() {
        return this.role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getBody() {
        return this.message;
    }

    public void setBody(String body) {
        this.message = body;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public boolean isRead() {
        return this.isRead || this.readFlag;
    }

    public void setRead(boolean read) {
        this.isRead = read;
        this.readFlag = read;
    }

    public boolean isReadFlag() {
        return this.readFlag || this.isRead;
    }

    public void setReadFlag(boolean readFlag) {
        this.readFlag = readFlag;
        this.isRead = readFlag;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    @PreUpdate
    private void syncReadStatus() {
        boolean status = this.isRead || this.readFlag;
        this.isRead = status;
        this.readFlag = status;
    }
}
