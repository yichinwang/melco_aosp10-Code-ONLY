/**
 * @file IUtil.java
 * @brief IUtil structure class for the Util class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;

import java.util.Map;


/**
 * @breif Structure class for the Util class.
 */
public interface IUtil {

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
     * @brief Method to get the rotation angle list.
     * @return Map list of rotation angle list.
     */
    Map<Integer, Integer> getRotationAngle();

    /**
     * Method to collect the temp index value according to the unit.
     * @param tempValue Temp object contains all temp details.
     * @param zone Temp zone value.
     * @return index value.
     */
    int getTempIndex(int zone, TemperatureValue tempValue);

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    Drawable getDisableHeatedWheelDrawable(Context context);

    /**
     * @brief Get the drawable for vented selection
     * @param context Current activity context.
     * @return Drawable.
     */
    Drawable getVentedOptionSelectionDrawable(Context context);

    /**
     * @brief Get the drawable for heated selection
     * @param context Current activity context.
     * @return Drawable.
     */
    Drawable getHeatedOptionSelectionDrawable(Context context);

    /**
     * @brief Get the drawable for wheel selection
     * @param context Current activity context.
     * @return Drawable.
     */
    Drawable getWheelOptionSelectionDrawable(Context context);

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @return Drawable.
     */
    Drawable getUnSelectionDrawable(Context context);

    /**
     * @brief Get and store  screen resolution of the device.
     */
    void initScreenResolution(Context context);

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @param seatPosition Seat position
     * @param maxLevel Max seats level
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentVentedSeatDrawable(Context context, int seatPosition, int maxLevel,
                                          int currentStatus, boolean isUpdate);

    /**
     * @brief Get the drawable for Vented indicator
     * @param context Current activity context.
     * @param seatPosition Seat position
     * @param maxLevel Max seats level
     * @param currentStatus Current Status
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentVentedIndicatorDrawable(Context context, int seatPosition,
                                               int maxLevel, int currentStatus, boolean isUpdate);

    /**
     * @brief Get the drawable for HSW
     * @param context Current activity context.
     * @param maxLevel Max seats level
     * @param currentStatus Current Status
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentHeatedSteeringWheelDrawable(Context context, int maxLevel, int currentStatus, boolean isUpdate);

    /**
     * @brief Get the drawable for HSW indicator
     * @param context Current activity context.
     * @param maxLevel Max seats level
     * @param currentStatus Current Status
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentHeatedSteeringWheelIndicatorDrawable(Context context, int maxLevel,
                                                            int currentStatus, boolean isUpdate);

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @param maxLevel Max seats level
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentHeatedSeatDrawable(Context context, int seatPosition,
                                          int maxLevel, int currentStatus, boolean isUpdate);

    /**
     * @brief Get the drawable for indicator drawable
     * @param context Current activity context.
     * @param maxLevel Max seats level
     * @param currentStatus Current Status
     * @param isUpdate Whether level update after view added
     * @return Drawable.
     */
    Drawable getCurrentHeatedIndicatorDrawable(Context context, int seatPosition,
                                               int maxLevel, int currentStatus, boolean isUpdate);

    /**
     * @breif Get formatted string
     * @param value double value
     * @return String.
     */
    String temperatureStringFormat(double value);

    /**
     * @breif Method to get the next temperature on decrease click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    TemperatureValue getIncreaseTemp(ClimateProperty property) throws OutOfRangeException;

    /**
     * @breif Method to get the next temperature on select click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    TemperatureValue getSelectTemp(int property) throws OutOfRangeException;

    /**
     * @breif Method to get the previous temperature on decrease click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    TemperatureValue getPrevTempValue(ClimateProperty property) throws OutOfRangeException;

    /**
     * @breif Method to update the get the temp string.
     * @param status index value of the given temp.
     * @param zone current temp zone.
     * @return String data.
     */
    String getRelatedTemp(int zone, int status) throws OutOfRangeException;

    /**
     * @breif Method to get the driver side.
     * @return Side position.
     */
    int getDriverSide();

    /**
     * @brief This method provides temperature unit.
     * @return String : Temperature unit value.
     */
    String getTemperatureUnit(Context context);

    /**
     * @breif Method to get the front air flow resources.
     * @param status air flow status whether on or off.
     * @return String data.
     */
    String getFrontTriModeResource(int status) throws OutOfRangeException;

    /**
     * @breif Method to get the rearair flow resources.
     * @param status air flow status whether on or off.
     * @return String data.
     */
    String getRearAirFlowResource(int status) throws OutOfRangeException;

    /**
     * @breif Method to get the  resource id of air flow resources.
     * @param resourceName resource name.
     * @return resource ID.
     */
    int getStringResourceByName(Context context, String resourceName);

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    boolean isFrontAutoTempStateType();

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    boolean isRearAutoTempStateType();

    /**
     * @brief Method the check the temperature type.
     * @param type Auto parameter type.
     * @return Auto or manual.
     */
    int getTempStateType(int type);

    /**
     * @brief Method to clear back statck.
     */
    void clearBackStack(FragmentManager manager);

    /**
     * @brief Method to clear back statck.
     */
    void clearWidgetBackStack(FragmentManager manager);

    /**
     * @brief Method to get the recirculation image.
     * @return Drawable image.
     */
    Drawable getActiveRecirculationImage(Context context) throws ImageNotFoundError;

    /**
     * @brief Method to get the recirculation image.
     * @return Drawable image.
     */
    Drawable getSelectedRecirculationImage(Context context) throws ImageNotFoundError;

    /**
     * @brief Method to get the recirculation image.
     * @return Drawable image.
     */
    Drawable getDisableRecirculationImage(Context context) throws ImageNotFoundError;

    /**
     * @brief Method to get the Temp Up image.
     * @return Drawable image.
     */
    Drawable getTempUpArrow(Context context);

    /**
     * @brief Method to get the Temp Down image.
     * @return Drawable image.
     */
    Drawable getTempDownArrow(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @param comfortId : shortcut comfort Id.
     * @param status : selection status of comfort in shortcut.
     *@return Drawable : source image.
     */
    Drawable getComfortListItemDrawable(Context context, int comfortId, boolean status);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDriverHeatedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDriverVentedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getPassengerHeatedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getPassengerVentedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDisableDriverHeatedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDisableDriverVentedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDisablePassengerHeatedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    Drawable getDisablePassengerVentedSeatIcon(Context context);

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */

    Drawable getHeatedSteeringWheelIcon(Context context);

    /**
     *@brief Method to get Comfort Shortcut title
     */
    ComfortShortcutListItem getComfortShortcutItem(Context context, ComfortShortcutOption shortcutOption);

    /**
     * @brief Method to get Comfort Shortcut drawable
     * @param context : Current Context
     * @param comfortId : Seat kind id
     * @param currentStatus : Seat status
     * @return Drawable : Shortcut Drawable
     */
    Drawable getShortcutItemDrawable(Context context, int comfortId, int currentStatus,
                                     int maxLevel);

    /**
     * @brief Method to get Comfort Shortcut indicator drawable
     * @param context : Current Context
     * @param comfortId : Seat kind id
     * @param currentStatus : Seat status
     * @return Drawable : Shortcut Drawable
     */
    Drawable getShortcutIndicatorDrawable(Context context, int comfortId, int currentStatus,
                                     int maxLevel);

    /**
     * @brief Method to get disabled indicator vent drawable
     * @param context : Current Context
     * @param seatPosition : current seat position
     * @param maxLevel Max level of Seats
     * @return Drawable : Shortcut Drawable
     */
    Drawable getDisableIndicatorVentedSeatDrawable(Context context, int seatPosition, int maxLevel);

    /**
     * @breif Get left vented seat drawable.
     * @param  context current context
     * @param  seatPosition seat position.
     * @param maxLevel Max level of Seats
     * @return Drawables.
     */
    Drawable[] getVentedIndicatorSeatDrawable(Context context, int seatPosition, int maxLevel);

    /**
     * @breif Get heated seat indicator disabled drawable
     * @param context current context
     * @param seatPosition current seat position
     * @param levels Max level of Seats
     * @return Drawables.
     */
    Drawable getDisableIndicatorHeatSeatDrawable(Context context, int seatPosition, int levels);

    /**
     * @breif Get heated seat indicator disabled drawable
     * @param context current context
     * @param maxLevel Max level of Seats
     * @return Drawables.
     */
    Drawable getDisabledIndicatorHeatWheelDrawable(Context context, int maxLevel);

    /**
     * @breif Method to get the drawable of indicators.
     * @param context Current context.
     * @param seatPosition seat position.
     * @param maxLevel Max level of Seats
     * @return Drawable.
     */
    Drawable[] getHeatedIndicatorSeatDrawable(Context context, int seatPosition, int maxLevel);

    /**
     * @breif Method to get the drawable of indicators.
     * @param context Current context.
     * @param maxLevel Max level of Seats
     * @return Drawable.
     */
    Drawable[] getHeatedWheelIndicatorDrawable(Context context, int maxLevel);

    /**
     * @breif Method to get the drawable of steering wheel.
     * @param context Current context.
     * @return Drawable.
     */
    Drawable getDisableHeatedWheelDrawableOnModelBased(Context context);

    /**
     * @breif Method to get the drawable of Vented seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable getDisableVentedLeftSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Vented seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable[] getVentedLeftSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Heated seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable getDisableHeatedLeftSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Heated seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable[] getHeatedLeftSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Vented seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable getDisableVentedRightSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Vented seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable[] getVentedRightSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Heated seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable getDisableHeatedRightSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of Heated seat.
     * @param context Current context.
     * @param seatPosition Current seat position.
     * @return Drawable.
     */
    Drawable[] getHeatedRightSeatDrawableOnModelBased(Context context, int seatPosition);

    /**
     * @breif Method to get the drawable of steering wheel.
     * @param context Current context.
     * @return Drawable.
     */
    Drawable[] getHeatedWheelDrawableOnModelBased(Context context);

    /**
     * @breif Method to check whether it is Pnet Architecture.
     * @return boolean.
     */
    boolean isPnetArchitecture();

    /**
     * @breif Method to get the drawable of steering wheel.
     * @param comfortId Comfort Id.
     * @return Driver side.
     */

    int getComfortShortcutDriverSide(int comfortId);

    /**
     * @brief Method to construct Shortcut Preference key
     * @param comfortId Comfort Id.
     * @param comfortShortcutId Comfort widget Id.
     * @return Prefs Key
     */
    String getShortcutPrefsKey(int comfortId, int comfortShortcutId);

    boolean playSoundEffect(Context context, View view);

    /**
     * @breif Method to get the driver side.
     * @return Side position.
     */
    int getTempDriverSide();
}
