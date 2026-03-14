/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    PhoneNumberFormat.java
/// @brief   Phone number format
/// @details  used to format phone number
/// @version 1.0
/// @author  zhangjw
/// @date    2021-2-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2021-2-19            zhangjw         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import android.content.Context;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.AsYouTypeFormatter;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.HashMap;

public class PhoneNumberFormat {

    private static String TAG = "PhoneUtilities";

    /**
     * Constants contains default country code.
     */
    public static final int DEFAULT_COUNTRY_CODE = 100;

    /**
     * PhoneNumberFormat singleton object.
     */
    private static PhoneNumberFormat mInstance;

    /**
     * HashMap stores the country codes and corresponding regioncodes.
     */
    private final HashMap<Integer, String> mHashMapCountryIsoCodes;

    /**
     * Context(Android App object).
     */
    private Context mContext;

    /**
     * @param context : context.
     */
    private PhoneNumberFormat(Context context) {
        mContext = context;
        mHashMapCountryIsoCodes = getCountryCodes();
    }

    /**
     * @param context : context.
     * @return : PhoneNumberFormat.
     */
    public static synchronized PhoneNumberFormat getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new PhoneNumberFormat(context);
        }
        return mInstance;
    }

    /**
     * @brief Method which used to format the contact number according to the market area by asyoutype format.
     * @param countryCode : country code.
     * @param contactNumber : contact number to be formatted according to the market area.
     * @return String : contact number after formatting in asyoutype format.
     */
    public String getAsYouTypeNumberFormatForRegion(int countryCode, String contactNumber) {
        String countryIsoCode = getIsoCodeFormCountryCode(countryCode);
        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        AsYouTypeFormatter formatter = phoneUtil.getAsYouTypeFormatter(countryIsoCode);
        String asYouTypeformattedNumber = "";
        if (contactNumber != null && contactNumber.length() > 0) {
            try {
                for (int i = 0; i < contactNumber.length(); i++) {
                    asYouTypeformattedNumber = formatter.inputDigit(contactNumber.charAt(i));
                }
                formatter.clear();
            } catch (Exception exception) {
                asYouTypeformattedNumber = contactNumber;
                LogUtil.error(TAG, "error:" + exception);
            }
        }
        return asYouTypeformattedNumber;
    }

    /**
     * @brief Method to get ISO code from country code.
     * @param countryCode :respresents the country code
     * @return String : returns iso based on the country code
     */
    public String getIsoCodeFormCountryCode(int countryCode) {
        String countryIsoCode = "";
        HashMap<Integer, String> countryIsoCodesMap = mHashMapCountryIsoCodes;
        if (countryCode != -1) {
            if (countryIsoCodesMap.containsKey(countryCode)) {
                countryIsoCode = countryIsoCodesMap.get(countryCode);
            } else {
                LogUtil.error(TAG, "this is wrong countryCode will return default country code");
                countryIsoCode = countryIsoCodesMap.get(DEFAULT_COUNTRY_CODE);
            }
        } else {
            countryIsoCode = countryIsoCodesMap.get(DEFAULT_COUNTRY_CODE);
        }
        return countryIsoCode;
    }

    /**
     * @brief Method to set and return hashmap of country and iso code.
     * @return HashMap : returns hashmap of country and iso codes.
     */

    private HashMap<Integer, String> getCountryCodes() {
        HashMap<Integer, String> hashMapCountryCodes = new HashMap<>();
        hashMapCountryCodes.put(211, "AR");
        hashMapCountryCodes.put(10, "AU");
        hashMapCountryCodes.put(129, "AT");
        hashMapCountryCodes.put(18, "BH");
        hashMapCountryCodes.put(21, "BE");
        hashMapCountryCodes.put(25, "BO");
        hashMapCountryCodes.put(15, "BR");
        hashMapCountryCodes.put(32, "BG");
        hashMapCountryCodes.put(4, "CA");
        hashMapCountryCodes.put(45, "CL");
        hashMapCountryCodes.put(16, "CN");
        hashMapCountryCodes.put(47, "CO");
        hashMapCountryCodes.put(50, "CR");
        hashMapCountryCodes.put(51, "HR");
        hashMapCountryCodes.put(54, "CY");
        hashMapCountryCodes.put(55, "CZ");
        hashMapCountryCodes.put(56, "DK");
        hashMapCountryCodes.put(59, "DR");
        hashMapCountryCodes.put(60, "EC");
        hashMapCountryCodes.put(62, "SV");
        hashMapCountryCodes.put(65, "EE");
        hashMapCountryCodes.put(70, "FI");
        hashMapCountryCodes.put(71, "FR");
        hashMapCountryCodes.put(7, "DE");
        hashMapCountryCodes.put(80, "GR");
        hashMapCountryCodes.put(85, "GT");
        hashMapCountryCodes.put(90, "HN");
        hashMapCountryCodes.put(91, "HK");
        hashMapCountryCodes.put(92, "HU");
        hashMapCountryCodes.put(94, "IN");
        hashMapCountryCodes.put(98, "IE");
        hashMapCountryCodes.put(99, "IL");
        hashMapCountryCodes.put(100, "IT");
        hashMapCountryCodes.put(6, "JP");
        hashMapCountryCodes.put(108, "KW");
        hashMapCountryCodes.put(111, "LV");
        hashMapCountryCodes.put(112, "LB");
        hashMapCountryCodes.put(116, "LT");
        hashMapCountryCodes.put(220, "LU");
        hashMapCountryCodes.put(9, "MY");
        hashMapCountryCodes.put(123, "MT");
        hashMapCountryCodes.put(14, "MX");
        hashMapCountryCodes.put(140, "NL");
        hashMapCountryCodes.put(143, "NZ");
        hashMapCountryCodes.put(144, "NI");
        hashMapCountryCodes.put(148, "NO");
        hashMapCountryCodes.put(149, "OM");
        hashMapCountryCodes.put(151, "PA");
        hashMapCountryCodes.put(153, "PY");
        hashMapCountryCodes.put(154, "PE");
        hashMapCountryCodes.put(157, "PL");
        hashMapCountryCodes.put(158, "PT");
        hashMapCountryCodes.put(159, "PR");
        hashMapCountryCodes.put(176, "KR");
        hashMapCountryCodes.put(161, "RO");
        hashMapCountryCodes.put(162, "RU");
        hashMapCountryCodes.put(165, "SA");
        hashMapCountryCodes.put(170, "SG");
        hashMapCountryCodes.put(171, "SK");
        hashMapCountryCodes.put(172, "SI");
        hashMapCountryCodes.put(175, "ZA");
        hashMapCountryCodes.put(177, "ES");
        hashMapCountryCodes.put(187, "SE");
        hashMapCountryCodes.put(8, "CH");
        hashMapCountryCodes.put(190, "TW");
        hashMapCountryCodes.put(193, "TH");
        hashMapCountryCodes.put(198, "TR");
        hashMapCountryCodes.put(204, "AE");
        hashMapCountryCodes.put(5, "GB");
        hashMapCountryCodes.put(2, "US");
        hashMapCountryCodes.put(207, "UY");
        hashMapCountryCodes.put(13, "VE");
        hashMapCountryCodes.put(0, "00");
        hashMapCountryCodes.put(206, "AL");
        hashMapCountryCodes.put(3, "DZ");
        hashMapCountryCodes.put(39, "AS");
        hashMapCountryCodes.put(205, "AD");
        hashMapCountryCodes.put(103, "AO");
        hashMapCountryCodes.put(77, "AI");
        hashMapCountryCodes.put(188, "AQ");
        hashMapCountryCodes.put(120, "AG");
        hashMapCountryCodes.put(95, "AM");
        hashMapCountryCodes.put(12, "AW");
        hashMapCountryCodes.put(28, "AZ");
        hashMapCountryCodes.put(46, " PT");
        hashMapCountryCodes.put(61, "BS");
        hashMapCountryCodes.put(19, "BB");
        hashMapCountryCodes.put(20, "BY");
        hashMapCountryCodes.put(22, "BZ");
        hashMapCountryCodes.put(23, "BJ");
        hashMapCountryCodes.put(24, "BM");
        hashMapCountryCodes.put(36, "BT");
        hashMapCountryCodes.put(26, "BA");
        hashMapCountryCodes.put(27, "BW");
        hashMapCountryCodes.put(29, "IO");
        hashMapCountryCodes.put(30, "VG");
        hashMapCountryCodes.put(31, "BN");
        hashMapCountryCodes.put(33, "BF");
        hashMapCountryCodes.put(34, "MM");
        hashMapCountryCodes.put(35, "BI");
        hashMapCountryCodes.put(37, "KH");
        hashMapCountryCodes.put(38, "CM");
        hashMapCountryCodes.put(40, "ES");
        hashMapCountryCodes.put(41, "CV");
        hashMapCountryCodes.put(42, "KY");
        hashMapCountryCodes.put(43, "CF");
        hashMapCountryCodes.put(53, "EA");
        hashMapCountryCodes.put(44, "TD");
        hashMapCountryCodes.put(48, "KM");
        hashMapCountryCodes.put(49, "CD");
        hashMapCountryCodes.put(52, "CU");
        hashMapCountryCodes.put(58, "DM");
        hashMapCountryCodes.put(17, "EG");
        hashMapCountryCodes.put(63, "GQ");
        hashMapCountryCodes.put(64, "ER");
        hashMapCountryCodes.put(66, "ET");
        hashMapCountryCodes.put(67, "FO");
        hashMapCountryCodes.put(68, "FK");
        hashMapCountryCodes.put(69, "FJ");
        hashMapCountryCodes.put(72, "GF");
        hashMapCountryCodes.put(73, "PF");
        hashMapCountryCodes.put(74, "GA");
        hashMapCountryCodes.put(75, "GM");
        hashMapCountryCodes.put(76, "GE");
        hashMapCountryCodes.put(78, "GH");
        hashMapCountryCodes.put(79, "GI");
        hashMapCountryCodes.put(81 , "GL");
        hashMapCountryCodes.put(82, "GD");
        hashMapCountryCodes.put(83, "GP");
        hashMapCountryCodes.put(84, "GU");
        hashMapCountryCodes.put(86, "GN");
        hashMapCountryCodes.put(87, "GW");
        hashMapCountryCodes.put(88, "GY");
        hashMapCountryCodes.put(89, "HT");
        hashMapCountryCodes.put(93, "IS");
        hashMapCountryCodes.put(11, "ID");
        hashMapCountryCodes.put(96, "IR");
        hashMapCountryCodes.put(97, "IQ");
        hashMapCountryCodes.put(101, "CI");
        hashMapCountryCodes.put(102, "JM");
        hashMapCountryCodes.put(104, "JO");
        hashMapCountryCodes.put(105, "KZ");
        hashMapCountryCodes.put(106, "KE");
        hashMapCountryCodes.put(107, "KI");
        hashMapCountryCodes.put(109, "KG");
        hashMapCountryCodes.put(110, "LA");
        hashMapCountryCodes.put(113, "LS");
        hashMapCountryCodes.put(114, "LR");
        hashMapCountryCodes.put(115, "LY");
        hashMapCountryCodes.put(222, "LI");
        hashMapCountryCodes.put(117, "MO");
        hashMapCountryCodes.put(223, "MK");
        hashMapCountryCodes.put(118, "MG");
        hashMapCountryCodes.put(119, "MW");
        hashMapCountryCodes.put(121, "MV");
        hashMapCountryCodes.put(122, "ML");
        hashMapCountryCodes.put(124, "MH");
        hashMapCountryCodes.put(125, "MQ");
        hashMapCountryCodes.put(126, "MR");
        hashMapCountryCodes.put(127, "MU");
        hashMapCountryCodes.put(128, "YT");
        hashMapCountryCodes.put(130, "FM");
        hashMapCountryCodes.put(132, "MD");
        hashMapCountryCodes.put(133, "MC");
        hashMapCountryCodes.put(134, "MN");
        hashMapCountryCodes.put(224, "ME");
        hashMapCountryCodes.put(135, "MA");
        hashMapCountryCodes.put(136, "MZ");
        hashMapCountryCodes.put(137, "NA");
        hashMapCountryCodes.put(138, "NR");
        hashMapCountryCodes.put(139, "NP");
        hashMapCountryCodes.put(141, "CW");
        hashMapCountryCodes.put(142, "NC");
        hashMapCountryCodes.put(145, "NE");
        hashMapCountryCodes.put(146, "NG");
        hashMapCountryCodes.put(147, "KP");
        hashMapCountryCodes.put(150, "PK");
        hashMapCountryCodes.put(152, "PG");
        hashMapCountryCodes.put(155, "PH");
        hashMapCountryCodes.put(156, "PN");
        hashMapCountryCodes.put(160, "QA");
        hashMapCountryCodes.put(226, "SS");
        hashMapCountryCodes.put(221, "RE");
        hashMapCountryCodes.put(163, "RW");
        hashMapCountryCodes.put(164, "ST");
        hashMapCountryCodes.put(166, "SN");
        hashMapCountryCodes.put(167, "RS");
        hashMapCountryCodes.put(168, "SC");
        hashMapCountryCodes.put(169, "SL");
        hashMapCountryCodes.put(173, "SB");
        hashMapCountryCodes.put(174, "SO");
        hashMapCountryCodes.put(178, "LK");
        hashMapCountryCodes.put(179, "KN");
        hashMapCountryCodes.put(180, "LC");
        hashMapCountryCodes.put(181, "PM");
        hashMapCountryCodes.put(182, "VI");
        hashMapCountryCodes.put(183, "VC");
        hashMapCountryCodes.put(184, "SD");
        hashMapCountryCodes.put(185, "SR");
        hashMapCountryCodes.put(186, "SZ");
        hashMapCountryCodes.put(189, "SY");
        hashMapCountryCodes.put(191, "TJ");
        hashMapCountryCodes.put(192, "TZ");
        hashMapCountryCodes.put(194, "TG");
        hashMapCountryCodes.put(195, "TO");
        hashMapCountryCodes.put(196, "TT");
        hashMapCountryCodes.put(197, "TN");
        hashMapCountryCodes.put(199, "TM");
        hashMapCountryCodes.put(200, "TC");
        hashMapCountryCodes.put(201, "TV");
        hashMapCountryCodes.put(202, "UG");
        hashMapCountryCodes.put(203, "UA");
        hashMapCountryCodes.put(208, "UZ");
        hashMapCountryCodes.put(209, "VU");
        hashMapCountryCodes.put(210, "VA");
        hashMapCountryCodes.put(212, "VN");
        hashMapCountryCodes.put(213, "WF");
        hashMapCountryCodes.put(214, "WS");
        hashMapCountryCodes.put(215, "YE");
        hashMapCountryCodes.put(217, "ZR");
        hashMapCountryCodes.put(218, "ZM");
        hashMapCountryCodes.put(219, "ZW");
        return hashMapCountryCodes;
    }

}
