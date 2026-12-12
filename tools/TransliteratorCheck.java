package com.nijatva.keyboard;

/**
 * A plain JVM check for the transliterator — no device, no Gradle, no Android SDK.
 *
 * <pre>
 * javac -d /tmp/tc app/src/main/java/com/nijatva/keyboard/Transliterator.java \
 *       tools/TransliteratorCheck.java
 * java -cp /tmp/tc com.nijatva.keyboard.TransliteratorCheck
 * </pre>
 *
 * Prints one line per case and exits non-zero when anything regresses, so it can be
 * dropped straight into CI later.
 */
public final class TransliteratorCheck {

    private static int failures;

    public static void main(String[] args) {
        check("namaste", "नमस्ते");
        check("bharat", "भरत");
        check("dhanyavaad", "धन्यवाद");
        check("chandra", "चंद्र");
        check("hindi", "हिंदि");
        check("kya", "क्य");
        check("raam", "राम");
        check("ram", "रम");
        check("meraa", "मेरा");
        check("hai", "है");
        check("aap", "आप");
        check("delhi", "देल्हि");
        check("theek", "थीक");
        check("accha", "अच्च");
        check("sanskrit", "संस्क्रित");
        check("sanskRRit", "संस्कृत");
        check("vidyalaya", "विद्यलय");
        check("T", "ट");
        check("D", "ड");
        check("N", "ण");
        check("S", "ष");
        check("R", "ड़");
        check("Th", "ठ");
        check("ksh", "क्ष");
        check("jny", "ज्ञ");
        check("shr", "श्र");
        check("tr", "त्र");
        check("M", "ं");

        candidates("main", "मैं");
        candidates("mera", "मेरा");
        candidates("kya", "क्या");

        System.out.println(failures == 0
                ? "all transliterator cases pass"
                : failures + " case(s) failed");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void check(String roman, String expected) {
        String actual = Transliterator.convert(roman);
        report(roman, expected, actual);
    }

    /** The strip must offer the expected reading, not necessarily as the first chip. */
    private static void candidates(String roman, String expected) {
        for (String candidate : Transliterator.candidates(roman)) {
            if (candidate.equals(expected)) {
                System.out.println("ok    " + roman + " offers " + expected);
                return;
            }
        }
        failures++;
        System.out.println("FAIL  " + roman + " does not offer " + expected);
    }

    private static void report(String roman, String expected, String actual) {
        if (expected.equals(actual)) {
            System.out.println("ok    " + roman + " → " + actual);
        } else {
            failures++;
            System.out.println("FAIL  " + roman + " → " + actual + " (expected " + expected + ")");
        }
    }

    private TransliteratorCheck() {
    }
}
