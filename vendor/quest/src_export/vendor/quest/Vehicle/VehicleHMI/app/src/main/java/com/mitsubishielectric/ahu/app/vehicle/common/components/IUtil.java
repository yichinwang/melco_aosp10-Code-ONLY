/**
 * @file      IUtil.java
 * @brief     IUtil This class provides interfaces to Util class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;

/**
 * @brief IUtil class provides interfaces to Util class.
 */
public interface IUtil {

    /**
     * @brief Interface to convert seconds to time format HH:MM:SS.
     * @param seconds : int seconds to convert
     * @return time format : String
     */
    String convertToTimeFormat(int seconds);

    /**
     * @brief Interface to button type from settingId.
     * @param settingId : int Setting Id
     * @param optionList : list of available options
     * @return Button type : int returns button type
     */
    int getButtonType(int settingId, int[] optionList);

    /**
     * @brief Interface to String from Property.
     * @param context : application context
     * @param settingId : setting Id
     * @return String : resource of Property
     */
    String propertyToString(Context context, int settingId);

    /**
     * @brief Method to get the name of the given property.
     * @param context : application context
     * @param value : value of the checkbox
     * @return String : Name of the constant.
     */
    String checkBoxToString(Context context, int value);

    /**
     * @brief Method to get the header name of the given property.
     * @param context : application context
     * @param settingId : setting Id
     * @return String : Name of the constant.
     */
    String propertyToStringHeader(Context context, int settingId);

    /**
     * @brief Method to get the formatted date for the possible values
     * @param propertyName : name of the property
     * @param possibleValues : array of int possible values for setting id
     * @return String : formatted date to show in date field.
     */
    String getFormattedDate(String propertyName, int[] possibleValues);

    /**
     * @brief Method to get the selected language name
     * @param position : selected position
     * @return String : language name to show in field.
     */
    String getLanguageNameFromLanguageMap(Context context, int position);


    /**
     * @brief   Method to get trip detail name.
     * @param   context : Context of the component which needs trip name.
     * @param   tripDetailId : Trip Detail Id.
     * @return  String : Trip detail Name.
     */
    String getTripDetailName(Context context, int tripDetailId);

    /**
     * @brief Method to get trip unit name.
     * @param context : Context of the component which needs trip name.
     * @param unitId : Trip Detail Id.
     * @return Trip name.
     */
    String getTripUnitName(Context context, int unitId);

    /**
     * @brief Method to get trip icon id.
     * @param context : Context of the component which needs trip name.
     * @param tripId : Trip Id.
     * @return Drawable : Trip icon
     */
    Drawable getTripIcon(Context context, int tripId);

    /**
     * @brief Method to get trip name.
     * @param tripId : Trip Id.
     * @param context : Context of the component which needs trip name.
     * @return Trip name.
     */
    String getTripName(Context context, int tripId);

    /**
     * @brief Method to get audio settings items.
     * @return ArrayList : audio setting list.
     */
    ArrayList<Integer> getAudioSettingsItems();

    /**
     * @brief Method to convert the data to string.
     * @param value : Data which needs to be converted.
     * @return String : Converted data.
     */
    String convertToString(String value);

    /**
     * @brief Method to get system license settings items.
     * @return ArrayList : system license setting list.
     */
    ArrayList<Integer> getSystemLicenseItems();

    /**
     * @brief Method to get substring based on the type.
     * @param  text : un parsed string.
     * @param  type : type.
     * @return string: Name of the constant.
     */
    String parseString(String text, int type);

}
