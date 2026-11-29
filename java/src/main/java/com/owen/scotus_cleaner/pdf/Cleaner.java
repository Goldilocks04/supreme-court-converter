package com.owen.scotus_cleaner.pdf;

public class Cleaner{

    public static String cleanText(String text){
        String cleanedText = text.replaceAll("(?m)\\h+$", "").trim();
        cleanedText = cleanedText.replaceAll("(?m)^\\h+", "").trim();
        return cleanedText;
    }
}
