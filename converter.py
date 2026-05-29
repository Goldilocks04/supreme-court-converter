import sys
import pdfplumber

def main():
    filename = sys.argv[1]
    with pdfplumber.open(filename) as read_file:
        pages = []
        for page in read_file.pages:
            pages.append(page.extract_text())
        text = "\n".join(pages)

        filename = filename.replace(".pdf", "")
        with open(filename + "_output.txt", "w") as write_file:
            write_file.write(text)

main()