package com.portfolio.resume.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class ResumeTextExtractor {
    public String extract(MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (name.endsWith(".pdf")) {
            try (var document = Loader.loadPDF(file.getBytes())) {
                return new PDFTextStripper().getText(document);
            }
        }
        if (name.endsWith(".docx")) {
            try (var document = new XWPFDocument(file.getInputStream())) {
                StringBuilder text = new StringBuilder();
                document.getParagraphs().forEach(p -> text.append(p.getText()).append("\n"));
                document.getTables().forEach(t -> t.getRows().forEach(r ->
                    r.getTableCells().forEach(c -> text.append(c.getText()).append(" "))));
                return text.toString();
            }
        }
        throw new IllegalArgumentException("Please upload a PDF or DOCX file.");
    }
}
