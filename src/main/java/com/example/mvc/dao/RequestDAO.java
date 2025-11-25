package com.example.mvc.dao;

import com.example.mvc.model.ConversionRequest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    /**
     * Tạo request mới - BẢN CẬP NHẬT với file_path
     */
    public int createRequest(ConversionRequest request) {
        String sql = "INSERT INTO requests (user_id, filename, file_path, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, request.getUserId());
            pstmt.setString(2, request.getFilename());
            pstmt.setString(3, request.getFilePath());  // ← THÊM file_path
            pstmt.setString(4, "PENDING");

            int rows = pstmt.executeUpdate();
            
            if (rows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        System.out.println("✅ Request created - ID: " + generatedId + ", File: " + request.getFilename());
                        return generatedId;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error creating request: " + e.getMessage());
            e.printStackTrace();
        }
        
        return -1;
    }

    /**
     * Update status của request
     */
    public void updateStatus(int requestId, String status) {
        String sql = "UPDATE requests SET status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, requestId);
            
            int rows = pstmt.executeUpdate();
            System.out.println("✅ Updated request #" + requestId + " status to: " + status);
            
        } catch (SQLException e) {
            System.err.println("❌ Error updating status: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Hoàn thành request - lưu result path
     */
    public void completeRequest(int requestId, String resultPath) {
        String sql = "UPDATE requests SET status = 'COMPLETED', result_path = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, resultPath);
            pstmt.setInt(2, requestId);
            
            int rows = pstmt.executeUpdate();
            System.out.println("✅ Request #" + requestId + " completed. Result: " + resultPath);
            
        } catch (SQLException e) {
            System.err.println("❌ Error completing request: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lấy tất cả requests của user - BẢN CẬP NHẬT với file_path
     */
    public List<ConversionRequest> getRequestsByUserId(int userId) {
        List<ConversionRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM requests WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ConversionRequest request = new ConversionRequest();
                    request.setId(rs.getInt("id"));
                    request.setUserId(rs.getInt("user_id"));
                    request.setFilename(rs.getString("filename"));
                    request.setFilePath(rs.getString("file_path"));  // ← ĐỌC file_path
                    request.setStatus(rs.getString("status"));
                    request.setResultPath(rs.getString("result_path"));
                    request.setCreatedAt(rs.getTimestamp("created_at"));
                    
                    list.add(request);
                }
            }
            
            System.out.println("✅ Found " + list.size() + " requests for user #" + userId);
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting requests: " + e.getMessage());
            e.printStackTrace();
        }
        
        return list;
    }
    
    /**
     * Lấy request theo ID
     */
    public ConversionRequest getRequestById(int requestId) {
        String sql = "SELECT * FROM requests WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, requestId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ConversionRequest request = new ConversionRequest();
                    request.setId(rs.getInt("id"));
                    request.setUserId(rs.getInt("user_id"));
                    request.setFilename(rs.getString("filename"));
                    request.setFilePath(rs.getString("file_path"));
                    request.setStatus(rs.getString("status"));
                    request.setResultPath(rs.getString("result_path"));
                    request.setCreatedAt(rs.getTimestamp("created_at"));
                    
                    return request;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting request by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
}