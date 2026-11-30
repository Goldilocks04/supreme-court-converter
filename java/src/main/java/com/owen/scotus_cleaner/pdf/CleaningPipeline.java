package com.owen.scotus_cleaner.pdf;
import com.owen.scotus_cleaner.rules.Rules;
import java.util.List;

public class CleaningPipeline {

    public static String clean(String uncleanedText, List<Rules> rulesApplied){
        String cleanedText = Cleaner.cleanText(uncleanedText);
        for (var rule : rulesApplied){
            cleanedText = rule.apply(cleanedText);
        }
        return cleanedText;
    }
}
