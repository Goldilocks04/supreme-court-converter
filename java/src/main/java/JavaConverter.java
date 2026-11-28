import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;

public class JavaConverter {
    public static void main(String[] args) {
        if(args.length > 0){
            String filePath = "../samples/" + args[0];
            File file = new File(filePath);
            PDFTextStripper pdfStripper = new PDFTextStripper();
            try(PDDocument document = Loader.loadPDF(file)){
                    pdfStripper.setSortByPosition(true);
                    String text = pdfStripper.getText(document);
                    System.out.println(text);
            }catch (Exception e){
                e.printStackTrace();
            }
        }else{
            System.out.println("Please provide a PDF file name as an argument.");
        }
        

    }
}
