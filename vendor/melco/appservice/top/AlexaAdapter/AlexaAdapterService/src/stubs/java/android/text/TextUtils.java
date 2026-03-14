/**
 * @file        TextUtils.java
 * Class used to stub the TextUtils for testing.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package android.text;

/**
 * Mock class for TextUtils unit test.
 */
public class TextUtils {

    private TextUtils() {
    }

    /**
     * Method to check if string is empty or not.
     * @param str : string.
     * @return true of string is empty.
     */
    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }
}
