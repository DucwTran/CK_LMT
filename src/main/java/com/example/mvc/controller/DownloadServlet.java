package com.example.mvc.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Kiểm tra authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        // 2. Lấy tên file từ parameter
        String fileName = request.getParameter("file");
        
        if (fileName == null || fileName.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "File parameter is missing");
            return;
        }

        System.out.println("📥 Download request for file: " + fileName);

        // 3. Tạo đường dẫn đầy đủ đến file
        String outputDir = getOutputDirectory();
        String filePath = outputDir + File.separator + fileName;
        
        System.out.println("   Full path: " + filePath);

        // 4. Kiểm tra file tồn tại
        File downloadFile = new File(filePath);
        
        if (!downloadFile.exists() || !downloadFile.isFile()) {
            System.err.println("❌ File not found: " + filePath);
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found: " + fileName);
            return;
        }

        System.out.println("✓ File found - Size: " + downloadFile.length() + " bytes");

        // 5. Set response headers
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setContentLength((int) downloadFile.length());
        
        // Set header để trình duyệt download file thay vì mở
        String headerKey = "Content-Disposition";
        String headerValue = String.format("attachment; filename=\"%s\"", fileName);
        response.setHeader(headerKey, headerValue);

        System.out.println("✓ Response headers set");

        // 6. Đọc file và ghi vào response output stream
        try (FileInputStream inputStream = new FileInputStream(downloadFile);
             OutputStream outputStream = response.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            long totalBytesRead = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                totalBytesRead += bytesRead;
            }

            outputStream.flush();
            System.out.println("✅ File downloaded successfully - Total bytes: " + totalBytesRead);

        } catch (IOException e) {
            System.err.println("❌ Error during file download: " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                             "Error downloading file: " + e.getMessage());
        }
    }

    /**
     * Lấy thư mục output - PHẢI GIỐNG VỚI ConversionWorker
     */
    private String getOutputDirectory() {
        String catalinaBase = System.getProperty("catalina.base");
        String outputDir;
        
        if (catalinaBase != null) {
            // Tomcat environment
            outputDir = catalinaBase + File.separator + "webapps" 
                      + File.separator + "abcc"  // ← TÊN APP PHẢI GIỐNG ConversionWorker
                      + File.separator + "outputs";
        } else {
            // Development fallback
            outputDir = System.getProperty("user.home") 
                      + File.separator + "pdf-converter" 
                      + File.separator + "outputs";
        }
        
        System.out.println("📂 Output directory: " + outputDir);
        return outputDir;
    }
}