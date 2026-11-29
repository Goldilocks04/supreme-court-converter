package pdf;

public class Cleaner{

    public static String cleanText(String text){
        String cleanedText = text.replaceAll("\\s+", " ").trim();
        return cleanedText;
    }
}
