/**
 * @file       IPropertyCmdConstant.java
 * @brief      Interface for IPropertyCmdConstant.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief IPropertyCmdConstant.java: This Interface interacts with PropertyCmdConstant.
 */
public interface IPropertyCmdConstant {

    /**
     * @brief Method to get the command as per property name
     * @return HashMap:maplist
     */
    HashMap<Integer, Integer> propertyCmdMapConstant();

    /**
     * @brief Method to get the Date and time properties.
     * @param context : reference to context.
     * @return HashMap : map of dateTimeList.
     */
    HashMap<Integer, Integer> dateAndTimeListConstant(Context context);

    /**
     * @brief Method to get the phone bluetooth settings.
     * @return ArrayList : list of phoneBluetoothList.
     */
    ArrayList<Integer> phoneBluetoothConstant();

    /**
     * @brief Method to get the Audio settings.
     * @return ArrayList : list of audioSettingsList.
     */
    ArrayList<Integer> audioSettingsConstant();

    /**
     * @brief Method to get the Camera settings.
     * @return ArrayList : list of cameraSettingsList.
     */
    ArrayList<Integer> cameraSettingsConstant();
}
