import com.owen.scotus_cleaner.rules.RuleRegistry;
import com.owen.scotus_cleaner.pdf.CleaningPipeline;
import com.owen.scotus_cleaner.pdf.PDFExtractor;
import java.nio.file.Files;
import java.nio.file.Path;

public class JavaConverter {
    public static void main(String[] args) throws Exception {
        if(args.length > 0){
            Path filePath = Path.of("../samples/" + args[0]);
            Path outputFilePath = filePath.resolveSibling(args[0].replace(".pdf", "_java_output.txt"));
            
            String extractedText = PDFExtractor.getText(filePath.toFile());
            String cleanedText = CleaningPipeline.clean(extractedText, RuleRegistry.getRules());
            Files.writeString(outputFilePath, cleanedText);//these rules will get changed once I set up the UI so its selectable
        }else{
            System.out.println("Please provide a PDF file name as an argument.");
        }
        

    }
}
