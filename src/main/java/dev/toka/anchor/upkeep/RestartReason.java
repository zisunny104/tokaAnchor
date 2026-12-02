package dev.toka.anchor.upkeep;

/** The reason an administrator gives for a manual restart: told to players and, in one line, to Discord, so it is kept short and harmless. */
public final class RestartReason {
    public static final int MAX_LENGTH = 60;

    private RestartReason() {}

    /**
     * Colour codes, line breaks and other control characters are dropped, every @ (also the full-width one) is removed so nothing
     * can mention anyone, blanks are squeezed and the text is cut to {@value #MAX_LENGTH} characters. Empty when nothing is left.
     */
    public static String clean(String raw) {
        if (raw == null) return "";
        var out = new StringBuilder();
        int[] points = raw.codePoints().toArray();
        for (int i = 0; i < points.length; i++) {
            int c = points[i];
            if (c == '§') { i++; continue; }
            if (c == '@' || c == '＠') continue;
            if (Character.isISOControl(c) || Character.isWhitespace(c) || Character.isSpaceChar(c)) { out.append(' '); continue; }
            out.appendCodePoint(c);
        }
        String text = out.toString().trim().replaceAll(" {2,}", " ");
        if (text.codePointCount(0, text.length()) > MAX_LENGTH) {
            text = text.substring(0, text.offsetByCodePoints(0, MAX_LENGTH)).trim();
        }
        return text;
    }

    /** The cleaned reason, or the fallback when none is left. */
    public static String orDefault(String raw, String fallback) {
        String text = clean(raw);
        return text.isEmpty() ? fallback : text;
    }
}
