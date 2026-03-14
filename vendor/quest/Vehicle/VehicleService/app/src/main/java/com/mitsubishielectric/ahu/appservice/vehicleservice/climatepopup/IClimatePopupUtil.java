/**
 * @file IClimatePopupUtil.java
 * @brief IClimatePopupUtil structure class for the ClimatePopupUtil class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suvindas E.
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.view.View;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import java.util.List;
import java.util.Map;

/**
 * @breif Structure class for the ClimatePopupUtil class.
 */
public interface IClimatePopupUtil {

    /**
     * @brief Method to get the temp list in Fahrenheit temp.
     * @return Map list of temp list.
     */
    Map<Integer, Integer> getTemperatureFahrenheitTempList();

    /**
     * @brief Method to get the temp list in Celsius temp.
     * @return Map list of temp list.
     */
    Map<Integer, Float> getTemperatureCelsiusRange();

    /**
     * @brief Method to get the temp list in manual temp.
     * @return Map list of temp list.
     */
    Map<Integer, Integer> getTemperatureManualRange();

    /**
     * @breif Get formatted string
     * @param value double value
     * @return String.
     */
    String temperatureStringFormat(double value);

    /**
     * @breif Method to update the get the temp string.
     * @param status index value of the given temp.
     * @return String data.
     */
    String getRelatedTemp(Context context, int status) throws OutOfRangeException;

    /**
     * @brief Method to get the Temp Up image.
     * @return Drawable image.
     */
    Integer getTempUpArrow(Context context);

    /**
     * @brief Method to get the Temp Down image.
     * @return Drawable image.
     */
    Integer getTempDownArrow(Context context);

    /**
     * @brief Method to convert array to list.
     * @param ids array id.
     * @return List
     */
    List<Integer> convertIdToList(int[] ids);

    /**
     * @brief Method to convert array to list.
     * @param integers array list id.
     * @return array.
     */
    int[] convertIntegers(List<Integer> integers);

    /**
     * @brief Method to get blower round drawable.
     * @param context context
     * @param status status
     * @return drawable
     */
    int getBlowerRoundDrawable(Context context, int status) throws ImageNotFoundError;

    /**
     * @brief Method to get the String value of the Fahrenheit temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    String getValueOfFahrenheit(int index);

    /**
     * @brief Method to get the String value of the Celsius temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    String getValueOfCelsius(int index);

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getHeatedWheelBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Integer getHeatedWheelId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getSelectionBitmapIndicator(Context context);

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @return Drawable.
     */
    Bitmap getUnSelectionBitmapIndicator(Context context);

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getDriverVentedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Id.
     */
    Integer getDriverVentedId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getPassengerVentedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getPassengerVentedStatusBarBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Integer getPassengerVentedId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getDriverHeatedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Integer getDriverHeatedId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getPassengerHeatedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Integer getPassengerHeatedId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    int updateBlowerMode(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    int updateBlowerModeWl(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get Get mode popup layout drawable.
     * @return Drawables.
     */
    int updateBlowerModeWlBg(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get Get mode popup layout selected drawable.
     * @return Drawables.
     */
    int updateBlowerModeWlBgSelected(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get Get mode popup icon drawable.
     * @return Drawables.
     */
    int updateBlowerModeWlIcon(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get mode popup icon selected drawable.
     * @return Drawables.
     */
    int updateBlowerModeWlIconSelected(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Method to get the temp index.
     * @param tempValue temp value.
     * @return index.
     */
    int getTempIndex(TemperatureValue tempValue);

    /**
     * @breif Method to get the bitmap from the view.
     * @param v View index of the view.
     * @return Bitmap.
     */
    Bitmap getViewBitmap(View v);

    /**
     * @brief Getting current driver heated constant.
     * @return Drv heated index.
     */
    int getDrvHeatedSeatConstant();

    /**
     * @brief Getting current driver vented constant.
     * @return Drv vented index.
     */
    int getDrvVentedSeatConstant();

    /**
     * @brief Getting current psg heated constant.
     * @return Psg heated index.
     */
    int getPsgHeatedSeatConstant();

    /**
     * @brief Getting current psg vented constant.
     * @return Psg vented index.
     */
    int getPsgVentedSeatConstant();

    /**
     * @breif Method to get the next temperature on decrease click.
     * @return TemperatureValue value.
     */
    TemperatureValue getNextTempTemp(int zone);

    /**
     * @breif Method to get the previous
     *        temperature on decrease click.
     * @return TemperatureValue value.
     */
    TemperatureValue getPrevTempValue(int zone);

    /**
     * @breif  Method to get the driver side.*/
    int getDriverSeatPosition();

    /**
     * @breif  Method to get the driver side.*/
    int getDriverHeatedSeatErrorConstant();

    /**
     * @breif  Method to get the driver side.*/
    int getDriverVentedSeatErrorConstant();

    /**
     * @breif  Method to get the driver side.*/
    int getPassengerHeatedSeatErrorConstant();

    /**
     * @breif  Method to get the driver side.*/
    int getPassengerVentedSeatErrorConstant();

    /**
     * @breif Method to get the temp value from the given index.
     * @return TemperatureValue value.
     */

    TemperatureValue getTempValueFromIndex(int status) throws OutOfRangeException;

    /**
     * @breif  Method to get the driver side.*/
    int getPassengerSeatPosition();

    /**
     * @breif Method to get the screen size.
     * @param context Current context.
     * @return Screen size.
     */
    int screenSize(Context context);

    /**
     * @breif Method to get the screen size.
     * @param context Current context.
     * @return Eight point four screen or not.
     */
    boolean isWlScreen(Context context);

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getStatusDriverVentedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getStatusPassengerVentedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getStatusDriverHeatedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getStatusPassengerHeatedBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getStatusHeatedWheelBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @brief Method the check the temperature type.
     */
    int getTempStateType();

    /**
     * @brief Method the check the temperature type.
     */
    int getRearTempStateType();

    /**
     * @breif Method is to get the drawable according to airflow mode.
     * @return Drawable.
     */
    Bitmap getAirflowModeIcon(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable for Climate off.
     * @return Drawable.
     */
    Bitmap getClimateOffIcon(Context context, boolean isVisible) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable according to airflow mode when selected.
     * @return Drawable.
     */
    Bitmap getAirflowModeIconSelected(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable according to tri mode.
     * @return Drawable.
     */
    Bitmap getTriModeIcon(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable according to tri mode when selected.
     * @return Drawable.
     */
    Bitmap getTriModeIconSelected(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable according to tri mode when selected.
     * @return Drawable.
     */
    Bitmap getBlowerModeAuto(Context context, Boolean isActive);

    /**
     * @breif Method is to get the drawable according to fan speed.
     * @return Drawable.
     */
    Bitmap getBlowerSpeedIconSelected(Context context, int speed) throws ImageNotFoundError;

    /**
     * @breif Method is to get the drawable according to fan speed.
     * @return Drawable.
     */
    Bitmap getBlowerSpeedIcon(Context context, int speed) throws ImageNotFoundError;

    /**
     * @brief Method to get the arrow padding for the
     *        arrow pointer for the menu bar present in bottom.
     */
    int getBottomLeftArrowPadding(Context context);

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    Bitmap getDriverVentedIndicatorBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    Integer getDriverVentedIndicatorId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    Bitmap getDriverHeatedIndicatorBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    Integer getDriverHeatedIndicatorId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    Bitmap getHeatedWheelIndicatorBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    Integer getHeatedWheelIndicatorId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get indicator drawable.
     * @return Drawables.
     */
    Bitmap getPassengerVentedIndicatorBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get indicator drawable.
     * @return Drawables.
     */
    Integer getPassengerVentedIndicatorId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get indicator drawable.
     * @return Drawables.
     */
    Bitmap getPassengerHeatedIndicatorBitmap(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Get indicator drawable.
     * @return Drawables.
     */
    Integer getPassengerHeatedIndicatorId(Context context, int index) throws OutOfRangeException;

    /**
     * @breif Method to get the screen size.
     * @param context Current context.
     * @return Eight point four screen or not.
     */
    boolean isBevScreen(Context context);

    /**
     * @breif Method to get the screen size.
     * @param seatId Current context.
     * @return Eight point four screen or not.
     */
    boolean comfortStatusAvailability(int seatId);

    /**
     * @breif Method to get the screen size.
     * @param popupType Current context.
     * @return Eight point four screen or not.
     */
    Point leftControlPopupPosition(Context context, int popupType, boolean appStatus);

    /**
     * @breif Method to get the screen size.
     * @param popupType Current context.
     * @return Eight point four screen or not.
     */
    Point rightControlPopupPosition(Context context, int popupType, boolean appStatus);

    /**
     * @breif Get Nav bar Temp popup show condition.
     * @return boolean.
     */
    boolean isNavBarTempPopupRequired();

    /**
     * @breif Get the drawable for climate mode pop up when user is in rear tab.
     * @return Drawables.
     */
    int updateRearBlowerModeWl(Context context, int status) throws ImageNotFoundError;

    /**
     * @breif Get the drawable for climate mode pop up when user is in rear tab.
     * @return Drawables.
     */
    int getComfortResource(Context context, String strResource);

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Bitmap getPassengerHeatedBitmapStatusBar(Context context, int index) throws OutOfRangeException;

    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    int getDriverSide();

    /**
     * @Brief Method to check whether rear temperature is valid or not
     * @return boolean
     */
    int getValidRearLeftTemp();

    /**
     * @Brief Method to check whether front temperature is valid or not
     * @return boolean
     */
    int getValidDrvTemp();

    /**
     * @Brief Method to set front temperature valid or not
     * @param validFrontTemp  : validFrontTemp
     */
    void setValidDrvTemp(int validFrontTemp);

    /**
     * Method to set rear temperature valid or not
     * @param validRearTemp : validRearTemp
     */
    void setValidRearLeftTemp(int validRearTemp);

    /**
     * @Brief Method to check whether rear temperature is valid or not
     * @return boolean
     */
    int getValidRearRightTemp();

    /**
     * @Brief Method to check whether front temperature is valid or not
     * @return boolean
     */
    int getValidPsgTemp();

    /**
     * @Brief Method to set front temperature valid or not
     * @param validPsgTemp  : validPsgTemp
     */
    void setValidPsgTemp(int validPsgTemp);

    /**
     * Method to set rear temperature valid or not
     * @param validRearTemp  : validRearTemp
     */
    void setValidRearRightTemp(int validRearTemp);


    /**
     * @brief Method to chech front or rear zone temperature valid or not
     * @param tempZone  : tempZone
     * @return True if temp is valid  or else false
     */
    int isValidTemp(int tempZone);

    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    int getTempDriverSide();

}
