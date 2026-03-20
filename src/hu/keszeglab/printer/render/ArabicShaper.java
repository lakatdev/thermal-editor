package hu.keszeglab.printer.render;

import java.util.HashMap;
import java.util.Map;

public class ArabicShaper {
    private static final int ISO = 0;
    private static final int FIN = 1;
    private static final int INI = 2;
    private static final int MED = 3;

    private static final Map<Character, char[]> forms = new HashMap<>();

    static {
        // char, isolated, final, initial, medial
        int[][] map = {
            {0x0621, 0xFE80, 0xFE80, 0xFE80, 0xFE80},
            {0x0622, 0xFE81, 0xFE82, 0xFE81, 0xFE82},
            {0x0623, 0xFE83, 0xFE84, 0xFE83, 0xFE84},
            {0x0624, 0xFE85, 0xFE86, 0xFE85, 0xFE86},
            {0x0625, 0xFE87, 0xFE88, 0xFE87, 0xFE88},
            {0x0626, 0xFE89, 0xFE8A, 0xFE8B, 0xFE8C},
            {0x0627, 0xFE8D, 0xFE8E, 0xFE8D, 0xFE8E},
            {0x0628, 0xFE8F, 0xFE90, 0xFE91, 0xFE92},
            {0x0629, 0xFE93, 0xFE94, 0xFE93, 0xFE94},
            {0x062A, 0xFE95, 0xFE96, 0xFE97, 0xFE98},
            {0x062B, 0xFE99, 0xFE9A, 0xFE9B, 0xFE9C},
            {0x062C, 0xFE9D, 0xFE9E, 0xFE9F, 0xFEA0},
            {0x062D, 0xFEA1, 0xFEA2, 0xFEA3, 0xFEA4},
            {0x062E, 0xFEA5, 0xFEA6, 0xFEA7, 0xFEA8},
            {0x062F, 0xFEA9, 0xFEAA, 0xFEA9, 0xFEAA},
            {0x0630, 0xFEAB, 0xFEAC, 0xFEAB, 0xFEAC},
            {0x0631, 0xFEAD, 0xFEAE, 0xFEAD, 0xFEAE},
            {0x0632, 0xFEAF, 0xFEB0, 0xFEAF, 0xFEB0},
            {0x0633, 0xFEB1, 0xFEB2, 0xFEB3, 0xFEB4},
            {0x0634, 0xFEB5, 0xFEB6, 0xFEB7, 0xFEB8},
            {0x0635, 0xFEB9, 0xFEBA, 0xFEBB, 0xFEBC},
            {0x0636, 0xFEBD, 0xFEBE, 0xFEBF, 0xFEC0},
            {0x0637, 0xFEC1, 0xFEC2, 0xFEC3, 0xFEC4},
            {0x0638, 0xFEC5, 0xFEC6, 0xFEC7, 0xFEC8},
            {0x0639, 0xFEC9, 0xFECA, 0xFECB, 0xFECC},
            {0x063A, 0xFECD, 0xFECE, 0xFECF, 0xFED0},
            {0x0640, 0x0640, 0x0640, 0x0640, 0x0640}, // Tatweel
            {0x0641, 0xFED1, 0xFED2, 0xFED3, 0xFED4},
            {0x0642, 0xFED5, 0xFED6, 0xFED7, 0xFED8},
            {0x0643, 0xFED9, 0xFEDA, 0xFEDB, 0xFEDC},
            {0x0644, 0xFEDD, 0xFEDE, 0xFEDF, 0xFEE0},
            {0x0645, 0xFEE1, 0xFEE2, 0xFEE3, 0xFEE4},
            {0x0646, 0xFEE5, 0xFEE6, 0xFEE7, 0xFEE8},
            {0x0647, 0xFEE9, 0xFEEA, 0xFEEB, 0xFEEC},
            {0x0648, 0xFEED, 0xFEEE, 0xFEED, 0xFEEE},
            {0x0649, 0xFEEF, 0xFEF0, 0xFEEF, 0xFEF0},
            {0x064A, 0xFEF1, 0xFEF2, 0xFEF3, 0xFEF4},
            // Persian / Urdu additions
            {0x067E, 0xFB56, 0xFB57, 0xFB58, 0xFB59}, // Peh
            {0x0686, 0xFB7A, 0xFB7B, 0xFB7C, 0xFB7D}, // Tcheh
            {0x0698, 0xFB8A, 0xFB8B, 0xFB8A, 0xFB8B}, // Jeh
            {0x06AF, 0xFB92, 0xFB93, 0xFB94, 0xFB95}, // Gaf
            {0x06CC, 0xFBFC, 0xFBFD, 0xFBFE, 0xFBFF}, // Farsi Yeh
        };
        for (int[] row : map) {
            forms.put((char) row[0], new char[]{(char) row[1], (char) row[2], (char) row[3], (char) row[4]});
        }
    }

    private static boolean connectsToRight(char c) {
        if (!forms.containsKey(c)) return false;
        char[] f = forms.get(c);
        return f[FIN] != f[ISO];
    }

    private static boolean connectsToLeft(char c) {
        if (!forms.containsKey(c)) return false;
        char[] f = forms.get(c);
        return f[INI] != f[ISO];
    }

    public static String shape(String text) {
        if (text == null || text.isEmpty()) return text;
        char[] out = new char[text.length()];
        
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (forms.containsKey(c)) {
                boolean rightConnects = (i > 0) && connectsToLeft(text.charAt(i - 1));
                boolean leftConnects = (i < text.length() - 1) && connectsToRight(text.charAt(i + 1));
                
                // For Lam-Alef ligature
                if (c == 0x0644 && i < text.length() - 1) { // Lam
                    char next = text.charAt(i + 1);
                    int ligatureIso = 0, ligatureFin = 0;
                    if (next == 0x0622) { ligatureIso = 0xFEF5; ligatureFin = 0xFEF6; } // Alef Madda
                    else if (next == 0x0623) { ligatureIso = 0xFEF7; ligatureFin = 0xFEF8; } // Alef Hamza Above
                    else if (next == 0x0625) { ligatureIso = 0xFEF9; ligatureFin = 0xFEFA; } // Alef Hamza Below
                    else if (next == 0x0627) { ligatureIso = 0xFEFB; ligatureFin = 0xFEFC; } // Alef
                    
                    if (ligatureIso != 0) {
                        out[i] = (char) (rightConnects ? ligatureFin : ligatureIso);
                        out[i+1] = 0xFEFF; // Zero Width No-Break Space (placeholder)
                        i++;
                        continue;
                    }
                }

                char[] f = forms.get(c);
                if (rightConnects && leftConnects) {
                    out[i] = f[MED];
                } else if (rightConnects) {
                    out[i] = f[FIN];
                } else if (leftConnects) {
                    out[i] = f[INI];
                } else {
                    out[i] = f[ISO];
                }
            } else {
                out[i] = c;
            }
        }
        
        // Remove placeholders used for ligatures
        StringBuilder sb = new StringBuilder();
        for (char c : out) {
            if (c != 0xFEFF) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
