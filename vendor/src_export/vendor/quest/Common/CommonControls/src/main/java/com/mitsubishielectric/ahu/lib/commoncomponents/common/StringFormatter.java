/**
 * @file        StringFormatter.java
 * @brief       This Class a helper class to do String formatting operation common to all module.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.common;

import java.util.Locale;

/**
 * @brief : This Class a helper class to do String formatting operation common to all module.
 */
public class StringFormatter {

    /**
     * This special character combination will be the letter for pop up when the first character
     * is special character.
     */
    public static final String SPECIAL_LETTER_POP_UP_CHARACTER = "!#;";
    /**
     * Constant variable for the string 'The'
     */
    public static final String THE = "The";
    /**
     * First character index
     */
    public static final int FIRST_CHARACTER = 0;
    /**
     * First character index
     */
    public static final int CHARACTER_AFTER_REMOVING_THE = 1;

    private StringFormatter() {
    }

    /**
     * @brief : This method will return the letter pop up text with or without removing the
     *          leading 'the' article from the inputText based on the value of 'isFilterRequired'.
     * @param unFormattedText : The string that has to be formatted
     * @param isFilterRequired : Filtering the article 'the' required or not, true-remove 'the',
     *                           false-not remove 'the'
     * @return : String -Formatted String
     */
    public static String filterPopUpText(String unFormattedText, boolean isFilterRequired) {
        String formattedText = "";
        if (null != unFormattedText && !unFormattedText.isEmpty()) {
            if (isFilterRequired) {
                formattedText = formatTextExcludingThe(unFormattedText);
            } else {
                formattedText = formatText(unFormattedText);
            }
        }
        return formattedText;
    }

    /**
     * @brief : This method will return the letter pop up text after formatting the unFormattedText
     *          if the first character of the unFormattedText is alphabet or digit, first
     *          character will be returned.Else return value is '!#;'.
     * @param unFormattedText : The string that has to be formatted
     * @return : String -Formatted String
     */
    private static String formatText(String unFormattedText) {
        String formattedText = "";
        if (null != unFormattedText && !unFormattedText.trim().isEmpty()) {
            char firstChar = unFormattedText.trim().charAt(FIRST_CHARACTER);
            if (Character.isLetterOrDigit(firstChar)) {
                formattedText = String.valueOf(firstChar);
            } else {
                formattedText = SPECIAL_LETTER_POP_UP_CHARACTER;
            }
        } else {
            formattedText = SPECIAL_LETTER_POP_UP_CHARACTER;
        }
        return formattedText.toUpperCase(Locale.ENGLISH);
    }

    /**
     * @brief : This method will return the letter pop up text after removing the
     *          leading 'the' article from the inputText.
     * @param inputText : The string that has to be formatted
     * @return : String- if the input String containing leading 'the' article, and the next
     *           character will be the output string
     */
    private static String formatTextExcludingThe(String inputText) {
        String formattedText = "";
        String[] splitStrings = inputText.trim().split("\\s+");
        if (splitStrings.length > 0 && splitStrings[FIRST_CHARACTER].equalsIgnoreCase(THE)) {
            formattedText = formatText(splitStrings[CHARACTER_AFTER_REMOVING_THE]);
        } else {
            formattedText = formatText(inputText);
        }
        return formattedText;
    }
}
