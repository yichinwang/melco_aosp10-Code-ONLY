/**
 * @file      Utils
 * @brief     This is Utils class where common functions are defined.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */
package com.mitsubishielectric.ahu.lib.siriusxmserviceinterface;

/**
 * @brief This is Utils class where common functions are defined.
 */
public class Utils {

    /**
     * @brief Method that creates private constructor.
     */
    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * @brief This method is called to clear input string outer space.
     * @param string : Input string.
     */
    public static String getString(String string) {
        return (string == null ? null : string.trim());
    }
}