package com.freehtmltoapk.builder;

final class WebSource {
    private WebSource() {
    }

    static String compose(String html, String css, String javascript) {
        String document = html.trim();
        if (document.isEmpty()) {
            throw new IllegalArgumentException("HTML cannot be empty.");
        }

        if (indexOfIgnoreCase(document, "<html", 0) < 0) {
            document = "<!doctype html><html><head><meta charset=\"utf-8\"></head><body>"
                    + document + "</body></html>";
        }

        String style = css.trim().isEmpty() ? "" : "\n<style>\n" + css + "\n</style>\n";
        if (!style.isEmpty()) {
            int headEnd = indexOfIgnoreCase(document, "</head>", 0);
            if (headEnd >= 0) {
                document = insert(document, headEnd, style);
            } else {
                int headStart = indexOfIgnoreCase(document, "<head", 0);
                if (headStart >= 0) {
                    int headOpenEnd = document.indexOf('>', headStart);
                    if (headOpenEnd < 0) {
                        throw new IllegalArgumentException("HTML document has an incomplete <head> tag.");
                    }
                    document = insert(document, headOpenEnd + 1, style);
                } else {
                    int htmlStart = indexOfIgnoreCase(document, "<html", 0);
                    int htmlEnd = document.indexOf('>', htmlStart);
                    if (htmlEnd < 0) {
                        throw new IllegalArgumentException("HTML document has an incomplete <html> tag.");
                    }
                    document = insert(document, htmlEnd + 1, "\n<head>" + style + "</head>\n");
                }
            }
        }

        String script = javascript.trim().isEmpty() ? "" : "\n<script>\n"
                + javascript + "\n</script>\n";
        if (!script.isEmpty()) {
            int bodyEnd = indexOfIgnoreCase(document, "</body>", 0);
            if (bodyEnd >= 0) {
                document = insert(document, bodyEnd, script);
            } else {
                int htmlEnd = indexOfIgnoreCase(document, "</html>", 0);
                int insertAt = htmlEnd >= 0 ? htmlEnd : document.length();
                if (indexOfIgnoreCase(document, "<body", 0) < 0) {
                    script = "<body>" + script + "</body>\n";
                }
                document = insert(document, insertAt, script);
            }
        }
        return document;
    }

    private static String insert(String value, int index, String insertion) {
        return value.substring(0, index) + insertion + value.substring(index);
    }

    private static int indexOfIgnoreCase(String value, String target, int fromIndex) {
        int lastStart = value.length() - target.length();
        for (int i = Math.max(0, fromIndex); i <= lastStart; i++) {
            if (value.regionMatches(true, i, target, 0, target.length())) {
                return i;
            }
        }
        return -1;
    }
}
