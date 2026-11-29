package com.owen.scotus_cleaner.pdf;

public class Cleaner{

    public static String cleanText(String text){
        String cleanedText = text.replaceAll("(?m)\\h+$", "").trim(); //clean of trailing spaces
        cleanedText = cleanedText.replaceAll("(?m)^\\h+", ""); //clean of leading spaces (like indents)
        return cleanedText;
    }
}
