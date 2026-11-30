package com.owen.scotus_cleaner.pipeline;
import com.owen.scotus_cleaner.rules.Rules;
import java.util.List;

public class CleaningPipeline {

    // Expects text that has already been normalized (see pdf.Cleaner).
    public static String clean(String text, List<Rules> rulesApplied){
        String result = text;
        for (var rule : rulesApplied){
            result = rule.apply(result);
        }
        return result;
    }
}
