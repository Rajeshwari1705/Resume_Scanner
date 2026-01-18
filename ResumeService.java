package com.resume.resume_scanner.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.util.regex.*;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

@Service
public class ResumeService {
    public String readResume(File file) throws Exception {

        if (file.getName().endsWith(".pdf")) {
            PDDocument doc = PDDocument.load(file);
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc);
            doc.close();
            return text;
        }

        if (file.getName().endsWith(".docx")) {
            XWPFDocument document = new XWPFDocument(new FileInputStream(file));
            XWPFWordExtractor extractor = new XWPFWordExtractor(document);
            return extractor.getText();
        }

        return "";
    }

    public String extractEmail(String text) {
        Matcher m = Pattern.compile("\\S+@\\S+").matcher(text);
        return m.find() ? m.group() : "Not Found";
    }

    public String extractPhone(String text) {
        Matcher m = Pattern.compile("\\d{10}").matcher(text);
        return m.find() ? m.group() : "Not Found";
    }

    public double skillMatch(String text) {
        String[] skills = {"java", "spring", "sql", "html", "css", "js","c","c++"};
        int count = 0;

        for (String skill : skills) {
            if (text.toLowerCase().contains(skill)) {
                count++;
            }
        }
        return (count * 100.0) / skills.length;
    }
}
