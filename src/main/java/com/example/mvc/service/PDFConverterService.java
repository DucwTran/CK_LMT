package com.example.mvc.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PDFConverterService {

    /**
     * Convert PDF to DOCX - Basic Version
     * @param pdfPath Đường dẫn file PDF input
     * @param docxPath Đường dẫn file DOCX output
     * @return true nếu thành công
     */
    public boolean convertPDFToDocx(String pdfPath, String docxPath) {
        PDDocument pdfDocument = null;
        XWPFDocument docxDocument = null;
        FileOutputStream out = null;

        try {
            System.out.println("🔄 Starting conversion: " + pdfPath);
            
            // 1. Load PDF file
            pdfDocument = PDDocument.load(new File(pdfPath));
            System.out.println("✓ PDF loaded successfully. Pages: " + pdfDocument.getNumberOfPages());
            
            // 2. Extract text từ PDF
            PDFTextStripper stripper = new PDFTextStripper();
            String pdfText = stripper.getText(pdfDocument);
            System.out.println("✓ Text extracted. Length: " + pdfText.length() + " characters");
            
            // 3. Tạo DOCX document
            docxDocument = new XWPFDocument();
            
            // 4. Split text thành paragraphs
            String[] paragraphs = pdfText.split("\n\n");
            
            for (String paragraphText : paragraphs) {
                if (paragraphText.trim().isEmpty()) {
                    continue;
                }
                
                // Tạo paragraph trong DOCX
                XWPFParagraph paragraph = docxDocument.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setText(paragraphText.trim());
                run.setFontSize(11);
                run.setFontFamily("Calibri");
            }
            
            // 5. Lưu file DOCX
            out = new FileOutputStream(docxPath);
            docxDocument.write(out);
            
            System.out.println("✅ Converted successfully: " + docxPath);
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Conversion failed: " + e.getMessage());
            e.printStackTrace();
            return false;
            
        } finally {
            // Đóng resources
            try {
                if (pdfDocument != null) pdfDocument.close();
                if (docxDocument != null) docxDocument.close();
                if (out != null) out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Convert PDF to DOCX - Advanced Version
     * Giữ format tốt hơn, xử lý từng trang
     */
    public boolean convertPDFToDocxAdvanced(String pdfPath, String docxPath) {
        PDDocument pdfDocument = null;
        XWPFDocument docxDocument = null;
        FileOutputStream out = null;
        
        try {
            System.out.println("🔄 Starting advanced conversion: " + pdfPath);
            
            // Load PDF
            pdfDocument = PDDocument.load(new File(pdfPath));
            int totalPages = pdfDocument.getNumberOfPages();
            System.out.println("✓ PDF loaded. Total pages: " + totalPages);
            
            // Create DOCX
            docxDocument = new XWPFDocument();
            PDFTextStripper stripper = new PDFTextStripper();
            
            // Xử lý từng trang
            for (int page = 1; page <= totalPages; page++) {
                System.out.println("📄 Processing page " + page + "/" + totalPages);
                
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                
                String pageText = stripper.getText(pdfDocument);
                String[] lines = pageText.split("\n");
                
                for (String line : lines) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    
                    XWPFParagraph paragraph = docxDocument.createParagraph();
                    XWPFRun run = paragraph.createRun();
                    run.setText(line.trim());
                    
                    // Phát hiện heading (dòng ngắn viết hoa)
                    if (line.length() < 50 && line.equals(line.toUpperCase())) {
                        run.setBold(true);
                        run.setFontSize(14);
                    } else {
                        run.setFontSize(11);
                    }
                    
                    run.setFontFamily("Calibri");
                }
                
                // Thêm page break
                if (page < totalPages) {
                    docxDocument.createParagraph().createRun().addBreak();
                }
            }
            
            // Lưu file
            out = new FileOutputStream(docxPath);
            docxDocument.write(out);
            
            System.out.println("✅ Advanced conversion completed: " + docxPath);
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Advanced conversion failed: " + e.getMessage());
            e.printStackTrace();
            return false;
            
        } finally {
            try {
                if (pdfDocument != null) pdfDocument.close();
                if (docxDocument != null) docxDocument.close();
                if (out != null) out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}