package com.owen.scotus_cleaner.rules;
import java.util.List;

// Ported from python/converter.py PATTERNS, in the same order.
// ORDER MATTERS: later rules clean up what earlier ones leave behind,
// and the cleanup rules at the bottom must stay last, in this order.
public class RuleRegistry {
    private static final List<Rules> RULES = List.of(
            // ----- Case reporters (\s+ tolerates line-wrapped citations) -----
            // U.S. Reports: with/without internal space, optional pinpoint or blank "___"
            new RegexRule("U.S. Reports", RuleCategories.CASE_REPORTERS, "\\d+\\s+U\\.\\s?S\\.\\s?(?:_+|\\d+)(?:,\\s*(?:at\\s*)?(?:_+|\\d+(?:[–-]\\d+)?))?"),
            new RegexRule("Supreme Court Reporter", RuleCategories.CASE_REPORTERS, "\\d+\\s+S\\.\\s?Ct\\.\\s?\\d+(?:,\\s*\\d+(?:[–-]\\d+)?)?"),
            new RegexRule("Lawyers' Edition", RuleCategories.CASE_REPORTERS, "\\d+\\s+L\\.\\s?Ed\\.(?:\\s?2d)?\\s?\\d+(?:,\\s*\\d+(?:[–-]\\d+)?)?"),
            // Federal Reporter / Supp. / Appx. / Cas. / F.R.D.
            new RegexRule("Federal Reporter", RuleCategories.CASE_REPORTERS, "\\d+\\s+(?:F|Fed)\\.(?:\\s*(?:Supp\\.|App.?x|Cas\\.|R\\.\\s?D\\.))?(?:\\s*\\d*(?:d|st|nd|rd|th))?(?:\\s+\\d+(?:,\\s*(?:at\\s*)?\\d+(?:[–-]\\d+)?)?)?"),
            new RegexRule("Regional and state reporters", RuleCategories.CASE_REPORTERS, "\\d+\\s+(?:So|A|P|N\\.\\s?[EW]|S\\.\\s?[EW]|N\\.\\s?[CY]|N\\.\\s?H|S\\.\\s?C|Cal|Ill|Mass|Wis|Md|Tex|Pa|Ohio|Wn|Ala|Ga|Va|Ind|Iowa|Kan|Ky|La|Mich|Minn|Mo|Neb|Nev|Wash|Colo|Conn)\\.\\s*(?:\\d*(?:d|st|nd|rd|th))?(?:\\s*Rptr\\.)?\\s+\\d+(?:,\\s*(?:at\\s*)?\\d+(?:[–-]\\d+)?)?"),
            // Cranch, Wheat., Pet., How., Wall., Blackstone, ...
            new RegexRule("Nominative reporters", RuleCategories.CASE_REPORTERS, "\\d+\\s+(?:Cranch|Wheat|Pet|Dall|How|Black|Wall|Otto|Blackstone)\\.?\\s+\\d+(?:[–-]\\d+)?"),
            // e.g. "601 U. S., at 256"
            new RegexRule("Short-form reporter pincite", RuleCategories.CASE_REPORTERS, "\\d+\\s+(?:U\\.\\s?S|S\\.\\s?Ct|L\\.\\s?Ed(?:\\.?\\s?2d)?|F\\.(?:\\s?(?:Supp|App.?x|Cas))?\\.?\\s?\\d*(?:d|st|nd|rd|th)?|So\\.?\\s?\\d*d?|A\\.?\\s?\\d*d?|N\\.\\s?[EW]\\.?\\s?\\d*d?|Wis\\.?\\s?\\d*d?)\\.?,\\s*at\\s+\\d+(?:[–-]\\d+)?"),
            // e.g. "*13"
            new RegexRule("Westlaw star pagination", RuleCategories.CASE_REPORTERS, ",?\\s*\\*\\d+"),

            // ----- Secondary sources and other non-case citations -----
            new RegexRule("Dictionary or encyclopedia", RuleCategories.SECONDARY_SOURCES, "\\d+\\s+[A-Z][A-Za-z.]+(?:\\s+[A-Z][A-Za-z.]+){0,3}\\s+(?:Dictionary|Encyclopedia)\\s+\\d+"),
            // 3+ digits only, because constitutional amendments are <= 27
            new RegexRule("Sentencing Guidelines amendment", RuleCategories.STATUTES_AND_REGULATIONS, "(?:USSG\\s+)?(?:Supp\\.\\s+to\\s+)?App\\.\\s*C[,.]?\\s*Amdt\\.\\s*\\d+"),
            new RegexRule("Sentencing Guidelines amendment number", RuleCategories.STATUTES_AND_REGULATIONS, "Amdt\\.\\s*\\d{3,}"),
            new RegexRule("Congressional Record", RuleCategories.STATUTES_AND_REGULATIONS, "\\d+\\s+Cong\\.\\s?Rec\\.\\s+[HSE]?[\\d,]+"),
            // e.g. "2018 WI 84"
            new RegexRule("Neutral-format citation", RuleCategories.CASE_REPORTERS, "\\d{4}\\s+(?:WI|IL|OK|UT|ND|SD|MT|WY|PA|OH)\\s+\\d+"),
            // e.g. "2022 WL 17039059"
            new RegexRule("Westlaw citation", RuleCategories.CASE_REPORTERS, "\\d{4}\\s+WL\\s+\\d+"),
            new RegexRule("Session laws", RuleCategories.STATUTES_AND_REGULATIONS, "\\d{4}\\s+[A-Z][A-Za-z.]+(?:\\s+[A-Z][A-Za-z.]+){0,3}\\s+(?:Laws|Acts)\\b(?:\\s*(?:ch\\.|no\\.|p\\.|§)\\s*[\\d–-]+)?"),
            new RegexRule("Law review or journal", RuleCategories.SECONDARY_SOURCES, "\\d+\\s+[A-Z][A-Za-z.]+(?:\\s+[A-Z][A-Za-z.]+){0,4}\\s+(?:L\\.\\s?Rev|L\\.\\s?J|L\\.\\s?Q|J\\.\\s?L)\\.\\s+\\d+"),

            // ----- Statutory / regulatory -----
            new RegexRule("U.S. Code", RuleCategories.STATUTES_AND_REGULATIONS, "\\d+\\s+U\\.\\s?S\\.\\s?C\\.?\\s*§+\\s*\\d+(?:\\([A-Za-z0-9]+\\))*(?:\\s*et\\s+seq\\.)?"),
            new RegexRule("Statutes at Large", RuleCategories.STATUTES_AND_REGULATIONS, "\\d+\\s+Stat\\.\\s+[\\d,]+(?:[–-][\\d,]+)?"),
            new RegexRule("Federal Register", RuleCategories.STATUTES_AND_REGULATIONS, "\\d+\\s+Fed\\.\\s?Reg\\.\\s+[\\d,]+"),

            // ----- Record / cross references -----
            new RegexRule("Ibid.", RuleCategories.RECORD_REFERENCES, "Ibid\\."),
            new RegexRule("Id., at", RuleCategories.RECORD_REFERENCES, "Id\\.,\\s*at\\s*\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*(?:,\\s*nn?\\.\\s*\\d+)?"),
            new RegexRule("Ante / post reference", RuleCategories.RECORD_REFERENCES, "(?:[Aa]nte|[Pp]ost),\\s*at\\s*\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*(?:,\\s*nn?\\.\\s*\\d+)?"),
            new RegexRule("Supra / infra reference", RuleCategories.RECORD_REFERENCES, ",?\\s*(?:supra|infra)(?:,\\s*at\\s*\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*)?"),
            new RegexRule("Appendix to petition", RuleCategories.RECORD_REFERENCES, "App\\.\\s+to\\s+Pet\\.\\s*(?:for\\s+Cert\\.)?\\s*\\d*[a-z]?(?:[–-]\\d*[a-z]?)?"),
            new RegexRule("Joint appendix", RuleCategories.RECORD_REFERENCES, "\\d+\\s*App\\.\\s*\\d+[–-]?\\d*"),
            new RegexRule("Oral argument transcript", RuleCategories.RECORD_REFERENCES, "Tr\\.\\s+of\\s+Oral\\s+Arg\\.\\s*\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*"),
            new RegexRule("Trial transcript", RuleCategories.RECORD_REFERENCES, "Trial Tr\\.\\s*\\d+(?:[–-]\\d+)?"),
            // Changed from Python's "(?:\w+\s?)+": that nested, unbounded repeat can
            // backtrack catastrophically. Each word now needs whitespace after it,
            // capped at 10 words.
            new RegexRule("Brief reference", RuleCategories.RECORD_REFERENCES, "Brief for (?:\\w+\\s+){1,10}\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*"),

            // ----- Parentheticals -----
            // e.g. "(CA5 2025)"; capped iterations, bounded word length
            new RegexRule("Citation year parenthetical", RuleCategories.PARENTHETICALS, "\\s*\\((?:[A-Z][A-Za-z'.]{0,20}\\s*|\\d+(?:th|st|nd|rd)?\\s*|[,&–-]\\s*){0,8}(?:19|20)\\d\\d\\)"),
            new RegexRule("Formulaic parenthetical", RuleCategories.PARENTHETICALS, "\\s*\\((?:(?:internal\\s+)?quotation marks?(?:\\s+and\\s+(?:citations?|alterations?))?\\s+omitted|"
                    + "citations?\\s+omitted|emphasis\\s+(?:added|deleted|in original)|"
                    + "alterations?\\s+(?:in original|omitted|added)|quoting\\b[^)]*|citing\\b[^)]*|"
                    + "collecting cases|cleaned up|footnotes?\\s+omitted|per curiam|plurality opinion|"
                    + "concurring(?:\\s+in[^)]*)?|dissenting(?:\\s+in[^)]*)?|en banc|brackets[^)]*|"
                    + "slip op[^)]*|internal quotation[^)]*)\\)"),
            // e.g. ", n. 4", "nn. 5-6"
            new RegexRule("Footnote pincite", RuleCategories.RECORD_REFERENCES, ",?\\s*nn?\\.\\s*\\d+(?:[–-]\\d+)?"),
            new RegexRule("Page-range shorthand", RuleCategories.RECORD_REFERENCES, "P+p?\\.\\s*\\d+[–-]?\\d*"),

            // ----- Headers / structural noise -----
            new RegexRule("U.S. Reports date header", RuleCategories.DOCUMENT_STRUCTURE, "\\d+\\s+U\\.\\s?S\\.\\s+(?:January|February|March|April|May|June|July|August|September|October|November|December)\\s+\\d+"),
            new RegexRule("Footnote separator", RuleCategories.DOCUMENT_STRUCTURE, "——————+"),
            new RegexRule("Case name header", RuleCategories.DOCUMENT_STRUCTURE, "^\\d+\\s+[A-Z]+\\s+v\\.\\s+[A-Z]+$"),
            new RegexRule("Syllabus header", RuleCategories.DOCUMENT_STRUCTURE, "^Syllabus$"),
            new RegexRule("Opinion of the Court header", RuleCategories.DOCUMENT_STRUCTURE, "^Opinion of the Court$"),
            new RegexRule("Dissent header", RuleCategories.DOCUMENT_STRUCTURE, "^[A-Z]+,\\s+J\\.,\\s+dissenting$"),
            new RegexRule("Cite as header", RuleCategories.DOCUMENT_STRUCTURE, "Cite as:\\s*(?:\\d+\\s+U\\.\\s?S\\.\\s?_+\\s*(?:\\(\\d+\\))?\\s*)?\\d*"),
            new RegexRule("Case number header", RuleCategories.DOCUMENT_STRUCTURE, "No\\.\\s*\\d+[–-]\\d+"),
            new RegexRule("Term header", RuleCategories.DOCUMENT_STRUCTURE, "\\(Slip Opinion\\)\\s*OCTOBER TERM,\\s*\\d+"),
            new RegexRule("Horizontal line", RuleCategories.DOCUMENT_STRUCTURE, "_+"),

            // ----- Leftovers from removed citations -----
            new RegexRule("Dangling \"See, e.g.,\"", RuleCategories.CLEANUP, "\\bSee,?\\s*e\\.g\\.,?\\s*$"),
            new RegexRule("Dangling \"See\"", RuleCategories.CLEANUP, "\\bSee\\s*$"),
            new RegexRule("Stranded pincite", RuleCategories.CLEANUP, ",\\s*at\\s+\\d+(?:[–-]\\d+)?(?:,\\s*\\d+(?:[–-]\\d+)?)*"),

            // ----- Cleanup of crumbs left behind (must stay LAST, in this order) -----
            new RegexRule("Empty parentheses", RuleCategories.CLEANUP, "\\(\\s*\\)"),
            new RegexRule("Stranded signal word", RuleCategories.CLEANUP, "\\b(?:[Ss]ee|[Cc]f|[Aa]ccord|e\\.\\s?g)\\.?,?\\s*(?=[;.)])"),
            new RegexRule("Comma before open paren", RuleCategories.CLEANUP, ",\\s*(?=\\()"),
            new RegexRule("Comma after period", RuleCategories.CLEANUP, "(?<=\\.)\\s*,"),
            new RegexRule("Comma before semicolon", RuleCategories.CLEANUP, ",\\s*(?=;)"),
            new RegexRule("Comma after semicolon", RuleCategories.CLEANUP, "(?<=;)\\s*,"),
            new RegexRule("Repeated commas", RuleCategories.CLEANUP, "(?<=,)\\s*,"),
            new RegexRule("Repeated semicolons", RuleCategories.CLEANUP, "(?<=;)\\s*;"),
            new RegexRule("Comma or semicolon before period or paren", RuleCategories.CLEANUP, "[;,]\\s*(?=[.)])"),
            new RegexRule("Space before punctuation", RuleCategories.CLEANUP, "\\s+(?=[;,.)])"),
            new RegexRule("Line of stray marks", RuleCategories.CLEANUP, "^[\\s,;.)·•]+$")
    );

    public static List<Rules> getRules() {
        return RULES;
    }
}
