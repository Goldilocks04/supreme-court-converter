package com.owen.scotus_cleaner.rules;
import java.util.regex.Pattern;

public class RegexRule implements Rules {
    private final String name;
    private final RuleCategories category;
    private final Pattern pattern;


    public RegexRule(String name, RuleCategories category, String regexString){
        this.name = name;
        this.category = category;
        this.pattern = Pattern.compile(regexString, Pattern.MULTILINE); //MULTILINE makes ^ and $ match at every line break, not just the start/end of the whole text
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public RuleCategories category() {
        return this.category;
    }

    @Override
    public String apply(String text) {
        return pattern.matcher(text).replaceAll("");
    }

}
