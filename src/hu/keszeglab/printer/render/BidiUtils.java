package hu.keszeglab.printer.render;

import hu.keszeglab.printer.model.TextFormat;

import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CodingErrorAction;
import java.text.Bidi;
import java.util.HashMap;
import java.util.Map;

public class BidiUtils {

    private static final Map<TextFormat.CodePage, Charset> charsetMap = new HashMap<>();

    static {
        mapCharset(TextFormat.CodePage.CP437, "Cp437");
        mapCharset(TextFormat.CodePage.CP850, "Cp850");
        mapCharset(TextFormat.CodePage.CP860, "Cp860");
        mapCharset(TextFormat.CodePage.CP863, "Cp863");
        mapCharset(TextFormat.CodePage.CP865, "Cp865");
        mapCharset(TextFormat.CodePage.WCP1251, "Cp1251");
        mapCharset(TextFormat.CodePage.CP866, "Cp866");
        mapCharset(TextFormat.CodePage.CP862, "Cp862");
        mapCharset(TextFormat.CodePage.WCP1252, "Cp1252");
        mapCharset(TextFormat.CodePage.WCP1253, "Cp1253");
        mapCharset(TextFormat.CodePage.CP852, "Cp852");
        mapCharset(TextFormat.CodePage.CP858, "Cp858");
        mapCharset(TextFormat.CodePage.CP864, "Cp864");
        mapCharset(TextFormat.CodePage.ISO_8859_1, "ISO-8859-1");
        mapCharset(TextFormat.CodePage.CP737, "Cp737");
        mapCharset(TextFormat.CodePage.WCP1257, "Cp1257");
        mapCharset(TextFormat.CodePage.CP855, "Cp855");
        mapCharset(TextFormat.CodePage.CP857, "Cp857");
        mapCharset(TextFormat.CodePage.WCP1250, "Cp1250");
        mapCharset(TextFormat.CodePage.CP775, "Cp775");
        mapCharset(TextFormat.CodePage.WCP1254, "Cp1254");
        mapCharset(TextFormat.CodePage.WCP1255, "Cp1255");
        mapCharset(TextFormat.CodePage.WCP1256, "Cp1256");
        mapCharset(TextFormat.CodePage.WCP1258, "Cp1258");
        mapCharset(TextFormat.CodePage.ISO_8859_2, "ISO-8859-2");
        mapCharset(TextFormat.CodePage.ISO_8859_3, "ISO-8859-3");
        mapCharset(TextFormat.CodePage.ISO_8859_4, "ISO-8859-4");
        mapCharset(TextFormat.CodePage.ISO_8859_5, "ISO-8859-5");
        mapCharset(TextFormat.CodePage.ISO_8859_6, "ISO-8859-6");
        mapCharset(TextFormat.CodePage.ISO_8859_7, "ISO-8859-7");
        mapCharset(TextFormat.CodePage.ISO_8859_8, "ISO-8859-8");
        mapCharset(TextFormat.CodePage.ISO_8859_9, "ISO-8859-9");
        mapCharset(TextFormat.CodePage.ISO_8859_15, "ISO-8859-15");
        mapCharset(TextFormat.CodePage.CP856, "Cp856");
        mapCharset(TextFormat.CodePage.CP874, "Cp874");
        mapCharset(TextFormat.CodePage.THAI, "TIS-620");
        mapCharset(TextFormat.CodePage.THAI2, "TIS-620");
        
        // Unsupported in standard Java, fallback to ASCII/Latin1 or similar basic set
        // MIK, CP755, IRAN, IRAN2, LATVIAN, CP720, KATAKANA
        // A fully faithful simulation would require custom mappings. 
        // For now we map to something safe.
        mapCharset(TextFormat.CodePage.KATAKANA, "Shift_JIS"); // Close enough for standard chars
    }

    private static void mapCharset(TextFormat.CodePage cp, String charsetName) {
        try {
            if (Charset.isSupported(charsetName)) {
                charsetMap.put(cp, Charset.forName(charsetName));
            }
        } catch (Exception ignored) {
        }
    }

    public static String processText(String text, TextFormat.CodePage codePage) {
        if (text == null || text.isEmpty()) return text;
        
        // 1. Arabic Contextual Shaping (do this first to get Presentation Forms)
        String shapedText = ArabicShaper.shape(text);
        
        // 2. We skip strict Charset Validation here for WYSIWYG because
        // Java's encoders behave differently (e.g. CP1256 wants logical, CP864 wants shaped).
        // Let AWT Font fallback handle missing glyphs for rendering!
        
        // 3. Bidi Visual Reordering
        return reorderVisually(shapedText);
    }

    // Keep mapCharset and simulateCharset for future byte export features
    public static String simulateCharset(String text, TextFormat.CodePage codePage) {
        Charset cs = charsetMap.get(codePage);
        if (cs == null) return text; // If we don't have mapping, don't break it
        
        try {
            CharsetEncoder encoder = cs.newEncoder()
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .replaceWith(new byte[]{(byte)'?'});
            byte[] encoded = encoder.encode(java.nio.CharBuffer.wrap(text)).array();
            return new String(encoded, cs);
        } catch (Exception e) {
            return text;
        }
    }

    private static String reorderVisually(String text) {
        Bidi bidi = new Bidi(text, Bidi.DIRECTION_DEFAULT_LEFT_TO_RIGHT);
        if (bidi.isLeftToRight()) {
            return text; // No RTL characters
        }

        int runCount = bidi.getRunCount();
        byte[] levels = new byte[runCount];
        Object[] runs = new Object[runCount];
        
        for (int i = 0; i < runCount; i++) {
            levels[i] = (byte) bidi.getRunLevel(i);
            runs[i] = new Run(text.substring(bidi.getRunStart(i), bidi.getRunLimit(i)), levels[i]);
        }
        
        Bidi.reorderVisually(levels, 0, runs, 0, runCount);
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < runCount; i++) {
            Run r = (Run) runs[i];
            if ((r.level & 1) != 0) {
                // Odd level means RTL, so we reverse the string
                // Note: since we already shaped Arabic, we can just reverse the chars.
                sb.append(new StringBuilder(r.text).reverse().toString());
            } else {
                sb.append(r.text);
            }
        }
        return sb.toString();
    }

    private static class Run {
        String text;
        byte level;
        Run(String text, byte level) {
            this.text = text;
            this.level = level;
        }
    }
}
