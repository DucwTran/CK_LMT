package com.example.mvc.controller;

import com.example.mvc.dao.RequestDAO;
import com.example.mvc.model.ConversionRequest;
import com.example.mvc.model.User;
import com.example.mvc.service.QueueManager;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,  // 2MB
    maxFileSize = 1024 * 1024 * 10,       // 10MB
    maxRequestSize = 1024 * 1024 * 50     // 50MB
)
public class UploadServlet extends HttpServlet {
    private RequestDAO requestDAO;
    private static final String UPLOAD_DIRECTORY = "uploads";

    @Override
    public void init() {
        requestDAO = new RequestDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Kiểm tra session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        
        try {
            // 2. Lấy file từ request
            Part filePart = request.getPart("file");
            
            if (filePart == null || filePart.getSize() == 0) {
                request.setAttribute("error", "Please select a file.");
                request.getRequestDispatcher("upload.jsp").forward(request, response);
                return;
            }
            
            // 3. Lấy tên file
            String fileName = Paths.get(filePart.getSubmittedFileName())
                                  .getFileName()
                                  .toString();

            // 4. Validate file extension
            if (!fileName.toLowerCase().endsWith(".pdf")) {
                request.setAttribute("error", "Only PDF files are allowed.");
                request.getRequestDispatcher("upload.jsp").forward(request, response);
                return;
            }

            // 5. Tạo thư mục uploads nếu chưa có
            String uploadPath = getUploadPath();
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                System.out.println("📁 Upload directory created: " + uploadPath + " - " + created);
            }

            // 6. Tạo tên file unique (tránh trùng lặp)
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            String filePath = uploadPath + File.separator + uniqueFileName;

            // 7. Lưu file vào disk
            filePart.write(filePath);
            System.out.println("✅ File saved to: " + filePath);
            
            // 8. Kiểm tra file đã lưu thành công chưa
            File savedFile = new File(filePath);
            if (!savedFile.exists()) {
                throw new IOException("File was not saved successfully");
            }
            
            System.out.println("✅ File verified - Size: " + savedFile.length() + " bytes");

            // 9. Tạo ConversionRequest object
            ConversionRequest convRequest = new ConversionRequest();
            convRequest.setUserId(user.getId());
            convRequest.setFilename(fileName);          // Tên gốc
            convRequest.setFilePath(filePath);          // ← Đường dẫn đầy đủ
            convRequest.setStatus("PENDING");

            // 10. Lưu vào database
            int requestId = requestDAO.createRequest(convRequest);
            
            if (requestId != -1) {
                convRequest.setId(requestId);
                
                // 11. Thêm vào queue để worker xử lý
                QueueManager.getInstance().addRequest(convRequest);
                
                System.out.println("✅ Request #" + requestId + " added to queue");
                System.out.println("   User: " + user.getUsername());
                System.out.println("   File: " + fileName);
                System.out.println("   Path: " + filePath);
                
                // 12. Redirect về dashboard
                response.sendRedirect("dashboard?uploaded=true");
                
            } else {
                // Nếu lưu DB thất bại, xóa file đã upload
                savedFile.delete();
                request.setAttribute("error", "Failed to create request.");
                request.getRequestDispatcher("upload.jsp").forward(request, response);
            }

        } catch (Exception e) {
            System.err.println("❌ Upload error: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "Upload failed: " + e.getMessage());
            request.getRequestDispatcher("upload.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        request.getRequestDispatcher("upload.jsp").forward(request, response);
    }

    /**
     * Lấy đường dẫn thư mục upload
     * @return Đường dẫn tuyệt đối đến thư mục uploads
     */
    private String getUploadPath() {
        // Option 1: Lưu trong thư mục webapp (dễ access qua web)
        String webappPath = getServletContext().getRealPath("/");
        String uploadPath = webappPath + UPLOAD_DIRECTORY;
        
        // Option 2: Lưu ngoài webapp (an toàn hơn cho production)
        // String uploadPath = System.getProperty("user.home") + 
        //                     File.separator + "pdf-converter" + 
        //                     File.separator + "uploads";
        
        System.out.println("📂 Upload path: " + uploadPath);
        return uploadPath;
    }
}