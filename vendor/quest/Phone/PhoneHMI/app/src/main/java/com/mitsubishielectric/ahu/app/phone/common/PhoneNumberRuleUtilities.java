/**
 * @file      PhoneNumberRuleUtilities.java
 * @brief     Class for storing phone number rule functions
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Pramod PM
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class PhoneNumberRuleUtilities {

    /**
     * String constant to show the regex format for whitespace between strings.
     */
    public static final String REGEX_FORMAT_FOR_WHITESPACE = "\\s+";

    /**
     * String constant to show the replacement format for whitespace between strings.
     */
    public static final String REPLACEMENT_FORMAT_FOR_WHITESPACE = "";

    /**
     * String constant for symbol - (hyphen)
     */
    public static final String HYPHEN = "-";

    /**
     * String constant to show the replacement format for hyphen between strings.
     */
    public static final String REPLACEMENT_FORMAT_FOR_HYPHEN = "";

    /**
     * Numerical constants for number format check
     */
    public static final int EIGHT_SIX_THREE = 863;
    public static final int EIGHT_SIX_NINE = 869;
    public static final int ONE_TWO_ZERO = 120;
    public static final int ONE_NINE_ZERO = 190;
    public static final int ZERO_ONE_ZERO = 10;
    public static final int ZERO_NINE_ZERO = 90;
    public static final int ZERO_SEVEN_ZERO = 70;

    /**
     * String constants for number format check
     */
    public static final String STR_FOUR_HUNDREAD = "400";
    public static final String STR_EIGHT_HUNDREAD = "800";
    public static final String STR_ZERO = "0";
    public static final String STR_ONE = "1";
    public static final String STR_TWO = "2";
    public static final String STR_THREE = "3";
    public static final String STR_FOUR = "4";
    public static final String STR_FIVE = "5";
    public static final String STR_SIX = "6";
    public static final String STR_SEVEN = "7";
    public static final String STR_EIGHT = "8";
    public static final String STR_NINE = "9";
    public static final String STR_ZERO_ZERO = "00";
    public static final String STR_ZERO_ONE = "01";
    public static final String STR_ZERO_TWO = "02";
    public static final String STR_ZERO_THREE = "03";
    public static final String STR_ZERO_FOUR = "04";
    public static final String STR_ZERO_FIVE = "05";
    public static final String STR_ZERO_SIX = "06";
    public static final String STR_ZERO_SEVEN = "07";
    public static final String STR_ZERO_EIGHT = "08";
    public static final String STR_ZERO_NINE = "09";
    public static final String STR_PLUS_EIGHT_SIX_FOUR_ZER0_ZERO = "+86400";
    public static final String STR_PLUS_EIGHT_SIX_ONE = "+861";
    public static final String STR_PLUS_EIGHT_SIX_TWO = "+862";
    public static final String STR_PLUS = "+";
    public static final String STR_ZERO_ZERO_ZERO = "000";
    public static final String STR_ZERO_ZERO_SEVEN = "007";
    public static final String STR_ZERO_ZERO_THREE = "003";
    public static final String STR_ZERO_ZERO_THIRTEEN = "013";
    public static final String STR_ZERO_ZERO_FOURTEEN = "014";
    public static final String STR_ZERO_FIVE_SEVEN_ZERO = "0570";
    public static final String STR_ZERO_NINE_NINE_ZERO = "0990";
    public static final String STR_ZERO_TWO_TWO_ZERO = "0220";
    public static final String STR_ZERO_FOUR_EIGHT_ZERO = "0480";
    public static final String STR_ZERO_FIVE_FIVE_ZERO = "0550";
    public static final String STR_ZERO_SEVEN_FOUR_ZERO = "0740";
    public static final String STR_ZERO_TWO_EIGHT_ZERO = "0280";
    public static final String STR_ZERO_NINE_ZERO = "090";
    public static final String STR_ZERO_EIGHT_ZERO = "080";
    public static final String STR_ZERO_EIGHT_ZERO_ZERO = "0800";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * @brief Constructor for PhoneNumberRuleUtilities.
     */
    private PhoneNumberRuleUtilities() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * @brief Get china rule hyphenated phone number in dialpad
     * @param inputNumber : Input phone number
     * @return String : Hyphenated phone number
     */
    public static String getChinaNumberFormatDialpad(String inputNumber, boolean isFromDialpad) {
        TraceLog.entryLog();
        String processedNumber;
        if (inputNumber != null && !inputNumber.isEmpty()) {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_CHINA,
                    "getChinaNumberFormat input number : " + inputNumber);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "------CHINA NUMBER DIALING---------");
            inputNumber = inputNumber.replaceAll(HYPHEN, REPLACEMENT_FORMAT_FOR_HYPHEN);
            processedNumber = inputNumber.replaceAll(REGEX_FORMAT_FOR_WHITESPACE,
                    REPLACEMENT_FORMAT_FOR_WHITESPACE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Input Number : " + inputNumber);
            if ((inputNumber.startsWith(STR_FOUR_HUNDREAD) || inputNumber.startsWith(STR_EIGHT_HUNDREAD))) {
                //Hyphen rule for the input numbers starts with 400 or 800
                StringBuilder builder = new StringBuilder();
                if (inputNumber.length() > PhoneHmiConstants.CONSTANT_SIX
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_ELEVEN) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                } else if (inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_SEVEN) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                } else {
                    builder.append(inputNumber);
                }
                processedNumber = builder.toString();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 6 : " + processedNumber);
            } else if (inputNumber.startsWith(STR_ONE)) {
                //Hyphen rule for the input numbers starts with 1
                StringBuilder builder = new StringBuilder();
                if (inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_TWELVE) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                } else if (inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_EIGHT) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                } else {
                    builder.append(inputNumber);
                }
                processedNumber = builder.toString();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 7 : " + processedNumber);
            } else if ((inputNumber.startsWith(STR_ZERO_ONE) || inputNumber.startsWith(STR_ZERO_TWO))
                    && inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE
                    && inputNumber.length() < PhoneHmiConstants.CONSTANT_TWELVE) {
                //Hyphen rule for the input numbers starts with 01 or 02
                StringBuilder builder = new StringBuilder();
                builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                        PhoneHmiConstants.CONSTANT_THREE));
                builder.append((HYPHEN));
                builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                processedNumber = builder.toString();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 8 : " + processedNumber);
            } else if ((inputNumber.startsWith(STR_ZERO_THREE) || inputNumber.startsWith(STR_ZERO_FOUR)
                    || inputNumber.startsWith(STR_ZERO_FIVE) || inputNumber.startsWith(STR_ZERO_SIX)
                    || inputNumber.startsWith(STR_ZERO_SEVEN) || inputNumber.startsWith(STR_ZERO_EIGHT)
                    || inputNumber.startsWith(STR_ZERO_NINE)) && inputNumber.length() > PhoneHmiConstants.CONSTANT_FOUR
                    && inputNumber.length() < PhoneHmiConstants.CONSTANT_THIRTEEN) {
                //Hyphen rule for the input numbers starts with 03 to 09
                StringBuilder builder = new StringBuilder();
                builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                        PhoneHmiConstants.CONSTANT_FOUR));
                builder.append((HYPHEN));
                builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                processedNumber = builder.toString();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 9 : " + processedNumber);
            } else if (inputNumber.startsWith(STR_PLUS_EIGHT_SIX_FOUR_ZER0_ZERO)
                    && inputNumber.length() == PhoneHmiConstants.CONSTANT_THIRTEEN) {
                //Hyphen rule for the input numbers starts with +86400
                if (!isFromDialpad) {
                    //This rule not applicable to keypad
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_SIX,
                            PhoneHmiConstants.CONSTANT_NINE));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_NINE));
                    processedNumber = builder.toString();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 1 : " + processedNumber);
                }
            } else if ((inputNumber.startsWith(STR_PLUS_EIGHT_SIX_ONE)
                    || inputNumber.startsWith(STR_PLUS_EIGHT_SIX_TWO))
                    && inputNumber.length() == PhoneHmiConstants.CONSTANT_THIRTEEN) {
                //Hyphen rule for the input numbers starts with +861 or +862
                if (!isFromDialpad) {
                    //This rule not applicable to keypad
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_FIVE));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FIVE));
                    processedNumber = builder.toString();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 2 : " + processedNumber);
                } else {
                    //Do nothing
                }
            } else if (inputNumber.length() == PhoneHmiConstants.CONSTANT_THIRTEEN) {
                //Hyphen rule for the input numbers starts with +863 to +869
                if (!isFromDialpad) {
                    //This rule not applicable to keypad
                    int startLimit = EIGHT_SIX_THREE;
                    while (startLimit <= EIGHT_SIX_NINE) {
                        String key = STR_PLUS + startLimit;
                        if (inputNumber.startsWith(key)) {
                            StringBuilder builder = new StringBuilder();
                            builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                    PhoneHmiConstants.CONSTANT_THREE));
                            builder.append((HYPHEN));
                            builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                                    PhoneHmiConstants.CONSTANT_SIX));
                            builder.append(HYPHEN);
                            builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                            processedNumber = builder.toString();
                            break;
                        }
                        startLimit++;
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 3 : " + processedNumber);
                }
            } else if (inputNumber.startsWith(STR_PLUS_EIGHT_SIX_ONE)
                    && inputNumber.length() == PhoneHmiConstants.CONSTANT_FOURTEEN) {
                //Hyphen rule for the input numbers starts with +861 and length is 14
                if (!isFromDialpad) {
                    //This rule not applicable to keypad
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_SIX,
                            PhoneHmiConstants.CONSTANT_TEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_TEN));
                    processedNumber = builder.toString();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 4 : " + processedNumber);
                }
            } else if (inputNumber.length() == PhoneHmiConstants.CONSTANT_FOURTEEN && !isFromDialpad) {
                //Hyphen rule for the input numbers starts with +863 to +869 and length is 14
                //This rule not applicable to keypad
                int startLimit = EIGHT_SIX_THREE;
                while (startLimit <= EIGHT_SIX_NINE) {
                    String key = STR_PLUS + startLimit;
                    if (inputNumber.startsWith(key)) {
                        StringBuilder builder = new StringBuilder();
                        builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_THREE));
                        builder.append((HYPHEN));
                        builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                                PhoneHmiConstants.CONSTANT_SIX));
                        builder.append(HYPHEN);
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                        processedNumber = builder.toString();
                        break;
                    }
                    startLimit++;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Condition 5 : " + processedNumber);
            } else {
                //Do nothing
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "China phone number is " + processedNumber);
        } else {
            processedNumber = "";
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_CHINA,
                    "inputNumber Null oe empty");
        }
        TraceLog.exitLog();
        sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_CHINA,
                "getChinaNumberFormat output number : " + processedNumber);
        return processedNumber;
    }

    /**
     * @brief Get korean rule hyphenated phone number dialing
     * @param inputNumber : Input phone number
     * @return String : Hyphenated phone number
     */
    public static String getKoreanNumberFormatDialpad(String inputNumber) {
        TraceLog.entryLog();
        String processedNumber;
        if (inputNumber != null && !inputNumber.isEmpty()) {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_KOREA,
                    "getKoreaNumberFormat input number : " + inputNumber);
            inputNumber = inputNumber.replaceAll(HYPHEN, REPLACEMENT_FORMAT_FOR_HYPHEN);
            processedNumber = inputNumber.replaceAll(REGEX_FORMAT_FOR_WHITESPACE,
                    REPLACEMENT_FORMAT_FOR_WHITESPACE);
            if (inputNumber.startsWith(STR_TWO) || inputNumber.startsWith(STR_THREE) || inputNumber.startsWith(STR_FOUR)
                    || inputNumber.startsWith(STR_FIVE) || inputNumber.startsWith(STR_SIX)
                    || inputNumber.startsWith(STR_SEVEN) || inputNumber.startsWith(STR_EIGHT)
                    || inputNumber.startsWith(STR_NINE)) {
                //Hyphen rule for the input numbers (Local korean numbers) starts with 2 to 9
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_EIGHT) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_EIGHT
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }

            } else if (inputNumber.startsWith(STR_ZERO_ZERO_ZERO)) {
                TraceLog.log("Starts with 0 " + processedNumber);
                //No hyphen rule for the input numbers starts with 000
            } else if (inputNumber.startsWith(STR_ZERO_ZERO) || inputNumber.startsWith(STR_ZERO_ONE)) {
                //Hyphen rule for the input numbers starts with 00 or 01
                if (inputNumber.startsWith(STR_ZERO_ZERO_THREE) || inputNumber.startsWith(STR_ZERO_ZERO_SEVEN)
                        || inputNumber.startsWith(STR_ZERO_ZERO_THIRTEEN)
                        || inputNumber.startsWith(STR_ZERO_ZERO_FOURTEEN)) {
                    //Hyphen rule for the input numbers starts with 003, 007, 013, 014
                    if (inputNumber.length() == PhoneHmiConstants.CONSTANT_THIRTEEN) {
                        StringBuilder builder = new StringBuilder();
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_FIVE));
                        builder.append((HYPHEN));
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FIVE,
                                PhoneHmiConstants.CONSTANT_NINE));
                        builder.append(HYPHEN);
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_NINE));
                        processedNumber = builder.toString();
                    } else if ((inputNumber.length() == PhoneHmiConstants.CONSTANT_TWELVE)
                            || (inputNumber.length() > PhoneHmiConstants.CONSTANT_EIGHT
                            && inputNumber.length() < PhoneHmiConstants.CONSTANT_TWELVE)) {
                        StringBuilder builder = new StringBuilder();
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_FIVE));
                        builder.append((HYPHEN));
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FIVE,
                                PhoneHmiConstants.CONSTANT_EIGHT));
                        builder.append(HYPHEN);
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_EIGHT));
                        processedNumber = builder.toString();
                    } else if (inputNumber.length() > PhoneHmiConstants.CONSTANT_FIVE
                            && inputNumber.length() < PhoneHmiConstants.CONSTANT_NINE) {
                        StringBuilder builder = new StringBuilder();
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                                PhoneHmiConstants.CONSTANT_FIVE));
                        builder.append((HYPHEN));
                        builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FIVE));
                        processedNumber = builder.toString();
                    } else {
                        //Do nothing
                    }

                } else if (inputNumber.length() == PhoneHmiConstants.CONSTANT_ELEVEN) {
                    //Hyphen rule for the input numbers starts with 001, 002, 004, 005, 006, 008, 009
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if ((inputNumber.length() == PhoneHmiConstants.CONSTANT_TEN)
                        || (inputNumber.length() > PhoneHmiConstants.CONSTANT_SIX
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_TEN)) {
                    //Hyphen rule for the input numbers starts with 001, 002, 004, 005, 006, 008, 009
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE
                        && inputNumber.length() < PhoneHmiConstants.CONSTANT_SEVEN) {
                    //Hyphen rule for the input numbers starts with 001, 002, 004, 005, 006, 008, 009
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if (inputNumber.startsWith(STR_ZERO_TWO)) {
                //Hyphen rule for the input numbers starts with 02
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_TEN) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_TWO));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_TWO,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_TEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_FIVE) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_TWO));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_TWO,
                            PhoneHmiConstants.CONSTANT_FIVE));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FIVE));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_SIX
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_TWO) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_TWO));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_TWO));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if (inputNumber.startsWith(STR_ZERO)) {
                //Hyphen rule for the input numbers starts with 03 to 09
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_ELEVEN) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_ELEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SIX) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_SEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if (inputNumber.startsWith(STR_ONE)) {
                //Hyphen rule for the input numbers starts with 1
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_TWELVE) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR,
                            PhoneHmiConstants.CONSTANT_EIGHT));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_EIGHT));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_TWELVE
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() < PhoneHmiConstants.CONSTANT_EIGHT
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_FOUR) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing.
                }
            } else {
                //Do nothing.
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Korean phone number is " + processedNumber);
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_KOREA,
                    "getKoreaNumberFormat output number : " + processedNumber);
        } else {
            processedNumber = "";
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_KOREA,
                    "inputNumber is null or empty");
        }
        TraceLog.exitLog();
        return processedNumber;
    }

    /**
     * @brief Get japan rule hyphenated phone number dialing
     * @param inputNumber : Input phone number
     * @return String Hyphenated phone number
     */
    public static String getJapanNumberFormatDialpad(String inputNumber) {
        TraceLog.entryLog();
        String processedNumber;
        if (inputNumber != null && !inputNumber.isEmpty()) {
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_JAPAN,
                    "getJapanNumberFormat input number : " + inputNumber);
            inputNumber = inputNumber.replaceAll(HYPHEN, REPLACEMENT_FORMAT_FOR_HYPHEN);
            processedNumber = inputNumber.replaceAll(REGEX_FORMAT_FOR_WHITESPACE,
                    REPLACEMENT_FORMAT_FOR_WHITESPACE);
            if ((inputNumber.startsWith(STR_ZERO_TWO_EIGHT_ZERO) || inputNumber.startsWith(STR_ZERO_SEVEN_FOUR_ZERO)
                    || inputNumber.startsWith(STR_ZERO_FIVE_FIVE_ZERO)
                    || inputNumber.startsWith(STR_ZERO_FOUR_EIGHT_ZERO)
                    || inputNumber.startsWith(STR_ZERO_TWO_TWO_ZERO))) {
                //Hyphen rule for the input numbers starts with 0280, 0740, 0550, 0480, 0220
                StringBuilder builder = new StringBuilder();
                if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_TEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SIX) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_FOUR,
                            PhoneHmiConstants.CONSTANT_SIX));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SIX));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_SIX
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_FOUR) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if ((inputNumber.startsWith(STR_ZERO_NINE_NINE_ZERO)
                    || inputNumber.startsWith(STR_ZERO_FIVE_SEVEN_ZERO))) {
                //Hyphen rule for the input numbers starts with 0990, 0570
                StringBuilder builder = new StringBuilder();
                if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_TEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_FOUR,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_SEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_FOUR) {
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing.
                }
            } else if (inputNumber.startsWith(STR_ZERO_EIGHT_ZERO_ZERO)) {
                //Hyphen rule for the input numbers starts with 0800
                if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_ELEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_FOUR,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_SEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_FOUR) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_FOUR));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_FOUR));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if (inputNumber.startsWith(STR_ZERO_EIGHT_ZERO) || inputNumber.startsWith(STR_ZERO_NINE_ZERO)) {
                //Hyphen rule for the input numbers starts with 080, 090
                if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_ELEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append((HYPHEN));
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                            PhoneHmiConstants.CONSTANT_SEVEN));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                    processedNumber = builder.toString();
                } else if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_SEVEN
                        && inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE) {
                    StringBuilder builder = new StringBuilder();
                    builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                            PhoneHmiConstants.CONSTANT_THREE));
                    builder.append(HYPHEN);
                    builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                    processedNumber = builder.toString();
                } else {
                    //Do nothing
                }
            } else if (inputNumber.startsWith(STR_ZERO)) {
                int flag = 0;
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_TEN) {
                    //Hyphen rule for the input numbers starts with 0120 to 0190 and length 10
                    int startIndex = ONE_TWO_ZERO;
                    while (startIndex <= ONE_NINE_ZERO) {
                        String key = PhoneHmiConstants.CONSTANT_ZERO + "" + startIndex;
                        if (inputNumber.startsWith(key)) {
                            StringBuilder strBuilder = new StringBuilder();
                            strBuilder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                    PhoneHmiConstants.CONSTANT_FOUR));
                            strBuilder.append((HYPHEN));
                            strBuilder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_FOUR,
                                    PhoneHmiConstants.CONSTANT_SEVEN));
                            strBuilder.append((HYPHEN));
                            strBuilder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                            processedNumber = strBuilder.toString();
                            flag++;
                            break;
                        }
                        startIndex++;
                    }
                }
                if (inputNumber.length() == PhoneHmiConstants.CONSTANT_ELEVEN) {
                    //Hyphen rule for the input numbers starts with 010 to 070 and length eleven
                    int startIndex = ZERO_ONE_ZERO;
                    while (startIndex <= ZERO_SEVEN_ZERO) {
                        String key = PhoneHmiConstants.CONSTANT_ZERO + "" + startIndex;
                        if (inputNumber.startsWith(key)) {
                            StringBuilder strBuilder = new StringBuilder();
                            strBuilder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                    PhoneHmiConstants.CONSTANT_THREE));
                            strBuilder.append((HYPHEN));
                            strBuilder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                                    PhoneHmiConstants.CONSTANT_SEVEN));
                            strBuilder.append((HYPHEN));
                            strBuilder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                            processedNumber = strBuilder.toString();
                            flag++;
                            break;
                        }
                        startIndex++;
                    }
                }
                if (flag == PhoneHmiConstants.CONSTANT_ZERO) {
                    //Hyphen rule for the input numbers starts with 010 to 070
                    int startIndex = ZERO_ONE_ZERO;
                    while (startIndex <= ZERO_SEVEN_ZERO) {
                        String key = PhoneHmiConstants.CONSTANT_ZERO + "" + startIndex;
                        if (inputNumber.startsWith(key)) {
                            StringBuilder builder = new StringBuilder();
                            if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_ELEVEN
                                    && inputNumber.length() > PhoneHmiConstants.CONSTANT_SEVEN) {
                                builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                        PhoneHmiConstants.CONSTANT_THREE));
                                builder.append((HYPHEN));
                                builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_THREE,
                                        PhoneHmiConstants.CONSTANT_SEVEN));
                                builder.append(HYPHEN);
                                builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_SEVEN));
                                processedNumber = builder.toString();
                            } else if (inputNumber.length() <= PhoneHmiConstants.CONSTANT_SEVEN
                                    && inputNumber.length() > PhoneHmiConstants.CONSTANT_THREE) {
                                builder.append(inputNumber.subSequence(PhoneHmiConstants.CONSTANT_ZERO,
                                        PhoneHmiConstants.CONSTANT_THREE));
                                builder.append((HYPHEN));
                                builder.append(inputNumber.substring(PhoneHmiConstants.CONSTANT_THREE));
                                processedNumber = builder.toString();
                            } else {
                                //Do nothing
                            }
                            break;
                        }
                        startIndex++;
                    }
                }
            } else {
                //Do nothing.
            }
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_JAPAN,
                    "getJapanNumberFormat output number : " + processedNumber);
        } else {
            processedNumber = "";
            sLogUtility.warn(PhoneHmiLogIds.PHONE_UTILITIES_PHONE_NUMBER_FOR_JAPAN,
                    "inputNumber is null or empty");
        }
        TraceLog.exitLog();
        return processedNumber;
    }
}
