package storage;

import java.time.LocalDateTime;

/**
 * User data model for storing user information
 */
public class User {
    private int id;
    private String name;
    private String userId;
    private String templatePath;
    private byte[] faceData;
    private LocalDateTime createdAt;
    private LocalDateTime lastAccess;
    private boolean isActive;
    
    public User() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }
    
    public User(String name, String userId) {
        this();
        this.name = name;
        this.userId = userId;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getTemplatePath() {
        return templatePath;
    }
    
    public void setTemplatePath(String templatePath) {
        this.templatePath = templatePath;
    }
    
    public byte[] getFaceData() {
        return faceData;
    }
    
    public void setFaceData(byte[] faceData) {
        this.faceData = faceData;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastAccess() {
        return lastAccess;
    }
    
    public void setLastAccess(LocalDateTime lastAccess) {
        this.lastAccess = lastAccess;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", userId='" + userId + '\'' +
                ", templatePath='" + templatePath + '\'' +
                ", createdAt=" + createdAt +
                ", lastAccess=" + lastAccess +
                ", isActive=" + isActive +
                '}';
    }
}
