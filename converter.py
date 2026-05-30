import sys
import pdfplumber
import re

PATTERNS = [
    # Federal Reporter (F., F.2d, F.3d, F.4th etc.) with parenthetical
    r'\d+ F\.(?:\s*\d+(?:st|nd|rd|th)?)?\s*\d+,\s*\d+\s*\([^)]+\)',
    # Federal Supplement (F. Supp., F. Supp. 2d, F. Supp. 3d) with parenthetical
    r'\d+ F\. Supp\.(?:\s*\d+d)?\s*\d+,\s*\d+\s*\([^)]+\)',
    # State reporters (So. 3d, A.L.R. etc.) with parenthetical
    r'\d+ So\. \d+d \d+,\s*\d+\s*\([^)]+\)',
    # U.S. Reports with page and year
    r'\d+ U\. S\. \d+,\s*\d+\s*\([^)]+\)',
    # Supreme Court Reporter (S. Ct.)
    r'\d+ S\. Ct\. \d+(?:,\s*\d+)?(?:\s*\([^)]+\))?',
    # Lawyers' Edition (L. Ed., L. Ed. 2d)
    r'\d+ L\. Ed\.(?:\s*\d+d)?\s*\d+(?:,\s*\d+)?(?:\s*\([^)]+\))?',
    # Federal Rules Decisions (F.R.D.)
    r'\d+ F\.R\.D\. \d+(?:,\s*\d+)?(?:\s*\([^)]+\))?',
    # Federal Cases (F. Cas.)
    r'\d+ F\. Cas\. \d+(?:,\s*\d+)?(?:\s*\([^)]+\))?',
    # U.S. Reports no parenthetical (must come after more specific patterns)
    r'\d+ U\. S\. \d+,\s*\d+',
    r'\d+ U\. S\. \d+',
    # Incomplete U.S. citation (e.g. 573 U.S. ___)
    r'\d+ U\. S\. ___',
]

def clean_text(text):
    for pattern in PATTERNS:
        text = re.sub(pattern, '', text)
    return text

def main():
    filename = sys.argv[1] #gets the filename from the command line argument
    with pdfplumber.open(filename) as read_file:
        pages = []
        for page in read_file.pages:
            pages.append(page.extract_text()) #extracts the text from each page and appends it to the pages list
        text = "\n".join(pages) #joins the text from all pages into a single string with newlines between pages

        filename = filename.replace(".pdf", "")
        with open(filename + "_output.txt", "w") as write_file: 
            write_file.write(clean_text(text)) #writes the cleaned text to a new file with _output appended to the original filename
            


main()