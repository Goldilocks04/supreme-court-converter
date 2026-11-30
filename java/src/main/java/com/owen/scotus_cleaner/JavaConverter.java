package com.owen.scotus_cleaner;

import com.owen.scotus_cleaner.rules.RuleRegistry;
import com.owen.scotus_cleaner.pipeline.CleaningPipeline;
import com.owen.scotus_cleaner.pdf.Cleaner;
import com.owen.scotus_cleaner.pdf.PDFExtractor;
import java.nio.file.Files;
import java.nio.file.Path;

public class JavaConverter {
    public static void main(String[] args) throws Exception {
        if(args.length > 0){
            Path filePath = Path.of("../samples/" + args[0]);
            String outputFileName = filePath.getFileName().toString().replace(".pdf", "_java_output.txt");
            Path outputFilePath = filePath.resolveSibling(outputFileName);

            String extractedText = PDFExtractor.getText(filePath.toFile());
            String normalizedText = Cleaner.cleanText(extractedText);
            String cleanedText = CleaningPipeline.clean(normalizedText, RuleRegistry.getRules()); //these rules will get changed once I set up the UI so its selectable
            Files.writeString(outputFilePath, cleanedText);
        }else{
            System.out.println("Please provide a PDF file name as an argument.");
        }


    }
}
