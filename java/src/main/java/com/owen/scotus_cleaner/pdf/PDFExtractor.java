package com.owen.scotus_cleaner.pdf;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;


public class PDFExtractor {

    public static String getText(File file) throws Exception {
        try(PDDocument doc = Loader.loadPDF(file)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            pdfStripper.setSortByPosition(true);
            String text = pdfStripper.getText(doc);
            return text;
        }catch (Exception e){
            throw new Exception("Error extracting text from PDF: " + e.getMessage(), e);
        }
    }
}
