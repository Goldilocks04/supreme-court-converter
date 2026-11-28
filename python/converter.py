import sys
import pdfplumber
import re
PATTERNS = [
    # ----- Case reporters (general; \s+ tolerates line-wrapped citations) -----
    # U.S. Reports: with/without internal space, optional pinpoint or blank "___"
    r'\d+\s+U\.\s?S\.\s?(?:_+|\d+)(?:,\s*(?:at\s*)?(?:_+|\d+(?:[–-]\d+)?))?',
    # Supreme Court Reporter
    r'\d+\s+S\.\s?Ct\.\s?\d+(?:,\s*\d+(?:[–-]\d+)?)?',
    # Lawyers' Edition
    r'\d+\s+L\.\s?Ed\.(?:\s?2d)?\s?\d+(?:,\s*\d+(?:[–-]\d+)?)?',
    # Federal Reporter / Supp. / Appx. / Cas. / F.R.D.
    r'\d+\s+(?:F|Fed)\.(?:\s*(?:Supp\.|App.?x|Cas\.|R\.\s?D\.))?(?:\s*\d*(?:d|st|nd|rd|th))?(?:\s+\d+(?:,\s*(?:at\s*)?\d+(?:[–-]\d+)?)?)?',
    # Regional / state reporters
    r'\d+\s+(?:So|A|P|N\.\s?[EW]|S\.\s?[EW]|N\.\s?[CY]|N\.\s?H|S\.\s?C|Cal|Ill|Mass|Wis|Md|Tex|Pa|Ohio|Wn|Ala|Ga|Va|Ind|Iowa|Kan|Ky|La|Mich|Minn|Mo|Neb|Nev|Wash|Colo|Conn)\.\s*(?:\d*(?:d|st|nd|rd|th))?(?:\s*Rptr\.)?\s+\d+(?:,\s*(?:at\s*)?\d+(?:[–-]\d+)?)?',
    # Old nominative reporters (Cranch, Wheat., Pet., How., Wall., Blackstone, ...)
    r'\d+\s+(?:Cranch|Wheat|Pet|Dall|How|Black|Wall|Otto|Blackstone)\.?\s+\d+(?:[–-]\d+)?',
    # Short-form reporter pincite, e.g. "601 U. S., at 256"
    r'\d+\s+(?:U\.\s?S|S\.\s?Ct|L\.\s?Ed(?:\.?\s?2d)?|F\.(?:\s?(?:Supp|App.?x|Cas))?\.?\s?\d*(?:d|st|nd|rd|th)?|So\.?\s?\d*d?|A\.?\s?\d*d?|N\.\s?[EW]\.?\s?\d*d?|Wis\.?\s?\d*d?)\.?,\s*at\s+\d+(?:[–-]\d+)?',
    # Westlaw star-pagination, e.g. "*13"
    r',?\s*\*\d+',
    # Dictionary / encyclopedia — fixed: word-by-word match, capped at 4 words, no space in char class
    r'\d+\s+[A-Z][A-Za-z.]+(?:\s+[A-Z][A-Za-z.]+){0,3}\s+(?:Dictionary|Encyclopedia)\s+\d+',
    # Sentencing Guidelines amendments (3+ digits; constitutional amendments are <=27)
    r'(?:USSG\s+)?(?:Supp\.\s+to\s+)?App\.\s*C[,.]?\s*Amdt\.\s*\d+',
    r'Amdt\.\s*\d{3,}',
    # Congressional Record
    r'\d+\s+Cong\.\s?Rec\.\s+[HSE]?[\d,]+',
    # Neutral-format citations, e.g. "2018 WI 84"
    r'\d{4}\s+(?:WI|IL|OK|UT|ND|SD|MT|WY|PA|OH)\s+\d+',
    # Westlaw / unreported, e.g. "2022 WL 17039059"
    r'\d{4}\s+WL\s+\d+',
    # Session laws — fixed: word-by-word match, capped at 4 words, no repeated group with \s+
    r'\d{4}\s+[A-Z][A-Za-z.]+(?:\s+[A-Z][A-Za-z.]+){0,3}\s+(?:Laws|Acts)\b(?:\s*(?:ch\.|no\.|p\.|§)\s*[\d–-]+)?',
    # Law reviews & journals — fixed: word-by-word match, capped at 5 words, no space in char class
    r'\d+\s+[A-Z][A-Za-z.]+(?:\s+[A-Z][A-Za-z.]+){0,4}\s+(?:L\.\s?Rev|L\.\s?J|L\.\s?Q|J\.\s?L)\.\s+\d+',
    # ----- Statutory / regulatory -----
    # U.S. Code citations
    r'\d+\s+U\.\s?S\.\s?C\.?\s*§+\s*\d+(?:\([A-Za-z0-9]+\))*(?:\s*et\s+seq\.)?',
    # Statutes at Large
    r'\d+\s+Stat\.\s+[\d,]+(?:[–-][\d,]+)?',
    # Federal Register
    r'\d+\s+Fed\.\s?Reg\.\s+[\d,]+',
    # ----- Record / cross references -----
    # Id. / Ibid.
    r'Ibid\.',
    r'Id\.,\s*at\s*\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*(?:,\s*nn?\.\s*\d+)?',
    # Ante / Post cross-opinion references
    r'(?:[Aa]nte|[Pp]ost),\s*at\s*\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*(?:,\s*nn?\.\s*\d+)?',
    # supra / infra cross-references
    r',?\s*(?:supra|infra)(?:,\s*at\s*\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*)?',
    # Appendix / Petition-for-Cert. record cites
    r'App\.\s+to\s+Pet\.\s*(?:for\s+Cert\.)?\s*\d*[a-z]?(?:[–-]\d*[a-z]?)?',
    r'\d+\s*App\.\s*\d+[–-]?\d*',
    # Oral-argument & trial transcripts
    r'Tr\.\s+of\s+Oral\s+Arg\.\s*\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*',
    r'Trial Tr\.\s*\d+(?:[–-]\d+)?',
    # Brief references
    r'Brief for (?:\w+\s?)+\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*',
    # Citation-style parenthetical year — fixed: capped iterations, bounded word length
    r'\s*\((?:[A-Z][A-Za-z\'\.]{0,20}\s*|\d+(?:th|st|nd|rd)?\s*|[,&–-]\s*){0,8}(?:19|20)\d\d\)',
    # Formulaic citation parentheticals
    r'\s*\((?:(?:internal\s+)?quotation marks?(?:\s+and\s+(?:citations?|alterations?))?\s+omitted|'
    r'citations?\s+omitted|emphasis\s+(?:added|deleted|in original)|'
    r'alterations?\s+(?:in original|omitted|added)|quoting\b[^)]*|citing\b[^)]*|'
    r'collecting cases|cleaned up|footnotes?\s+omitted|per curiam|plurality opinion|'
    r'concurring(?:\s+in[^)]*)?|dissenting(?:\s+in[^)]*)?|en banc|brackets[^)]*|'
    r'slip op[^)]*|internal quotation[^)]*)\)',
    # Dangling footnote pin-cite, e.g. ", n. 4", "nn. 5-6"
    r',?\s*nn?\.\s*\d+(?:[–-]\d+)?',
    # Page-range shorthand
    r'P+p?\.\s*\d+[–-]?\d*',
    # ----- Headers / structural noise -----
    # U.S. Reports running date header
    r'\d+\s+U\.\s?S\.\s+(?:January|February|March|April|May|June|July|August|September|October|November|December)\s+\d+',
    # Footnote separator lines
    r'——————+',
    # Repeating case name headers
    r'^\d+\s+[A-Z]+\s+v\.\s+[A-Z]+$',
    # Repeating section headers
    r'^Syllabus$',
    r'^Opinion of the Court$',
    r'^[A-Z]+,\s+J\.,\s+dissenting$',
    # Cite as headers
    r'Cite as:\s*(?:\d+\s+U\.\s?S\.\s?_+\s*(?:\(\d+\))?\s*)?\d*',
    # Case number header
    r'No\.\s*\d+[–-]\d+',
    # Term header
    r'\(Slip Opinion\)\s*OCTOBER TERM,\s*\d+',
    # Horizontal line dividers
    r'_+',
    # Dangling See introducers
    r'\bSee,?\s*e\.g\.,?\s*$',
    r'\bSee\s*$',
    # Stranded pincite left after its reporter was removed
    r',\s*at\s+\d+(?:[–-]\d+)?(?:,\s*\d+(?:[–-]\d+)?)*',
    # ----- Cleanup of crumbs left behind after a citation is cut -----
    # NOTE: these must stay LAST, and IN THIS ORDER
    r'\(\s*\)',                               # empty parentheses
    r'\b(?:[Ss]ee|[Cc]f|[Aa]ccord|e\.\s?g)\.?,?\s*(?=[;.)])',  # stranded signal word before punct
    r',\s*(?=\()',                            # comma before open paren:     "x, (" -> "x ("
    r'(?<=\.)\s*,',                           # comma right after a period:  ".," -> "."
    r',\s*(?=;)',                             # comma hugging a semicolon:   ", ;" -> ";"
    r'(?<=;)\s*,',                            # comma after a semicolon:     "; ," -> ";"
    r'(?<=,)\s*,',                            # collapse comma runs:         ", ," / ",," -> ","
    r'(?<=;)\s*;',                            # collapse semicolon runs:     "; ;" -> ";"
    r'[;,]\s*(?=[.)])',                       # comma/semicolon before . ):  ", ." -> "."
    r'\s+(?=[;,.)])',                         # space before punctuation:    "x ;" -> "x;"
    r'^[\s,;.)·•]+$',                         # a line of nothing but stray marks
]

def clean_text(text):
    for pattern in PATTERNS:
        text = re.sub(pattern, '', text, flags = re.MULTILINE) #multiline flag allows ^ and $ to match the start and end of each line, not just the start and end of the entire text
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