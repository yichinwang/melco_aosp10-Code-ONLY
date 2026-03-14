package android.text;

public class TextUtils {
    public static boolean equals(CharSequence s1, CharSequence s2) {
        return (s1 != null && s1.equals(s2)) || s1 == s2;
    }

    public static boolean isEmpty(CharSequence s1) {
        return s1 == null || s1.length() == 0;
    }

    public static String emptyIfNull(String str) {
        return str == null ? "" : str;
    }
}
