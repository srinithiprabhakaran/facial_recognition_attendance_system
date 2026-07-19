package storage;

import java.time.LocalDateTime;

/**
 * Authentication log data model for storing authentication attempts
 */
public class AuthLog {
    private int id;
    private String userId;
    private LocalDateTime timestamp;
    private String result;
    private double confidence;
    private String ipAddress;
    private String details;
    
    public AuthLog() {
        this.timestamp = LocalDateTime.now();
    }
    
    public AuthLog(String userId, String result, double confidence) {
        this();
        this.userId = userId;
        this.result = result;
        this.confidence = confidence;
    }
    
    public AuthLog(String userId, String result, double confidence, String details) {
        this(userId, result, confidence);
        this.details = details;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    @Override
    public String toString() {
        return "AuthLog{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", timestamp=" + timestamp +
                ", result='" + result + '\'' +
                ", confidence=" + confidence +
                ", ipAddress='" + ipAddress + '\'' +
                ", details='" + details + '\'' +
                '}';
    }
}
