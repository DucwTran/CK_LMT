package com.example.mvc.model;

import java.sql.Timestamp;

public class ConversionRequest {
    private int id;
    private int userId;
    private String filename;
    private String filePath;      // ← THÊM FIELD NÀY
    private String status;        // PENDING, PROCESSING, COMPLETED, FAILED
    private String resultPath;
    private Timestamp createdAt;

    // Constructor mặc định
    public ConversionRequest() {}

    // Constructor đầy đủ (cũ - giữ lại để tương thích)
    public ConversionRequest(int id, int userId, String filename, String status, String resultPath, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.filename = filename;
        this.status = status;
        this.resultPath = resultPath;
        this.createdAt = createdAt;
    }

    // Constructor mới với filePath
    public ConversionRequest(int id, int userId, String filename, String filePath, String status, String resultPath, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.filename = filename;
        this.filePath = filePath;
        this.status = status;
        this.resultPath = resultPath;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }

    public int getUserId() { 
        return userId; 
    }
    
    public void setUserId(int userId) { 
        this.userId = userId; 
    }

    public String getFilename() { 
        return filename; 
    }
    
    public void setFilename(String filename) { 
        this.filename = filename; 
    }

    // ← THÊM GETTER/SETTER CHO FILE PATH
    public String getFilePath() { 
        return filePath; 
    }
    
    public void setFilePath(String filePath) { 
        this.filePath = filePath; 
    }

    public String getStatus() { 
        return status; 
    }
    
    public void setStatus(String status) { 
        this.status = status; 
    }

    public String getResultPath() { 
        return resultPath; 
    }
    
    public void setResultPath(String resultPath) { 
        this.resultPath = resultPath; 
    }

    public Timestamp getCreatedAt() { 
        return createdAt; 
    }
    
    public void setCreatedAt(Timestamp createdAt) { 
        this.createdAt = createdAt; 
    }

    @Override
    public String toString() {
        return "ConversionRequest{" +
                "id=" + id +
                ", userId=" + userId +
                ", filename='" + filename + '\'' +
                ", filePath='" + filePath + '\'' +
                ", status='" + status + '\'' +
                ", resultPath='" + resultPath + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}