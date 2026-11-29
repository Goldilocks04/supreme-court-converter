package com.owen.scotus_cleaner.pdf;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;


public class PDFExtractor {

    private PDDocument document;

    public PDFExtractor(File file) {
        try{
            document = Loader.loadPDF(file);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public PDDocument getDocument() {
        return document;
    }

    public String getText() throws Exception {
        PDFTextStripper pdfStripper = new PDFTextStripper();
        pdfStripper.setSortByPosition(true);
        String text = pdfStripper.getText(document);
        return text;
    }
}
