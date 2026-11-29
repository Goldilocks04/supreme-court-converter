package com.owen.scotus_cleaner.rules;

public interface Rules {
    String name();
    RuleCategories category(); //ex. citation, or header, or footnote, etc.
    String apply(String text);
}
