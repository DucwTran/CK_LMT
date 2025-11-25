package com.example.mvc.service;

import com.example.mvc.dao.RequestDAO;
import com.example.mvc.model.ConversionRequest;
import java.io.File;
import java.util.concurrent.BlockingQueue;

public class ConversionWorker implements Runnable {
    private BlockingQueue<ConversionRequest> queue;
    private RequestDAO requestDAO;
    private PDFConverterService converterService;

    public ConversionWorker(BlockingQueue<ConversionRequest> queue) {
        this.queue = queue;
        this.requestDAO = new RequestDAO();
        this.converterService = new PDFConverterService();
    }

    @Override
    public void run() {
        System.out.println("🚀 ConversionWorker started!");
        while (true) {
            try {
                ConversionRequest request = queue.take();
                processRequest(request);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("⚠️ Worker interrupted");
                break;
            }
        }
    }

    private void processRequest(ConversionRequest request) {
        System.out.println("📝 Processing request ID: " + request.getId());
        System.out.println("   Filename: " + request.getFilename());
        System.out.println("   User ID: " + request.getUserId());

        // Update status to PROCESSING
        requestDAO.updateStatus(request.getId(), "PROCESSING");

        try {
            // ===== SỬA LỖI: Dùng getFilePath() thay vì getResultPath() =====
            String pdfPath = request.getFilePath();  // ← ĐÃ SỬA
            System.out.println("   PDF Path: " + pdfPath);
            
            // Kiểm tra file path không null
            if (pdfPath == null || pdfPath.isEmpty()) {
                throw new Exception("PDF file path is null or empty!");
            }
            
            // Kiểm tra file tồn tại
            File pdfFile = new File(pdfPath);
            if (!pdfFile.exists()) {
                throw new Exception("PDF file not found: " + pdfPath);
            }
            
            System.out.println("✓ PDF file exists - Size: " + pdfFile.length() + " bytes");
            
            // Tạo output filename (unique để tránh trùng)
            long timestamp = System.currentTimeMillis();
            String baseFilename = request.getFilename().replace(".pdf", "");
            String outputFileName = timestamp + "_" + baseFilename + ".docx";
            
            // Lấy output directory
            String outputDir = getOutputDirectory();
            String outputPath = outputDir + File.separator + outputFileName;
            
            System.out.println("   Output Path: " + outputPath);
            
            // ===== CONVERT THỰC SỰ =====
            System.out.println("🔄 Starting PDF to DOCX conversion...");
            boolean success = converterService.convertPDFToDocxAdvanced(pdfPath, outputPath);
            
            if (success) {
                // Kiểm tra file output đã được tạo
                File outputFile = new File(outputPath);
                if (outputFile.exists()) {
                    System.out.println("✓ Output file created - Size: " + outputFile.length() + " bytes");
                    
                    // Lưu kết quả vào DB (chỉ lưu tên file, không lưu full path)
                    requestDAO.completeRequest(request.getId(), outputFileName);
                    System.out.println("✅ Request ID " + request.getId() + " completed successfully!");
                } else {
                    throw new Exception("Output file was not created");
                }
            } else {
                requestDAO.updateStatus(request.getId(), "FAILED");
                System.out.println("❌ Request ID " + request.getId() + " conversion failed!");
            }

        } catch (Exception e) {
            System.err.println("❌ Error processing request ID " + request.getId());
            System.err.println("   Error message: " + e.getMessage());
            e.printStackTrace();
            requestDAO.updateStatus(request.getId(), "FAILED");
        }
    }
    
    /**
     * Lấy thư mục output, tự động tạo nếu chưa có
     */
    private String getOutputDirectory() {
        // Option 1: Sử dụng thư mục trong webapp (dễ access)
        String catalinaBase = System.getProperty("catalina.base");
        String outputDir;
        
        if (catalinaBase != null) {
            // Tomcat environment - lưu trong webapp
            // Lấy tên ứng dụng từ context path hoặc hardcode
            outputDir = catalinaBase + File.separator + "webapps" 
                      + File.separator + "abcc"  // ← THAY TÊN APP CỦA BẠN
                      + File.separator + "outputs";
        } else {
            // Development environment hoặc không phải Tomcat
            // Fallback: dùng user home directory
            outputDir = System.getProperty("user.home") 
                      + File.separator + "pdf-converter" 
                      + File.separator + "outputs";
        }
        
        // Tạo thư mục nếu chưa tồn tại
        File dir = new File(outputDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("📁 Output directory created: " + outputDir);
            } else {
                System.err.println("⚠️ Failed to create output directory: " + outputDir);
            }
        }
        
        return outputDir;
    }
}