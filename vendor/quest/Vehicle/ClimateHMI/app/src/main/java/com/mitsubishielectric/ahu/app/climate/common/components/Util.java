/**
 * @file sUtil.java
 * @brief sUtil class provides constant value for the app.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.DEFAULT_INDEX_VALUE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.FAIL_STATUS_PRESENT;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.INVALID_DATA_VALUE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.INVALID_LEVEL;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.REPLACEMENT;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TARGET;
import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils.PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.VectorDrawable;
import android.media.AudioManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.app.climate.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.app.climate.presentation.view.ClimateFrontFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.ClimateFrontOffFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.ClimateFrontAutoOffFrg;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.ClimateFrontAutoOn617Frg;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.ClimateFrontAutoOn924Frg;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.ClimateRearFragment;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.ClimateRearOffPage;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * @breif sUtil class for the climate hmi to provide the required data.
 */
public class Util implements IUtil {

    /**
     * Instance fo the sUtil.
     */
    private static IUtil sUtil;

    /**
     * Instance of the LogUtil.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);

    /**
     * Constant for the level high.
     */
    private static final int LEVEL_HIGH = 3;

    /**
     * Constant for the level mid.
     */
    private static final int LEVEL_MID = 2;

    /**
     * Constant for the level low.
     */
    private static final int LEVEL_LOW = 1;

    /**
     * Constant to denote off button  mode.
     */
    private static final int STATE_OFF_MODE = 0;

    /**
     * Constant to denote high button mode.
     */
    private static final int HEIGHTS_THIRD_MODE = 3;

    /**
     * Instance to store the Fahrenheit Temperature List.
     */
    private Map<Integer, Integer> mFahrenheitTempList = null;

    /**
     * Instance to store the Rotation Angle List.
     */
    private Map<Integer, Integer> mRotationAngleList = null;

    /**
     * Instance to store the Celsius Temperature List.
     */
    private Map<Integer, Float> mTemperatureCelsiusList = null;

    /**
     * Instance of the screen config.
     */
    private ScreenConfig mScrConfig;

    /**
     * Variable to store current valid FL HS status
     */
    private int mCurrentValidFlhsStatus = INVALID_DATA_VALUE;

    /**
     * Variable to store current valid FR HS status
     */
    private int mCurrentValidFrhsStatus = INVALID_DATA_VALUE;

    /**
     * Variable to store current valid FL VS status
     */
    private int mCurrentValidFlvsStatus = INVALID_DATA_VALUE;

    /**
     * Variable to store current valid FR VS status
     */
    private int mCurrentValidFrvsStatus = INVALID_DATA_VALUE;

    /**
     * Variable to store current valid HSW status
     */
    private int mCurrentValidHswStatus = INVALID_DATA_VALUE;

    /**
     * Default constructor.
     */
    private Util() {
        mScrConfig = ScreenConfig.getInstance();
    }

    /**
     * @brief Method to provide the current class instance.
     * @return Current class instance.
     */
    public static IUtil getInstance() {
        synchronized (Util.class) {
            if (sUtil == null) {
                sUtil = new Util();
            }
        }
        return sUtil;
    }

    /**
     * @brief Method to get the temp list in Fahrenheit temp.
     * @return Map list of temp list.
     */
    @Override
    public Map<Integer, Integer> getTemperatureFahrenheitTempList() {
        TraceLog.log(Log.INFO, TAG, "getTemperatureFahrenheitTempList");

        if (mFahrenheitTempList == null) {
            mFahrenheitTempList = new HashMap<>();
            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_ZERO,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.FULL_COLD);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_ONE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_60);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWO,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_61);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_THREE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_62);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_FOUR,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_63);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_FIVE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_64);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_SIX,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_65);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_SEVEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_66);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_EIGHT,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_67);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_NINE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_68);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_69);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_ELEVEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_70);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWELVE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_71);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_THIRTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_72);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_FOURTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_73);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_FIFTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_74);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_SIXTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_75);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_SEVENTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_76);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_EIGHTEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_77);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_NINETEEN,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_78);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_79);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_ONE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_80);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_TWO,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_81);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_THREE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_82);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_FOUR,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_83);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_FIVE,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_84);

            mFahrenheitTempList.put(Constants.TemperatureRange.RANGE_TWENTY_SIX,
                    HvacServiceInterfaceConstants.TemperatureFahrenheitRange.FULL_HOT);
        }
        return mFahrenheitTempList;
    }

    /**
     * @brief Method to get the temp list in Celsius temp.
     * @return Map list of temp list.
     */
    @Override
    public Map<Integer, Float> getTemperatureCelsiusRange() {
        TraceLog.log(Log.INFO, TAG, "getTemperatureCelsiusRange");

        if (mTemperatureCelsiusList == null) {
            mTemperatureCelsiusList = new HashMap<>();

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_ZERO,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.FULL_COLD);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_ONE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_16);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWO,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_16_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_THREE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_17);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_FOUR,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_17_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_FIVE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_18);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_SIX,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_18_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_SEVEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_19);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_EIGHT,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_19_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_NINE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_20);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_20_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_ELEVEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_21);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWELVE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_21_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_THIRTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_22);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_FOURTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_22_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_FIFTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_23);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_SIXTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_23_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_SEVENTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_24);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_EIGHTEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_24_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_NINETEEN,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_25);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_25_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_ONE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_26);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_TWO,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_26_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_THREE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_27);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_FOUR,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_27_5);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_FIVE,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_28);

            mTemperatureCelsiusList.put(Constants.TemperatureRange.RANGE_TWENTY_SIX,
                    HvacServiceInterfaceConstants.TemperatureCelsiusRange.FULL_HOT);
        }
        return mTemperatureCelsiusList;
    }

    /**
     * @brief Method to get the rotation angle list.
     * @return Map list of rotation angle list.
     */
    @Override
    public Map<Integer, Integer> getRotationAngle() {
        TraceLog.log(Log.INFO, TAG, "getRotationAngle");

        if (mRotationAngleList == null) {
            mRotationAngleList = new HashMap<>();
            mRotationAngleList.put(Constants.TemperatureRange.RANGE_ZERO,
                    HvacServiceInterfaceConstants.TemperatureManualRange.FULL_COLD);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_ONE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_4);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWO,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_8);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_THREE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_12);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_FOUR,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_15);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_FIVE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_19);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_SIX,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_23);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_SEVEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_27);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_EIGHT,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_31);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_NINE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_35);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_38);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_ELEVEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_42);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWELVE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_46);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_THIRTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_50);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_FOURTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_54);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_FIFTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_58);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_SIXTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_62);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_SEVENTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_65);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_EIGHTEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_69);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_NINETEEN,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_73);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_77);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_ONE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_81);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_TWO,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_85);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_THREE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_88);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_FOUR,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_92);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_FIVE,
                    HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_96);

            mRotationAngleList.put(Constants.TemperatureRange.RANGE_TWENTY_SIX,
                    HvacServiceInterfaceConstants.TemperatureManualRange.FULL_HOT);
        }
        return mRotationAngleList;
    }

    /**
     * Method to collect the temp index value according to the unit.
     * @param tempValue Temp object contains all temp details.
     * @param zone Current temp zone.
     * @return index value.
     */
    @Override
    public int getTempIndex(int zone, TemperatureValue tempValue) {
        entryLog();
        int index;
        if (tempValue != null) {
            TraceLog.log(Log.INFO, TAG, "getTempIndex" + tempValue);
            sLogUtility.info(Constants.LOG_CLIMATE_GET_TEMP_INDEX, "getTempIndex " + tempValue);
            boolean autoType;
            if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL
                    || zone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
                autoType = isFrontAutoTempStateType();
            } else {
                autoType = isRearAutoTempStateType();
            }

            if (autoType) {
                sLogUtility.info(Constants.LOG_CLIMATE_GET_TEMP_INDEX);
                TraceLog.log(Log.INFO, TAG, "Temperature Unit : " + ClimatePropertyPool.getInstance()
                        .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT)
                        .getData());
                if (ClimatePropertyPool.getInstance()
                        .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT)
                        .getData() == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                    index = getIndexValueOfCelsius(tempValue.getCelsius());
                    TraceLog.log(Log.INFO, TAG, "getIndexValueOfCelsius" + index);
                    sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_CELSIOUS_TEMP_INDEX, index);
                } else {
                    index = getIndexValueOfFahrenheit(tempValue.getFahrenheit());
                    TraceLog.log(Log.INFO, TAG,  "getIndexValueOfFahrenheit" + index);
                    sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_FAHRENHEIT_TEMP_INDEX, index);
                }
            } else {
                index = getIndexValueOfManual(tempValue.getRotationAngle());
                TraceLog.log(Log.INFO, TAG, "getIndexValueOfManual" + index);
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_MANUAL_TEMP_INDEX, index);
            }
        } else {
            index = Constants.DEFAULT_INDEX_VALUE;
        }
        sLogUtility.info(Constants.LOG_CLIMATE_GET_INDEX, index);
        TraceLog.log(Log.INFO, TAG, "TempIndex" + index);
        exitLog();
        return index;
    }

    /**
     * @breif Method to get the other vented seat drawable.
     * @param context Current context.
     * @param maxLevel Current level.
     * @return Drawable.
     */
    private Drawable[] getOtherVentedLeftSeatDrawable(Context context, int maxLevel) {
        int level = maxLevel;

        if (maxLevel == INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
        }

        Drawable[] leftVentedSeatDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfRu(context, level);
        } else {
            leftVentedSeatDrawable = getVentedLeftSeatDrawableOfBev(context, level);
        }
        return leftVentedSeatDrawable;
    }


    /**
     * @breif Method to get the other vented seat drawable.
     * @param context Current context.
     * @param maxLevel Current level.
     * @return Drawable.
     */
    private Drawable[] getOtherVentedRightSeatDrawable(Context context, int maxLevel) {

        int level = maxLevel;
        if (maxLevel == INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
        }
        Drawable[] rightVentedSeatDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfRu(context, level);
        } else {
            rightVentedSeatDrawable = getVentedRightSeatDrawableOfBev(context, level);
        }
        return rightVentedSeatDrawable;
    }


    /**
     * @breif Method to get the wl drawable.
     * @param context Current context.
     * @param maxLevel Current level.
     * @return Drawable.
     */
    private Drawable[] getOtherHeatedLeftSeatDrawable(Context context, int maxLevel) {
        int level = maxLevel;

        if (maxLevel == INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
        }

        Drawable[] leftHeatedSeatDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfRu(context, level);
        } else {
            leftHeatedSeatDrawable = getHeatedLeftSeatDrawableOfBev(context, level);
        }
        return leftHeatedSeatDrawable;
    }


    /**
     * @brief Method to get the right heated seat level.
     */
    private Drawable[] getOtherHeatedRightSeatDrawable(Context context, int maxLevel) {
        int level = maxLevel;

        if (maxLevel == INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
        }
        Drawable[] rightHeatedSeatDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfRu(context, level);
        } else {
            rightHeatedSeatDrawable = getHeatedRightSeatDrawableOfBev(context, level);
        }
        return rightHeatedSeatDrawable;
    }


    /**
     * @breif Get vented seat disabled drawable.
     * @return Drawables.
     */
    public Drawable getDisableVentedSeatDrawable(Context context, int level, int seatPosition) {
        Drawable mDrawable;
        sLogUtility.info(Constants.LOG_DISABLED_SHORTCUT_ICON_MODEL_VS,
                ScreenConfig.getInstance().getCurrentVehicleModelId());
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.PASS) {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfToroMca(context, level);
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfBev(context, level);
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfRenegade(context, level);
            } else if (ScreenConfig.getInstance().isCompassVehicle()
                    || ScreenConfig.getInstance().isDuvVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfCompass(context, level);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfWl(context, level);
            } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfPromaster(context, level);
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfHdcc(context, level);
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfDs(context, level);
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfDt(context, level);
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                mDrawable = getDisableVentedRightSeatDrawableOfRu(context, level);
            } else {
                mDrawable = getDisableVentedRightSeatDrawableOfBev(context, level);
            }
        } else {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfToroMca(context, level);
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfBev(context, level);
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfRenegade(context, level);
            } else if (ScreenConfig.getInstance().isCompassVehicle()
                    || ScreenConfig.getInstance().isDuvVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfCompass(context, level);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfWl(context, level);
            } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfPromaster(context, level);
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfHdcc(context, level);
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfDs(context, level);
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfDt(context, level);
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                mDrawable = getDisableVentedLeftSeatDrawableOfRu(context, level);
            } else {
                mDrawable = getDisableVentedLeftSeatDrawableOfBev(context, level);
            }
        }

        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawable
     */
    public Drawable getDisableHeatedSeatDrawable(Context context, int level, int seatPosition) {
        Drawable mDrawable;
        sLogUtility.info(Constants.LOG_DISABLED_SHORTCUT_ICON_MODEL_HS,
                ScreenConfig.getInstance().getCurrentVehicleModelId());
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.PASS) {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfToroMca(context, level);
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfBev(context, level);
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfRenegade(context, level);
            } else if (ScreenConfig.getInstance().isCompassVehicle()
                    || ScreenConfig.getInstance().isDuvVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfCompass(context, level);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfWl(context, level);
            } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfPromaster(context, level);
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfHdcc(context, level);
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfDs(context, level);
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfDt(context, level);
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                mDrawable = getDisableHeatedRightSeatDrawableOfRu(context, level);
            } else {
                mDrawable = getDisableHeatedRightSeatDrawableOfBev(context, level);
            }
        } else {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfToroMca(context, level);
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfBev(context, level);
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfRenegade(context, level);
            } else if (ScreenConfig.getInstance().isCompassVehicle()
                    || ScreenConfig.getInstance().isDuvVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfCompass(context, level);
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfWl(context, level);
            } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfPromaster(context, level);
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfHdcc(context, level);
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfDs(context, level);
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfDt(context, level);
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                mDrawable = getDisableHeatedLeftSeatDrawableOfRu(context, level);
            } else {
                mDrawable = getDisableHeatedLeftSeatDrawableOfBev(context, level);
            }
        }
        return mDrawable;
    }


    /**
     * @breif Get heated wheel seat drawable.
     * @return Drawables.
     */
    @Override
    public Drawable getDisableHeatedWheelDrawable(Context context) {
        int level = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();
        int seatPosition = getDriverSide();
        Drawable mDrawable;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_64);
            } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_1_64);
            } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_SINGLE_LEVEL_STEELING_WHEEL_DISABLE_64);
            } else {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_1_64);
            }
        } else {
            if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_64);
            } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_1_64);
            } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_SINGLE_LEVEL_STEELING_WHEEL_DISABLE_LEFT_64);
            } else {
                mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.IC_STEERING_WHEEL_DISABLED_1_64);
            }
        }
        return mDrawable;
    }

    /**
     * @breif Get formatted string
     * @param value double value
     * @return String.
     */
    @Override
    public String temperatureStringFormat(double value) {
        String formattedValue;
        DecimalFormat decimalFormat = new DecimalFormat("##.#");
        formattedValue = decimalFormat.format(value).replace(TARGET, REPLACEMENT);
        return formattedValue;
    }


    /**
     * @brief Get the drawable for vented selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Drawable getVentedOptionSelectionDrawable(Context context) {
        return Util.getDrawableResource(context, ResourceConstants.IC_CIRCLE_COMFORT_COOL_24);
    }

    /**
     * @brief Get the drawable for heated selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Drawable getHeatedOptionSelectionDrawable(Context context) {
        return Util.getDrawableResource(context, ResourceConstants.IC_CIRCLE_SELECTED_24);
    }

    /**
     * @brief Get the drawable for wheel selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Drawable getWheelOptionSelectionDrawable(Context context) {
        return Util.getDrawableResource(context, ResourceConstants.IC_CIRCLE_SELECTED_24);
    }

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Drawable getUnSelectionDrawable(Context context) {
        return Util.getDrawableResource(context, ResourceConstants.IC_CIRCLE_DISABLED_24);
    }

    /**
     * @breif Method to get the previous temperature on decrease click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getPrevTempValue(ClimateProperty property) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getPrevTempValue");
        if (property == null) {
            throw new OutOfRangeException("Property is null");
        }

        boolean autoType;
        if (property.getPropertyType() == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL
                || property.getPropertyType() == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            autoType = isFrontAutoTempStateType();
        } else {
            autoType = isRearAutoTempStateType();
        }
        TraceLog.log(Log.INFO, TAG, "getPrevTempValue_autotype" + autoType);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_AUTO_TYPE, autoType);
        TemperatureValue temperatureValue = new TemperatureValue();
        if (autoType) {
            int unit = ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT).getData();
            if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                float data = getPrevTempCelsius(property);
                temperatureValue.setCelsius(data);
                TraceLog.log(Log.INFO, TAG, "getPrevTempValue_celsius" + data);
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_AUTO_TYPE,
                        "getPrevTempValue_celsius" + data);

            } else {
                int data = getPrevTempFahrenheit(property);
                temperatureValue.setFahrenheit(data);
                TraceLog.log(Log.INFO, TAG, "getPrevTempValue_fahrenheit" + data);
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_AUTO_TYPE,
                        "getPrevTempValue_fahrenheit" + data);
            }
        } else {
            int data = getPrevTempManual(property);
            temperatureValue.setRotationAngle(data);
        }
        return temperatureValue;
    }


    /**
     * @breif Method to get the next temperature on decrease click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getIncreaseTemp(ClimateProperty property) throws OutOfRangeException {
        if (property == null) {
            throw new OutOfRangeException("Property is null");
        }

        boolean autoType;
        if (property.getPropertyType() == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL
                || property.getPropertyType() == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            autoType = isFrontAutoTempStateType();
        } else {
            autoType = isRearAutoTempStateType();
        }
        TraceLog.log(Log.INFO, TAG, "getIncreaseTemp_AutoType" + autoType);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_INCREASE_TEMP_AUTO_TYPE, autoType);
        TemperatureValue temperatureValue = new TemperatureValue();
        if (autoType) {
            int unit = ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT).getData();
            TraceLog.log(Log.INFO, TAG, "autotype getIncreaseTemp unit" + unit);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_INCREASE_TEMP_UNIT, unit);
            if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                float data = getNextTempCelsius(property);
                temperatureValue.setCelsius(data);
            } else {
                int data = getNextTempFahrenheit(property);
                temperatureValue.setFahrenheit(data);
            }
        } else {
            int data = getNextTempManual(property);
            temperatureValue.setRotationAngle(data);
            TraceLog.log(Log.INFO, TAG, "manual getIncreaseTemp data" + data);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_MANUAL_INCREASE_TEMP_UNIT, data);
        }
        return temperatureValue;
    }

    /**
     * @breif Method to get the next temperature on select click.
     * @param property For which property type.
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getSelectTemp(int property) throws OutOfRangeException {
        TemperatureValue temperatureValue = new TemperatureValue();
        int unit = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT).getData();
        TraceLog.log(Log.INFO, TAG, "getSelectTemp" + unit);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP, unit);
        if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
            float data = getSelectTempCelsius(property);
            temperatureValue.setCelsius(data);
        } else {
            int data = getSelectTempFahrenheit(property);
            temperatureValue.setFahrenheit(data);
        }
        int rotationAngle = getSelectRotationAngle(property);
        temperatureValue.setRotationAngle(rotationAngle);
        return temperatureValue;
    }

    /**
     * @breif Method to update the get the temp string.
     * @param status index value of the given temp.
     * @param zone current temp zone.
     * @return String data.
     */
    @Override
    public String getRelatedTemp(int zone, int status) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getRelatedTemp" + zone + "Status" + status);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_RELATED_TEMP, new Integer[]{zone, status});
        if (status < Constants.DEFAULT_INDEX_VALUE
                || status > Constants.TemperatureRange.RANGE_TWENTY_SEVEN) {
            throw new OutOfRangeException("Temp range error : " + status);
        }

        boolean autoType;
        if (zone == HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL
                || zone == HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL) {
            autoType = isFrontAutoTempStateType();
        } else {
            autoType = isRearAutoTempStateType();
        }

        String value;
        if (autoType) {
            if (ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT).getData()
                    == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                value = getValueOfCelsius(status);
                TraceLog.log(Log.INFO, TAG, "Temp_Unit_Celsius" + value);
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_TEMP_UNIT_CELSIOUS, value);
            } else {
                value = getValueOfFahrenheit(status);
                TraceLog.log(Log.INFO, TAG, "Temp_Unit_Fahrenheit" + value);
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_TEMP_UNIT_FAHRENHEIT, value);
            }
        } else {
            value = getValueOfManual(status);
        }
        return value;
    }

    /**
     * @breif Method to get the driver side.
     * @return Side position.
     */
    @Override
    public int getDriverSide() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
    }



    /**
     * @brief This method provides temperature unit.
     * @return String : Temperature unit value.
     */
    @Override
    public String getTemperatureUnit(Context context) {
        entryLog();
        String unitStr = "";
        int unit = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.TEMP_UNIT).getData();
        TraceLog.log(Log.INFO, TAG, "getTemperatureUnit" + unit);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_TEMP_UNIT, unit);
        if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
            unitStr = Util.getStringResource(context, ResourceConstants.VF_TEXT_UNIT_CELSIUS);
        } else {
            unitStr = Util.getStringResource(context, ResourceConstants.VF_TEXT_UNIT_FAHRENHEIT);
        }
        exitLog();
        return unitStr;
    }

    /**
     * @breif Method to get the  resource id of resources.
     * @param resourceName resource name.
     * @return resource ID.
     */
    @Override
    public int getStringResourceByName(Context context, String resourceName) {
        String packageName = context.getPackageName();
        return context.getResources().getIdentifier(resourceName, "string", packageName);
    }

    /**
     * @breif Method to get the air flow resources.
     * @param status air flow status whether on or off.
     * @return String data.
     */
    @Override
    public String getFrontTriModeResource(int status) {
        String value;
        if (ScreenConfig.getInstance().isTriModeAvailable()) {
            if (status != HvacServiceInterfaceConstants.ModeStatus.SNA) {
                status = ClimatePropertyPool.getInstance()
                        .getObservable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE).getData();
            }
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD_AND_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    value = ResourceConstants.GRAPHICS_COMFORT_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    value = ResourceConstants.GRAPHICS_COMFORT_FACE_AND_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    value = ResourceConstants.GRAPHICS_COMFORT_FACE;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD_AND_FACE;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD_AND_FACE_AND_FEET;
                    break;
                default:
                    value = ResourceConstants.GRAPHICS_COMFORT_CLIMATE;
                    break;
            }
        } else {
            status = ClimatePropertyPool.getInstance()
                    .getObservable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE).getData();
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    value = ResourceConstants.GRAPHICS_COMFORT_FACE;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    value = ResourceConstants.GRAPHICS_COMFORT_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    value = ResourceConstants.GRAPHICS_COMFORT_FACE_AND_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD_AND_FEET;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    value = ResourceConstants.GRAPHICS_COMFORT_WINDSHIELD;
                    break;
                default:
                    value = ResourceConstants.GRAPHICS_COMFORT_CLIMATE;
                    break;
            }
        }
        return value;
    }

    /**
     * @breif Method to get the rearair flow resources.
     * @param status air flow status whether on or off.
     * @return String data.
     */
    @Override
    public String getRearAirFlowResource(int status) {
        String value;
        int rearModeStatus = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_MODE).getData();
        int rearLockStatus = ClimatePropertyPool.getInstance()
                .getObservable(HvacServiceInterfaceConstants.FeatureKind.REAR_LOCK).getData();
        if (status == HvacServiceInterfaceConstants.ModeStatus.SNA) {
            rearModeStatus = HvacServiceInterfaceConstants.ModeStatus.SNA;
        }

        if (rearLockStatus == HvacServiceInterfaceConstants.LockedStatus.ON) {
            if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.FLR_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_UNLOCK_AND_FEET;
            } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.PNL_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_UNLOCK_AND_FACE;
            }  else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_UNLOCK_AND_FACE_AND_FEET;
            } else {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_UNLOCK;
            }
        } else {
            if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.FLR_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_LOCK_AND_FEET;
            } else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.PNL_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_LOCK_AND_FACE;
            }  else if (rearModeStatus == HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD) {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_LOCK_AND_FACE_AND_FEET;
            } else {
                value = ResourceConstants.GRAPHICS_COMFORT_REAR_LOCK;
            }
        }

        return value;
    }

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    @Override
    public boolean isFrontAutoTempStateType() {
        int status = getTempStateType(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE);
        return status != HvacServiceInterfaceConstants.TemperatureType.MANUAL;
    }

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    @Override
    public boolean isRearAutoTempStateType() {
        int status = getTempStateType(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE);
        return status != HvacServiceInterfaceConstants.TemperatureType.MANUAL;
    }

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    @Override
    public int getTempStateType(int type) {
        int isAutomatic;
        if (ClimatePropertyPool.getInstance().getObservable(type).getAvailability()) {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
        } else {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
        }
        return isAutomatic;
    }

    /**
     * @breif Method to clear the back stack*/
    @Override
    public void clearBackStack(FragmentManager manager) {
        int backStackCount = manager.getBackStackEntryCount();
        manager.getFragments();
        List<Fragment> childList = manager.getFragments();
        for (int i = 0; i < backStackCount; i++) {
            Fragment fragment = childList.get(i);
            if (fragment instanceof ClimateFrontFragment) {
                ClimateFrontFragment frontFrg = (ClimateFrontFragment) fragment;
                frontFrg.onPause();
                manager.popBackStackImmediate(ClimateFrontFragment.class.getSimpleName(),
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
            } else if (fragment instanceof ClimateFrontOffFragment) {
                ClimateFrontOffFragment offFrg = (ClimateFrontOffFragment) fragment;
                offFrg.onPause();
                manager.popBackStackImmediate(ClimateFrontOffFragment.class.getSimpleName(),
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
            } else if (fragment instanceof ClimateRearOffPage) {
                ClimateRearOffPage offFrg = (ClimateRearOffPage) fragment;
                offFrg.onPause();
                manager.popBackStackImmediate(ClimateRearOffPage.class.getSimpleName(),
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);

            } else if (fragment instanceof ClimateRearFragment) {
                ClimateRearFragment offFrg = (ClimateRearFragment) fragment;
                offFrg.onPause();
                manager.popBackStackImmediate(ClimateRearFragment.class.getSimpleName(),
                        FragmentManager.POP_BACK_STACK_INCLUSIVE);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "ClearBackStack Not a Climate Fragment");
            }

        }
    }

    /**
     * @breif Method to clear the back stack*/
    @Override
    public void clearWidgetBackStack(FragmentManager manager) {
        int backStackCount = manager.getBackStackEntryCount();
        List<Fragment> childList = manager.getFragments();
        for (int i = 0; i < backStackCount; i++) {
            Fragment fragment = childList.get(i);
            if (fragment instanceof ClimateFrontAutoOn617Frg) {
                ClimateFrontAutoOn617Frg frontFrg = (ClimateFrontAutoOn617Frg) fragment;
                frontFrg.onPause();
            } else if (fragment instanceof ClimateFrontAutoOn924Frg) {
                ClimateFrontAutoOn924Frg frontFrg = (ClimateFrontAutoOn924Frg) fragment;
                frontFrg.onPause();
            } else if (fragment instanceof ClimateFrontAutoOffFrg) {
                ClimateFrontAutoOffFrg offFrg = (ClimateFrontAutoOffFrg) fragment;
                offFrg.onPause();
            } else {
                TraceLog.log(Log.DEBUG, TAG, "ClearWidgetBackStack Not a Climate Fragment");
            }
            manager.popBackStackImmediate();
        }
    }

    /**
     * @breif Method to clear the back stack*/
    @Override
    public Drawable getSelectedRecirculationImage(Context context) throws ImageNotFoundError {
        Drawable drawable;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_BEV_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_WL_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_COMPASS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_RENEGADE_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDucatoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_DUCATO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isTipoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_TIPO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_TORO_MCA_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_HDCC_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DT_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_RU_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_PROMASTER_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isArgox()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_ARGOX_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isFastback()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_FASTBACK_RECIRCULATION_IMG);
        } else {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTED_BEV_RECIRCULATION_IMG);
        }
        return drawable;
    }

    /**
     * @breif Method to clear the back stack*/
    @Override
    public Drawable getActiveRecirculationImage(Context context) throws ImageNotFoundError {
        Drawable drawable;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_BEV_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_WL_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_COMPASS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_RENEGADE_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDucatoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_DUCATO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isTipoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_TIPO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_TORO_MCA_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isArgox()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_ARGOX_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isFastback()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_FASTBACK_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_HDCC_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DT_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_RU_RECIRCULATION_IMG);
        } else {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.ENABLE_BEV_RECIRCULATION_IMG);
        }
        return drawable;
    }

    /**
     * @breif Method to clear the back stack*/
    @Override
    public Drawable getDisableRecirculationImage(Context context) throws ImageNotFoundError {
        Drawable drawable;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_BEV_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_WL_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_COMPASS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_RENEGADE_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDucatoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_DUCATO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isTipoVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_TIPO_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_TORO_MCA_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isArgox()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_ARGOX_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isFastback()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_FASTBACK_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_HDCC_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DT_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_DS_RECIRCULATION_IMG);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.SELECTOR_RU_RECIRCULATION_IMG);
        } else {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLE_BEV_RECIRCULATION_IMG);
        }
        return drawable;
    }

    /**
     * @breif Method to get Temp Up arrow
     * */
    @Override
    public Drawable getTempUpArrow(Context context) {
        Drawable drawable;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_BEV_SELECTOR);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_WL_SELECTOR);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_COMPASS_SELECTOR);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_RENEGADE_SELECTOR);
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_TORO_MCA_SELECTOR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_HDCC_SELECTOR);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_DT_SELECTOR);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_DS_SELECTOR);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_RU_SELECTOR);
        } else {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_UP_BEV_SELECTOR);
        }

        return drawable;
    }

    /**
     * @breif Method to get Temp Up arrow
     * */
    @Override
    public Drawable getTempDownArrow(Context context) {
        Drawable drawable;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_BEV_SELECTOR);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_WL_SELECTOR);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_COMPASS_SELECTOR);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_RENEGADE_SELECTOR);
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_TORO_MCA_SELECTOR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_HDCC_SELECTOR);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_DT_SELECTOR);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_DS_SELECTOR);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_RU_SELECTOR);
        } else {
            drawable = Util.getDrawableResource(context,
                    ResourceConstants.IC_TEMP_DOWN_BEV_SELECTOR);
        }

        return drawable;
    }

    /**
     * @brief Get and store  screen resolution of the device.
     */
    @Override
    public void initScreenResolution(Context context) {
        /*
         * Updating the screen size.*/
        int screenSize = ScreenResolution.getInstance(context).getScreenSize();
        ScreenConfig.getInstance().setScreenSize(screenSize);
        TraceLog.log(Log.DEBUG, Constants.TAG, "Current Screen size :" + screenSize);
    }

    /**
     * @brief Method to get the index value of the Celsius temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfCelsius(float value) {
        Map<Integer, Float> temp = getTemperatureCelsiusRange();
        TraceLog.log(Log.INFO, TAG, "getIndexValueOfCelsius : " + temp.size());
        int index = Constants.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Float> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureCelsiusRange.INITIALIZATION) {
            index = DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @brief Method to get the index value of the Fahrenheit temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfFahrenheit(int value) {
        Map<Integer, Integer> temp = getTemperatureFahrenheitTempList();
        TraceLog.log(Log.INFO, TAG, "getIndexValueOfFahrenheit : " + temp.size());
        int index = Constants.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Integer> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
                break;
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureFahrenheitRange.INITIALIZATION) {
            index = DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @brief Method to get the index value of the Fahrenheit temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfManual(int value) {
        Map<Integer, Integer> temp = getRotationAngle();
        TraceLog.log(Log.INFO, TAG, "getIndexValueOfManual : " + temp.size());
        int index = Constants.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Integer> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
                break;
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureManualRange.INITIALIZATION) {
            index = DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @breif Method to get the prev Temp in Celsius.
     * @param property For given property.
     * @return Float value.
     */
    private float getPrevTempCelsius(ClimateProperty property) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getPrevTempCelsius");
        float selectedData;
        int index = property.getData();
        if (index < Constants.TemperatureRange.RANGE_ZERO
                || index > Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_ZERO) {
                selectedData = Constants.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData =  Util.getInstance().getTemperatureCelsiusRange().get(index - 1);
            }

        }
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_CELSIOUS, "selectedData " + selectedData);
        return selectedData;
    }

    /**
     * @breif Method to get the prev Temp in Fahrenheit.
     * @param property For given property.
     * @return int value.
     */
    private int getPrevTempFahrenheit(ClimateProperty property) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getPrevTempFahrenheit");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_FAHRENHEIT);
        int selectedData;
        int index = property.getData();
        if (index < Constants.TemperatureRange.RANGE_ZERO
                || index > Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_ZERO) {
                selectedData = Constants.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData =  Util.getInstance().getTemperatureFahrenheitTempList().get(index - 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the prev Temp in Manual.
     * @param property For given property.
     * @return int value.
     */
    private int getPrevTempManual(ClimateProperty property) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getPrevTempManual");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_PREV_TEMP_MANUAL);
        int selectedData;
        int index = property.getData();
        if (index < Constants.TemperatureRange.RANGE_ZERO
                || index > Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_ZERO) {
                selectedData = Constants.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData =  Util.getInstance().getRotationAngle().get(index - 1);
            }

        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Celsius.
     * @param property For given property.
     * @return Float value.
     */
    private float getNextTempCelsius(ClimateProperty property) throws OutOfRangeException {
        float selectedData;
        int index = property.getData();
        TraceLog.log(Log.INFO, TAG, "getNextTempCelsius" + index);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_CELSIOUS, index);
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData =  Util.getInstance()
                        .getTemperatureCelsiusRange().get(index);
            } else {
                selectedData = getTemperatureCelsiusRange().get(index + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Fahrenheit.
     * @param property For given property.
     * @return int value.
     */
    private int getNextTempFahrenheit(ClimateProperty property) throws OutOfRangeException {
        int selectedData;
        int index = property.getData();
        TraceLog.log(Log.INFO, TAG, "getNextTempFahrenheit" + index);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_FAHRENHEIT, index);
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData =  Util.getInstance()
                        .getTemperatureFahrenheitTempList().get(index);
            } else {
                selectedData = Util.getInstance()
                        .getTemperatureFahrenheitTempList().get(index + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in manual.
     * @param property For given property.
     * @return int value.
     */
    private int getNextTempManual(ClimateProperty property) throws OutOfRangeException {
        int selectedData;
        int index = property.getData();
        TraceLog.log(Log.INFO, TAG, "getNextTempManual" + index);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_NEXT_TEMP_MANUAL, index);
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            if (index == Constants.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData =  Util.getInstance()
                        .getRotationAngle().get(index);
            } else {
                selectedData = Util.getInstance()
                        .getRotationAngle().get(index + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Rotation Angle.
     * @param index For given property.
     * @return Float value.
     */
    private int getSelectRotationAngle(int index) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getSelectRotationAngle");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_SELECTED_ROTATION_ANGLE);
        int selectedData;
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            selectedData = getRotationAngle().get(index);
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Celsius.
     * @param index For given property.
     * @return Float value.
     */
    private float getSelectTempCelsius(int index) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getSelectTempCelsius");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP_CELSIOUS);
        float selectedData;
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            selectedData = getTemperatureCelsiusRange().get(index);
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Fahrenheit.
     * @param index For given property.
     * @return int value.
     */
    private int getSelectTempFahrenheit(int index) throws OutOfRangeException {
        TraceLog.log(Log.INFO, TAG, "getSelectTempFahrenheit");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_SELECTED_TEMP_FAHRENHEIT);
        int selectedData;
        if (index > Constants.TemperatureRange.RANGE_TWENTY_SIX
                || index < Constants.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp range error : " + index);
        } else {
            selectedData =  Util.getInstance()
                    .getTemperatureFahrenheitTempList().get(index);
        }
        return selectedData;
    }

    /**
     * @brief Method to get the String value of the Celsius temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    private String getValueOfCelsius(int index) {
        TraceLog.log(Log.INFO, TAG, "getValueOfCelsius");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_CELSIOUS);
        String data;
        if (index <= Constants.TemperatureRange.RANGE_ZERO) {
            data = ResourceConstants.CF_TEXT_TEMP_MIN;
        } else if (index >= Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            data = ResourceConstants.CF_TEXT_TEMP_MAX;
        } else {
            Map<Integer, Float> temp = getTemperatureCelsiusRange();
            Float value = temp.get(index);
            data = temperatureStringFormat(value);
        }
        return data;
    }

    /**
     * @brief Method to get the String value of the Fahrenheit temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    private String getValueOfFahrenheit(int index) {
        TraceLog.log(Log.INFO, TAG, "getValueOfFahrenheit");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_FAHRENHEIT);
        String data;
        if (index <= Constants.TemperatureRange.RANGE_ZERO) {
            data = ResourceConstants.CF_TEXT_TEMP_MIN;
        } else if (index >= Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            data = ResourceConstants.CF_TEXT_TEMP_MAX;
        } else {
            Map<Integer, Integer> temp = getTemperatureFahrenheitTempList();
            Integer value = temp.get(index);
            data = "" + value;
        }
        return data;
    }

    /**
     * @brief Method to get the String value of the Rotation angle temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    private String getValueOfManual(int index) {
        TraceLog.log(Log.INFO, TAG, "getValueOfManual");
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_GET_VALUE_TEMP_MANUAL);
        String data;
        if (index <= Constants.TemperatureRange.RANGE_ZERO) {
            data = ResourceConstants.CF_TEXT_TEMP_MIN;
        } else if (index >= Constants.TemperatureRange.RANGE_TWENTY_SIX) {
            data = ResourceConstants.CF_TEXT_TEMP_MAX;
        } else {
            Map<Integer, Integer> temp = getRotationAngle();
            Integer value = temp.get(index);
            data = "" + value;
        }
        return data;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param stringName : string resource name
     * @return : String -string value
     */
    public static String getStringResource(Context context, String stringName) {
        TraceLog.entryLog();
        String resourceString = "";
        if (stringName != null && context != null) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, CommonControlConstants.RESOURSE_TYPE_STRING, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param colorName : string resource name
     * @return : String -string value
     */
    public static int getColorResource(Context context, String colorName) {
        TraceLog.entryLog();
        int resourceColor = 0;
        if (colorName != null && context != null) {
            int resourceId = context.getResources()
                    .getIdentifier(colorName, CommonControlConstants.RESOURSE_TYPE_COLOR, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceColor = context.getColor(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceColor;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param drawableName : string resource name
     * @return : String -string value
     */
    public static Drawable getDrawableResource(Context context, String drawableName) {
        TraceLog.entryLog();
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_GET_DRAWABLE, "getDrawableResource"
                + drawableName);
        Drawable drawableResource = null;
        if (drawableName != null && context != null) {
            int resourceId = context.getResources()
                    .getIdentifier(drawableName, CommonControlConstants.RESOURSE_TYPE_DRAWABLE, PACKAGE_NAME);
            if (resourceId != 0) {
                sLogUtility.info(Constants.LOG_CLIMATE_HMI_GET_DRAWABLE, "getDrawableResource");
                drawableResource = context.getDrawable(resourceId);
            }
        }
        TraceLog.exitLog();
        return drawableResource;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @return : String -string value
     */
    public static Drawable getAirflowDashboardDrawable(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        ScreenConfig screenConfig = ScreenConfig.getInstance();
        if (screenConfig.isBevVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_BEV_SELECTOR);

        } else if (screenConfig.isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_COMPASS_SELECTOR);

        } else if (screenConfig.isGChreokeeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_WL_SELECTOR);

        } else if (screenConfig.isRenegadeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_RENEGADE_SELECTOR);

        } else if (screenConfig.isToroMcaVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_TORO_MCA_SELECTOR);

        } else if (screenConfig.isPromasterVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_637_SELECTOR);

        } else if (screenConfig.isHdccVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_HDCC_SELECTOR);

        } else if (screenConfig.isDsVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_DS_SELECTOR);

        } else if (screenConfig.isDtVehicle()) {

            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_DT_SELECTOR);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE,
                    "getAirflowDashboardDrawable DT" + drawableResource);

        } else if (screenConfig.isRuVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_RU_SELECTOR);

        } else {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_TORO_SELECTOR);
        }
        TraceLog.exitLog();
        return drawableResource;
    }

    /**
     * @brief : method to find the airflow floor drawable from hmi.common.resource
     * @param context : Context
     * @return : String -string value
     */
    public static Drawable getAirflowFloorDrawable(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        ScreenConfig screenConfig = ScreenConfig.getInstance();
        if (screenConfig.isBevVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_BEV_SELECTOR);

        } else if (screenConfig.isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_COMPASS_SELECTOR);

        } else if (screenConfig.isGChreokeeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_WL_SELECTOR);

        } else if (screenConfig.isRenegadeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_RENEGADE_SELECTOR);

        } else if (screenConfig.isToroMcaVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_TORO_MCA_SELECTOR);

        } else if (screenConfig.isPromasterVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_637_SELECTOR);

        } else if (screenConfig.isHdccVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_HDCC_SELECTOR);

        } else if (screenConfig.isDsVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_DS_SELECTOR);

        } else if (screenConfig.isDtVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_DT_SELECTOR);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE, "getAirflowFloorDrawable DT"
                    + drawableResource);

        } else if (screenConfig.isRuVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_RU_SELECTOR);

        } else {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_FLOOR_TORO_SELECTOR);
        }
        TraceLog.exitLog();
        return drawableResource;
    }

    /**
     * @brief : method to find the airflow floor drawable from hmi.common.resource
     * @param context : Context
     * @return : drawable -string value
     */
    public static Drawable getAirflowPanelbackground(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        drawableResource = Util.getDrawableResource(context,
                ResourceConstants.AIRFLOW_TILE_SELECTOR);
        return  drawableResource;
    }

    /**
     * @brief : method to find the airflow floor drawable from hmi.common.resource
     * @param context : Context
     * @return : drawable -string value
     */
    public static Drawable getAirflowPanelbackgroundSelected(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        drawableResource = Util.getDrawableResource(context,
                ResourceConstants.AIRFLOW_TILE_SELECTED);
        return  drawableResource;
    }

    /**
     * @brief : method to find the airflow floor drawable from hmi.common.resource
     * @param context : Context
     * @return : String -string value
     */
    public static Drawable getAirflowPanelFloorDrawable(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        ScreenConfig screenConfig = ScreenConfig.getInstance();
        if (screenConfig.isBevVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_BEV_SELECTOR);

        } else if (screenConfig.isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_COMPASS_SELECTOR);

        } else if (screenConfig.isGChreokeeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_WL_SELECTOR);

        } else if (screenConfig.isRenegadeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_RENEGADE_SELECTOR);

        } else if (screenConfig.isToroMcaVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_TORO_MCA_SELECTOR);

        } else if (screenConfig.isPromasterVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_637_SELECTOR);

        } else if (screenConfig.isHdccVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_HDCC_SELECTOR);

        } else if (screenConfig.isDsVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DS_SELECTOR);

        } else if (screenConfig.isDtVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DT_SELECTOR);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE, "getAirflowPanelFloorDrawable DT"
                    + drawableResource);


        } else if (screenConfig.isRuVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_RU_SELECTOR);

        } else {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_TORO_SELECTOR);

        }
        TraceLog.exitLog();
        return drawableResource;
    }

    /**
     * @brief : method to find the airflow windshield floor drawable from hmi.common.resource
     * @param context : Context
     * @return : String -string value
     */
    public static Drawable getAirflowWindshieldFloorDrawable(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        ScreenConfig screenConfig = ScreenConfig.getInstance();
        if (screenConfig.isBevVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_BEV_SELECTOR);

        } else if (screenConfig.isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_COMPASS_SELECTOR);

        } else if (screenConfig.isGChreokeeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_WL_SELECTOR);

        } else if (screenConfig.isRenegadeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_RENEGADE_SELECTOR);

        } else if (screenConfig.isToroMcaVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_TORO_MCA_SELECTOR);

        } else if (screenConfig.isPromasterVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_637_SELECTOR);

        } else if (screenConfig.isHdccVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_HDCC_SELECTOR);

        } else if (screenConfig.isDsVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DS_SELECTOR);

        } else if (screenConfig.isDtVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DT_SELECTOR);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE,
                    "getAirflowWindshieldFloorDrawable DT" + drawableResource);

        } else if (screenConfig.isRuVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_RU_SELECTOR);

        } else {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_TORO_SELECTOR);

        }
        TraceLog.exitLog();
        return drawableResource;
    }

    /**
     * @brief : method to find the airflow windshield floor drawable from hmi.common.resource
     * @param context : Context
     * @return : String -string value
     */
    public static Drawable getAirflowWindshieldDrawable(Context context) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        ScreenConfig screenConfig = ScreenConfig.getInstance();
        if (screenConfig.isBevVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_BEV_SELECTOR);

        } else if (screenConfig.isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_COMPASS_SELECTOR);

        } else if (screenConfig.isGChreokeeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_WL_SELECTOR);

        } else if (screenConfig.isRenegadeVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_RENEGADE_SELECTOR);

        } else if (screenConfig.isToroMcaVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_TORO_MCA_SELECTOR);

        } else if (screenConfig.isPromasterVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_637_SELECTOR);

        } else if (screenConfig.isHdccVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_HDCC_SELECTOR);

        } else if (screenConfig.isDsVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_DS_SELECTOR);

        } else if (screenConfig.isDtVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_DT_SELECTOR);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_AIRFLOW_DRAWABLE,
                    "getAirflowWindshieldDrawable DT" + drawableResource);

        } else if (screenConfig.isRuVehicle()) {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_RU_SELECTOR);

        } else {
            drawableResource = Util.getDrawableResource(context,
                    ResourceConstants.IC_AIRFLOW_DEFROST_TORO_SELECTOR);

        }
        TraceLog.exitLog();
        return drawableResource;
    }


    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneP(Context context) {
        return ScreenResolution.getInstance(context).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief Method to get Heated Steering Wheel level.
     * @param context : Current context.
     * @param seatPosition Seat position
     * @param maxLevel Max level
     * @param isUpdate : Whether on status changed after view added
     * @return int : Heated Steering Wheel level.
     */
    @Override
    public Drawable getCurrentVentedSeatDrawable(Context context, int seatPosition,
                                                 int maxLevel, int currentStatus, boolean isUpdate) {
        int level;
        int featureId;
        int currentLevel;

        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            featureId = ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
            currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS) == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        } else {
            featureId = ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
            currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS) == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        }

        /* Max level from Preference when service not initialised*/
        if (currentStatus != INVALID_DATA_VALUE) {
            currentLevel = currentStatus;
        }

        /* Max level from Preference when service not initialised*/
        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }
        return getVentedSeatDrawable(context, featureId, level, currentLevel, seatPosition, isUpdate);
    }

    /**
     * @brief Method to get Vented indicator drawable.
     * @param context : Current context.
     * @param seatPosition Seat position
     * @param maxLevel Max level
     * @param currentStatus : Current seat status
     * @param isUpdate : Whether on status changed after view added
     * @return int : Heated Steering Wheel level.
     */
    @Override
    public Drawable getCurrentVentedIndicatorDrawable(Context context, int seatPosition, int maxLevel,
                                                      int currentStatus, boolean isUpdate) {
        int currentLevel = currentStatus;
        int featureId;
        int level;

        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            featureId = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS)
                        == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        } else {
            featureId = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS)
                        == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;
                }
            }
        }

        /* Max level from Preference when service not initialised*/
        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }

        Drawable drawable;
        Drawable[] drawableArray = getVentedIndicatorSeatDrawable(context, seatPosition, level);
        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisableIndicatorVentedSeatDrawable(context, seatPosition, level);
        } else {
            drawable = getSeatLevelDrawableFromArr(featureId, drawableArray, currentLevel, level, isUpdate);
        }
        return drawable;
    }

    /**
     * @brief Method to get Heated Steering Wheel level.
     * @param context : Current context.
     * @param maxLevel : Maximum levels
     * @param currentStatus Current status
     * @param isUpdate : Whether on status changed after view added
     * @return int : Heated Steering Wheel level.
     */
    @Override
    public Drawable getCurrentHeatedSteeringWheelDrawable(Context context, int maxLevel,
                                                          int currentStatus, boolean isUpdate) {
        int level = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();

        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }
        int currentLevel = currentStatus;

        if (currentStatus == Constants.INVALID_DATA_VALUE) {
            currentLevel = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL).getData();

            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS)
                    == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        }
        return getHeatedSteeringWheelDrawable(context, level, currentLevel, isUpdate);
    }

    /**
     * @brief Method to get Heated Steering Wheel level.
     * @param context : Current context.
     * @param maxLevel : Maximum levels
     * @param currentStatus : Curent status.
     * @param isUpdate : Whether on status changed after view added
     * @return int : Heated Steering Wheel level.
     */
    @Override
    public Drawable getCurrentHeatedSteeringWheelIndicatorDrawable(Context context, int maxLevel,
                                                                   int currentStatus, boolean isUpdate) {

        int currentLevel = currentStatus;
        if (currentLevel == INVALID_DATA_VALUE) {
            currentLevel = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL)
                    .getData();

            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS)
                    == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        }

        int level = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();

        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }

        Drawable drawable;
        Drawable[] drawableArray = getHeatedWheelIndicatorDrawable(context, level);
        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisabledIndicatorHeatWheelDrawable(context, level);
        } else {
            drawable = getSteeringWheelLevelDrawableFromArr(drawableArray, currentLevel, level, isUpdate);
        }
        return drawable;
    }

    /**
     * @breif Method to get the other vented seat drawable.
     * @param context Current context.
     * @param maxLevel Current level.
     * @param isUpdate : Whether on status changed after view added
     * @return Drawable icon drawable
     */
    private Drawable getVentedSeatDrawable(Context context, int featureId, int maxLevel, int currentStatus,
                                           int seatPosition, boolean isUpdate) {

        int currentLevel = currentStatus;
        int level;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;
                }
            }
        }

        /* Max level from Preference when service not initialised*/
        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }

        Drawable drawable;
        Drawable[] drawableArray = (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER)
                ? getOtherVentedLeftSeatDrawable(context, level)
                : getOtherVentedRightSeatDrawable(context, level);
        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisableVentedSeatDrawable(context, level, seatPosition);
        } else {
            drawable = getSeatLevelDrawableFromArr(featureId, drawableArray, currentLevel, level, isUpdate);
        }

        return drawable;
    }

    /**
     * @breif Method to get the other Heated SteeringWheel drawable.
     * @param context Current context.
     * @param currentStatus Current level.
     * @param isUpdate : Whether on status changed after view added
     * @return Drawable.
     */
    private Drawable getHeatedSteeringWheelDrawable(Context context, int maxLevel, int currentStatus,
                                                    boolean isUpdate) {
        int currentLevel = currentStatus;
        if (currentLevel == INVALID_DATA_VALUE) {
            currentLevel = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL)
                    .getData();

            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        }

        int level = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();

        if (maxLevel != INVALID_DATA_VALUE) {
            level = maxLevel;
        }

        Drawable drawable;
        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisableHeatedWheelDrawableOnModelBased(context);
        } else {
            Drawable[] drawableArray = getHeatedWheelDrawableOnModelBased(context);
            drawable = getSteeringWheelLevelDrawableFromArr(drawableArray, currentLevel, level, isUpdate);
        }

        return drawable;
    }

    /**
     * @brief Method to get Heated Seat Drawable.
     * @param context : Current context.
     * @param maxLevel : Max level
     * @param isUpdate : Whether on status changed after view added
     * @return drawable : Heated Seat Drawable.
     */
    @Override
    public Drawable getCurrentHeatedSeatDrawable(Context context, int seatPosition,
                                                 int maxLevel, int currentStatus, boolean isUpdate) {
        int levels;
        int featureId;
        int currentLevel;

        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            featureId = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
            levels = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();

            currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS) == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }

        } else {
            featureId = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
            levels = ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
            currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
            if (ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS).getData()
                    == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS) == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

            }
        }

        if (currentStatus != INVALID_DATA_VALUE) {
            currentLevel = currentStatus;
        }

        if (maxLevel != INVALID_DATA_VALUE) {
            levels = maxLevel;
        }
        return getHeatedSeatDrawable(context, featureId, levels, currentLevel, seatPosition, isUpdate);
    }

    /**
     * @brief Method to get Heated Seat Drawable.
     * @param context : Current context.
     * @param maxLevel : Max level
     * @param currentStatus : Current level
     * @param isUpdate : Whether update
     * @return drawable : Heated Seat Drawable.
     */
    @Override
    public Drawable getCurrentHeatedIndicatorDrawable(Context context, int seatPosition, int maxLevel,
                                                      int currentStatus, boolean isUpdate) {
        int currentLevel = currentStatus;
        int featureId;
        int levels;

        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            featureId = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
            levels = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();

                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS)
                        == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        } else {
            featureId = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
            levels = ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT || getSeatWorkingConditions(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS)
                        == Constants.CLIMATE_SEAT_FEATURE_NOT_WORKING) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        }

        if (maxLevel != INVALID_DATA_VALUE) {
            levels = maxLevel;
        }

        Drawable[] drawableArray = getHeatedIndicatorSeatDrawable(context, seatPosition, levels);
        Drawable drawable;
        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisableIndicatorHeatSeatDrawable(context, seatPosition, levels);
        } else {
            drawable = getSeatLevelDrawableFromArr(featureId, drawableArray, currentLevel, levels, isUpdate);
        }
        return drawable;
    }

    /**
     * @breif Method to get the other vented seat drawable.
     * @param context Current context.
     * @param seatLevel Current level.
     * @param seatPosition Position
     * @param isUpdate : Whether on status changed after view added
     * @return Drawable.
     */
    private Drawable getHeatedSeatDrawable(Context context, int featureId, int seatLevel,
                                           int currentStatus, int seatPosition, boolean isUpdate) {

        int currentLevel = currentStatus;
        int levels;

        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            levels = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();

                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        } else {
            levels = ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
            if (currentStatus == Constants.INVALID_DATA_VALUE) {
                currentLevel = ClimatePropertyPool.getInstance().getSeatObservable(featureId).getData();
                if (ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS).getData()
                        == FAIL_STATUS_PRESENT) {
                    currentLevel = COMFORT_SHORTCUT_FAIL_STATUS;

                }
            }
        }

        if (seatLevel != INVALID_DATA_VALUE) {
            levels = seatLevel;
        }

        Drawable drawable;
        Drawable[] drawableArray = (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER)
                ? getOtherHeatedLeftSeatDrawable(context, levels)
                : getOtherHeatedRightSeatDrawable(context, levels);

        if (currentLevel < Constants.DEFAULT_INDEX_VALUE) {
            drawable = getDisableHeatedSeatDrawable(context, levels, seatPosition);
        } else {
            drawable = getSeatLevelDrawableFromArr(featureId, drawableArray, currentLevel, levels, isUpdate);
        }


        return drawable;
    }

    /**
     * @brief Method to get icon from drawable.
     * @param drawable : drawable resource
     * @return Icon : for the resource.
     */
    public static Icon getIconFromDrawable(Drawable drawable) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (drawable instanceof VectorDrawable) {
            VectorDrawable vectorDrawable = (VectorDrawable) drawable;
            drawable = vectorDrawable.getCurrent();
        }
        if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layerDrawable = (LayerDrawable) drawable;
            final int width = layerDrawable.getIntrinsicWidth();
            final int height = layerDrawable.getIntrinsicHeight();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            layerDrawable.setBounds(0, 0, width, height);
            layerDrawable.draw(new Canvas(bitmap));
        } else {
            TraceLog.log(Log.DEBUG, TAG, "Not a Drawable");
        }
        Icon icon = null;
        if (bitmap != null) {
            icon = Icon.createWithBitmap(bitmap);
        }
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @brief Method to get Bitmap from drawable.
     * @param drawable : drawable resource
     * @return bitmap : for the resource.
     */
    public static Bitmap getBitmapFromVectorDrawable(Drawable drawable) {
        Bitmap bitmap = null;
        if (drawable != null) {
            bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                    drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        }

        return bitmap;
    }

    /**
     * @brief Method to get shortcut item image in Seats & Wheel Fragment.
     * @param context : context.
     * @param controlId : shortcut comfort Id.
     * @param status : selection status of comfort in shortcut.
     *@return Drawable : source image.
     */
    @Override
    public Drawable getComfortListItemDrawable(Context context, int controlId, boolean status) {
        Drawable shortcutImage = null;
        switch (controlId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT :
                if (status) {
                    shortcutImage = getDriverHeatedSeatIcon(context);
                } else {
                    shortcutImage = getDisableDriverHeatedSeatIcon(context);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT :
                if (status) {
                    shortcutImage = getDriverVentedSeatIcon(context);
                } else {
                    shortcutImage = getDisableDriverVentedSeatIcon(context);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT :
                if (status) {
                    shortcutImage = getPassengerHeatedSeatIcon(context);
                } else {
                    shortcutImage = getDisablePassengerHeatedSeatIcon(context);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT :
                if (status) {
                    shortcutImage = getPassengerVentedSeatIcon(context);
                } else {
                    shortcutImage = getDisablePassengerVentedSeatIcon(context);
                }
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL :
                if (status) {
                    shortcutImage = getHeatedSteeringWheelIcon(context);
                } else {
                    shortcutImage = getDisableHeatedWheelDrawableOnModelBased(context);
                }
                break;
            default:
                TraceLog.log(Constants.TAG, "Invalid Control Id");
                break;
        }
        return shortcutImage;
    }


    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    @Override
    public Drawable getDriverHeatedSeatIcon(Context context) {
        Drawable drawable;
        Drawable[] heatedSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            heatedSeatDrawable = getHeatedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            heatedSeatDrawable = getHeatedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        int level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();

        if (level < heatedSeatDrawable.length) {
            drawable = heatedSeatDrawable[level];
        } else {
            drawable = heatedSeatDrawable[0];
        }

        return drawable;
    }

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    @Override
    public Drawable getDriverVentedSeatIcon(Context context) {
        Drawable drawable;
        Drawable[] ventedSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            ventedSeatDrawable = getVentedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOnModelBased Vented LEFT called for icon");
        } else {
            ventedSeatDrawable = getVentedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        int level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();

        if (level < ventedSeatDrawable.length) {
            drawable = ventedSeatDrawable[level];
        } else {
            drawable = ventedSeatDrawable[0];
        }

        return drawable;
    }

    private int getDriverSeatZone() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_SEAT_ZONE).getData();
    }

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    @Override
    public Drawable getPassengerHeatedSeatIcon(Context context) {
        Drawable drawable;
        Drawable[] heatedSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {

            heatedSeatDrawable = getHeatedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            heatedSeatDrawable = getHeatedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
            TraceLog.log(Log.WARN, TAG, "getHeatedLeftSeatDrawableOnModelBased Heated LEFT called for icon");

        }
        int level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();

        if (level < heatedSeatDrawable.length) {
            drawable = heatedSeatDrawable[level];
        } else {
            drawable = heatedSeatDrawable[0];
        }

        return drawable;
    }

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    @Override
    public Drawable getPassengerVentedSeatIcon(Context context) {
        Drawable drawable;
        Drawable[] ventedSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            ventedSeatDrawable = getVentedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            ventedSeatDrawable = getVentedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        int level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();

        if (level < ventedSeatDrawable.length) {
            drawable = ventedSeatDrawable[level];
        } else {
            drawable = ventedSeatDrawable[0];
        }

        return drawable;
    }
    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */

    @Override
    public Drawable getDisableDriverHeatedSeatIcon(Context context) {
        Drawable heatedDisableSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            heatedDisableSeatDrawable = getDisableHeatedLeftSeatDrawableOnModelBased(context,
                        ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            heatedDisableSeatDrawable = getDisableHeatedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return heatedDisableSeatDrawable;
    }
    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */

    @Override
    public Drawable getDisableDriverVentedSeatIcon(Context context) {
        Drawable ventedDisableSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            ventedDisableSeatDrawable = getDisableVentedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            ventedDisableSeatDrawable = getDisableVentedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return ventedDisableSeatDrawable;
    }
    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */

    @Override
    public Drawable getDisablePassengerHeatedSeatIcon(Context context) {

        Drawable heatedDisableSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            heatedDisableSeatDrawable = getDisableHeatedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            heatedDisableSeatDrawable = getDisableHeatedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return heatedDisableSeatDrawable;
    }
    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */

    @Override
    public Drawable getDisablePassengerVentedSeatIcon(Context context) {
        Drawable ventedDisableSeatDrawable;
        if (getDriverSeatZone() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            ventedDisableSeatDrawable = getDisableVentedRightSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            ventedDisableSeatDrawable = getDisableVentedLeftSeatDrawableOnModelBased(context,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return ventedDisableSeatDrawable;
    }

    /**
     * @brief Method to get shortcut image.
     * @param context : context.
     * @return Drawable : source image.
     */
    @Override
    public Drawable getHeatedSteeringWheelIcon(Context context) {
        Drawable drawable;
        Drawable[] steeringWheelDrawable = getHeatedWheelDrawableOnModelBased(context);
        int level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();

        if (level < steeringWheelDrawable.length) {
            drawable = steeringWheelDrawable[level];
        } else {
            drawable = steeringWheelDrawable[0];
        }

        return drawable;
    }


    /**
     * @brief Method to get Steering Wheel Level image from array
     * @param drawableArray : Drawable array.
     * @param currentLevel : Current level.
     * @param maxLevel : Max level.
     * @param isUpdate : Whether on status changed after view added
     * @return Drawable : source image.
     */
    private Drawable getSteeringWheelLevelDrawableFromArr(Drawable[] drawableArray,
                                                          int currentLevel, int maxLevel, boolean isUpdate) {
        Drawable drawable;
        int mode = calculateSteeringMode(currentLevel, maxLevel);
        if (mode >= drawableArray.length) {
            mode = DEFAULT_INDEX_VALUE;
        }
        /* In case of invalid level status show either Off or previous valid index stored  */
        if (mode < Constants.DEFAULT_INDEX_VALUE) {
            if (isUpdate && mCurrentValidHswStatus != INVALID_DATA_VALUE) {
                drawable = drawableArray[mCurrentValidHswStatus];
            } else {
                drawable = drawableArray[DEFAULT_INDEX_VALUE];
            }
        } else {
            /* No need to update when max level is not valid*/
            if (maxLevel != INVALID_DATA_VALUE) {
                mCurrentValidHswStatus = mode;
            }
            drawable = drawableArray[mode];
        }

        return drawable;
    }


    /**
     * @brief Method to get Seat Level image from array
     * @param featureId Seat feature ID
     * @param drawableArray : Drawable array.
     * @param currentLevel : Current level.
     * @param maxLevel : Max level.
     * @param isUpdate : Whether on status changed after view added
     * @return Drawable : source image.
     */
    private Drawable getSeatLevelDrawableFromArr(int featureId, Drawable[] drawableArray,
                                                 int currentLevel, int maxLevel, boolean isUpdate) {
        Drawable drawable;
        int mode = calculateSeatMode(currentLevel, maxLevel);
        if (mode >= drawableArray.length) {
            mode = DEFAULT_INDEX_VALUE;
        }
        if (mode < Constants.DEFAULT_INDEX_VALUE) {
            int prevValue = getSavedValidSeatLevel(featureId);
            /* In case of invalid level status show either Off or previous valid index stored */
            if (isUpdate && prevValue != INVALID_DATA_VALUE) {
                drawable = drawableArray[prevValue];
            } else {
                drawable = drawableArray[DEFAULT_INDEX_VALUE];
            }
        } else {
            /* No need to update when max level is not valid*/
            if (maxLevel != INVALID_DATA_VALUE) {
                setValidSeatLevel(featureId, mode);
            }
            drawable = drawableArray[mode];
        }

        return drawable;
    }


    /**
     * @brief Method to set valid seat status
     * @param featureId  : Seat feature Id
     * @param mode : valid status mode
     */
    private void setValidSeatLevel(int featureId, int mode) {
        switch (featureId) {
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                mCurrentValidFlhsStatus = mode;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                mCurrentValidFrhsStatus = mode;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                mCurrentValidFlvsStatus = mode;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                mCurrentValidFrvsStatus = mode;
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Feature Id");
        }
    }


    /**
     * @brief Method to get saved valid seat status
     * @param featureId  : Seat feature Id
     * @return mode : valid status mode
     */
    private int getSavedValidSeatLevel(int featureId) {
        int mode = INVALID_DATA_VALUE;
        switch (featureId) {
            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT:
                mode = mCurrentValidFlhsStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT:
                mode = mCurrentValidFrhsStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT:
                mode = mCurrentValidFlvsStatus;
                break;

            case ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT:
                mode = mCurrentValidFrvsStatus;
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Feature Id");
        }

        return mode;
    }


    /**
     * @brief Method to get Comfort Shortcut drawable
     * @param context  : Current Context
     * @param shortcutOption : ComfortShortcutOption
     * @return Drawable : Shortcut Drawable
     */
    @Override
    public ComfortShortcutListItem getComfortShortcutItem(Context context, ComfortShortcutOption shortcutOption) {

        String shortcutTitleKey = getShortcutTitle(shortcutOption);

        Drawable shortcutDrawable = Util.getInstance().getShortcutItemDrawable(context, shortcutOption.getComfortId(),
                shortcutOption.getComfortStatus(), shortcutOption.getMaxLevel());
        Drawable shortcutIndicatorDrawable = Util.getInstance().getShortcutIndicatorDrawable(context,
                shortcutOption.getComfortId(), shortcutOption.getComfortStatus(), shortcutOption.getMaxLevel());
        ComfortShortcutListItem comfortShortcutListItem = new ComfortShortcutListItem(
                shortcutOption.getComfortId(), shortcutTitleKey, shortcutOption.getComfortStatus(),
                true, shortcutOption.getWidgetId(), shortcutOption.getMaxLevel(), Constants.WIDGET_SIZE_H100_W50);
        comfortShortcutListItem.setDrawable(shortcutDrawable);
        comfortShortcutListItem.setIndicatorDrawable(shortcutIndicatorDrawable);
        comfortShortcutListItem.setMaxLevel(shortcutOption.getMaxLevel());
        comfortShortcutListItem.setStatus(shortcutOption.getComfortStatus());

        return comfortShortcutListItem;
    }



    /**
     * @brief Method to get Comfort Shortcut drawable
     * @param context                 : Current Context
     * @param comfortId : Seat kind id
     * @param currentStatus : Seat status
     * @return Drawable : Shortcut Drawable
     */
    @Override
    public Drawable getShortcutItemDrawable(Context context, int comfortId, int currentStatus,
                                            int maxLevel) {
        Drawable shortcutDrawable = null;
        int driverSide = Util.getInstance().getComfortShortcutDriverSide(comfortId);
        switch (comfortId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                shortcutDrawable = getCurrentHeatedSeatDrawable(context, driverSide,
                        maxLevel, currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                shortcutDrawable = getCurrentVentedSeatDrawable(context, driverSide, maxLevel,
                        currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                shortcutDrawable = getCurrentHeatedSeatDrawable(context, driverSide, maxLevel,
                        currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                shortcutDrawable = getCurrentVentedSeatDrawable(context, driverSide, maxLevel,
                        currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                shortcutDrawable = getCurrentHeatedSteeringWheelDrawable(context, maxLevel,
                        currentStatus, true);
                break;
            default:
                TraceLog.log(Constants.TAG, "Invalid Comfort Id");
                break;
        }
        return shortcutDrawable;
    }

    /**
     * @brief Method to get Comfort Shortcut indicator drawable
     * @param context   : Current Context
     * @param comfortId : Seat kind id
     * @param currentStatus : Seat status
     * @return Drawable : Shortcut Drawable
     */
    @Override
    public Drawable getShortcutIndicatorDrawable(Context context, int comfortId, int currentStatus,
                                            int maxLevel) {
        Drawable shortcutIndicatorDrawable = null;

        switch (comfortId) {
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                shortcutIndicatorDrawable = getCurrentHeatedIndicatorDrawable(context,
                        getComfortShortcutDriverSide(comfortId), maxLevel, currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                shortcutIndicatorDrawable = getCurrentVentedIndicatorDrawable(context,
                        getComfortShortcutDriverSide(comfortId), maxLevel, currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                shortcutIndicatorDrawable = getCurrentHeatedIndicatorDrawable(context,
                        getComfortShortcutDriverSide(comfortId), maxLevel, currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                shortcutIndicatorDrawable = getCurrentVentedIndicatorDrawable(context,
                        getComfortShortcutDriverSide(comfortId), maxLevel, currentStatus, true);
                break;
            case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                shortcutIndicatorDrawable = getCurrentHeatedSteeringWheelIndicatorDrawable(context,
                        maxLevel, currentStatus, true);
                break;
            default:
                TraceLog.log(Constants.TAG, "Invalid Comfort Id");
                break;
        }
        return shortcutIndicatorDrawable;
    }


    /**
     * @brief Method to get driver side for shortcut.
     * @param comfortId  : Shortcut String data.
     */
    @Override
    public int getComfortShortcutDriverSide(int comfortId) {
        int driverSide;
        if (Util.getInstance().getDriverSide()
                == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                    || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT) {
                driverSide = ComfortSeatInterfaceConstants.SeatPosition.DRIVER;
            } else {
                driverSide = ComfortSeatInterfaceConstants.SeatPosition.PASS;
            }
        } else {
            if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                    || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT) {
                driverSide = ComfortSeatInterfaceConstants.SeatPosition.PASS;
            } else {
                driverSide = ComfortSeatInterfaceConstants.SeatPosition.DRIVER;
            }
        }
        return driverSide;
    }

    /**
     * @brief Method to get source name for shortcut.
     * @param shortcutStringData  : Shortcut String data.
     * @return String : source name.
     */
    public static ComfortShortcutListItem getFormattedShortcutListItem(String shortcutStringData) {

        ComfortShortcutListItem shortcutListItem = null;
        List<String> shortcutDataList = Arrays.asList(shortcutStringData.split(Constants.COMMA_DELIMITER));
        String id = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_ID);
        String titleKey = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_TITLE_KEY);
        String enabledStatusStr = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex
                .COMFORT_ENABLED_STATUS);
        boolean enabledStatus = !TextUtils.isEmpty(enabledStatusStr) && Boolean.getBoolean(enabledStatusStr);
        String shortcutId = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_SHORTCUT_ID);
        String status = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_STATUS);

        int maxLevel = INVALID_LEVEL;
        if (Constants.ComfortShortcutListItemDataIndex.COMFORT_MAXLEVEL < shortcutDataList.size()
                && !TextUtils.isEmpty(
                        shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_MAXLEVEL))) {
            maxLevel = Integer.parseInt(shortcutDataList
                    .get(Constants.ComfortShortcutListItemDataIndex.COMFORT_MAXLEVEL));
        }

        String widgetSize = Constants.WIDGET_SIZE_H100_W50;
        if (Constants.ComfortShortcutListItemDataIndex.COMFORT_WIDGET_SIZE < shortcutDataList.size()
                && !TextUtils.isEmpty(shortcutDataList.get(Constants
                .ComfortShortcutListItemDataIndex.COMFORT_WIDGET_SIZE))) {
            widgetSize = shortcutDataList.get(Constants.ComfortShortcutListItemDataIndex.COMFORT_WIDGET_SIZE);
        }

        try {
            if (!TextUtils.isEmpty(id)) {
                shortcutListItem = new ComfortShortcutListItem(Integer.parseInt(id), titleKey,
                        Integer.parseInt(status), enabledStatus, Integer.parseInt(shortcutId), maxLevel, widgetSize);
            }
        } catch (NumberFormatException e) {
            TraceLog.log(Log.ERROR, Constants.TAG, e.getMessage());
        }

        return shortcutListItem;
    }

    /**
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    @Override
    public Drawable getDisableIndicatorVentedSeatDrawable(Context context, int seatPosition, int maxLevel) {
        int level = maxLevel;
        Drawable mDrawable;

        if (maxLevel == INVALID_DATA_VALUE) {
            if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
            } else {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
            }
        }

        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisabledDrawableOfToroMcaVehicle(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisabledDrawableOfBevVehicle(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisabledDrawableOfRenegadeVehicle(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisabledDrawableOfCompassVehicle(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisabledDrawableOfWlVehicle(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisabledDrawableOfHdccVehicle(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisabledDrawableOfDsVehicle(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisabledDrawableOfDtVehicle(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisabledDrawableOfRuVehicle(context, level);
        } else {
            mDrawable = getDisabledDrawableOfBevVehicle(context, level);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the indicator drawables for ToroMca vehicle
     */
    public Drawable getDisabledDrawableOfToroMcaVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfBevVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfRenegadeVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE);
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfCompassVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS);
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfWlVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfHdccVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfDtVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfDsVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS);

        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisabledDrawableOfRuVehicle(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_VENT_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU);

        }
        return mDrawable;
    }

    /**
     * @param context      current context
     * @param seatPosition seat position.
     * @param maxLevel : Max level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    @Override
    public Drawable[] getVentedIndicatorSeatDrawable(Context context, int seatPosition, int maxLevel) {
        int level = maxLevel;

        if (maxLevel == INVALID_DATA_VALUE) {
            if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
            } else {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
            }
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getVentedIndicatorSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getVentedIndicatorSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_TORO_MCA)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_TORO_MCA)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_BEV)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_BEV)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RENEGADE)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_RENEGADE)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_COMPASS)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_COMPASS)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_WL),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_WL)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_HDCC)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_HDCC)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DT),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_DT)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DS),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DS)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_DS)};
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable[] getVentedIndicatorSeatDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_VENT_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RU),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RU)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_VENT_RU)};
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param seatPosition current seat position
     * @param levels Max level of Seats
     * @return Drawables.
     * @breif Get heated seat indicator disabled drawable
     */
    @Override
    public Drawable getDisableIndicatorHeatSeatDrawable(Context context, int seatPosition, int levels) {
        int level;
        Drawable mDrawable;
        level = levels;
        if (levels == Constants.INVALID_DATA_VALUE) {
            if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
            } else {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
            }
        }

        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param maxLevel Max level of Seats
     * @return Drawables.
     * @breif Get heated seat indicator disabled drawable
     */
    @Override
    public Drawable getDisabledIndicatorHeatWheelDrawable(Context context, int maxLevel) {
        int level = maxLevel;
        Drawable mDrawable;
        if (maxLevel == Constants.INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();
        }
        sLogUtility.info(Constants.LOG_DISABLED_SHORTCUT_INDICATOTOR_LEVEL, level);
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableIndicatorHeatSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_BEV);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_BEV);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RENEGADE);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_COMPASS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_WL);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_HDCC);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_HDCC);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_DS);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_DT);
        }
        return mDrawable;
    }

    /**
     * @param context : Current context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get the heated seat indicator disabled drawable
     */
    public Drawable getDisableIndicatorHeatSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RU);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_INDICATOR_HEAT_RU);
        }
        return mDrawable;
    }

    /**
     * @param context      Current context.
     * @param seatPosition seat position.
     * @param maxLevel seat level.
     * @return Drawable.
     * @breif Method to get the drawable of indicators.
     */
    @Override
    public Drawable[] getHeatedIndicatorSeatDrawable(Context context, int seatPosition, int maxLevel) {
        int level = maxLevel;

        if (maxLevel == INVALID_DATA_VALUE) {
            if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
            } else {
                level = ClimatePropertyPool.getInstance()
                        .getSeatObservable(ComfortSeatInterfaceConstants
                                .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
            }
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfRu(context, level);
        } else {
            mDrawable = getHeatedIndicatorDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the drawable of indicators.
     * @param context  Current context.
     * @param maxLevel Max level
     * @return Drawable.
     */
    @Override
    public Drawable[] getHeatedWheelIndicatorDrawable(Context context, int maxLevel) {
        int level = maxLevel;

        if (level == INVALID_DATA_VALUE) {
            level = ClimatePropertyPool.getInstance().getSeatObservable(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS).getData();
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getHeatedIndicatorDrawableOfRu(context, level);
        } else {
            mDrawable = getHeatedIndicatorDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     * @breif Get heated Indicator drawable.
     */
    public Drawable[] getHeatedIndicatorDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_BEV),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_BEV)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_BEV)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RENEGADE)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_RENEGADE)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_COMPASS)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_COMPASS)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_WL),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_WL)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_HDCC)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_HDCC)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DT),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_DT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DS),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DS)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_DS)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated Indicator drawable.
     * @param context : Current Context
     * @param level   : Current level
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.LOW_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_INDICATOR_HEAT_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RU),
                    Util.getDrawableResource(context, ResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RU)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_INDICATOR_HEAT_RU)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param seatPosition current seat position
     * @return Drawables.
     */
    @Override
    public Drawable getDisableVentedLeftSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        Drawable mDrawable;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
        }

        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableVentedLeftSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableVentedLeftSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfPromaster(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_PROMASTER);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param seatPosition seat position.
     * @return Drawables.
     */
    @Override
    public Drawable[] getVentedLeftSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getVentedLeftSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getVentedLeftSeatDrawableOfBev(context, level);
        }
        TraceLog.log(Log.INFO, TAG, "VentedLeftSeatDrawable : level " + level + ", mDrawable :"
                + mDrawable.length);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_VENTED_LEFT_SEAT_DRAWABLE,
                new Integer[]{level, mDrawable.length});
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_TORO_MCA)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_BEV_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_BEV_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_BEV)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RENEGADE_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_RENEGADE)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_COMPASS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_COMPASS)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_WL_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_WL_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfPromaster(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_PROMASTER_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_PROMASTER)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOfHdcc called icon hddc level 3");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_HDCC_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOfHdcc called icon hddc level 2");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOfHdcc called icon hddc level 1");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOfHdcc called icon hddc level 0");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT)};
        }
        TraceLog.log(Log.WARN, TAG, "getVentedLeftSeatDrawableOfHdcc called icon hddc");
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DS_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DT_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DT_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context : current context
     * @param level current level.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RU_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RU_SEAT_DRIVER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_DRIVER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_DRIVER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param seatPosition : current seat position
     * @return Drawables.
     */
    @Override
    public Drawable getDisableHeatedLeftSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        Drawable mDrawable;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
        }

        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableHeatedLeftSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableHeatedLeftSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfPromaster(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedLeftSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param seatPosition seat position.
     * @return Drawable.
     */
    @Override
    public Drawable[] getHeatedLeftSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getHeatedLeftSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getHeatedLeftSeatDrawableOfBev(context, level);
        }
        TraceLog.log(Log.INFO, TAG, "LeftSeatDrawable : level " + level + ", mDrawable :"
                + mDrawable.length);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_HEATED_LEFT_SEAT_DRAWABLE,
                new Integer[]{level, mDrawable.length});
        return mDrawable;
    }


    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_BEV_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_BEV_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RENEGADE_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_COMPASS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfWl LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_WL_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_WL_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfWl LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfWl LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfWl");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfWl DRIVER level :" + level + mDrawable.length);
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfPromaster(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfPROMASTER LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_PROMASTER_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfPROMASTER LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfPROMASTER LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfPROMASTER");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfPROMASTER DRIVER level :" + level + mDrawable.length);
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfHDCC LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_HDCC_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfHDCC LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfHDCC LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfHDCC");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfHDCC DRIVER level :" + level + mDrawable.length);
        TraceLog.log(Log.WARN, TAG, "getHeatedLeftSeatDrawableOfHDCC Heated LEFT called icon for hddc");
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDS LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDS LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDS LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDS");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDS DRIVER level :" + level + mDrawable.length);
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfRU LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RU_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RU_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfRU LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfRU LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfRU");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfRU DRIVER level :" + level + mDrawable.length);
        return mDrawable;
    }

    /**
     * @breif Method to get the heated drawable.
     * @param context Current context.
     * @param level current level.
     * @return Drawable.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDT LEVEL_THREE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DT_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DT_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDT LEVEL_TWO");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDT LEVEL_ONE");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_DRIVER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT)};
        } else {
            TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDT");
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_DRIVER_HEAT)};
        }
        TraceLog.log(TAG, "getHeatedLeftSeatDrawableOfDT DRIVER level :" + level + mDrawable.length);
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param seatPosition : seat position
     * @return Drawables.
     */
    @Override
    public Drawable getDisableVentedRightSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        Drawable mDrawable;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
        }
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableVentedRightSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableVentedRightSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfPromaster(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  context current context
     * @param  seatPosition seat position.
     * @return Drawables.
     */
    @Override
    public Drawable[] getVentedRightSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_VENTED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_VENTED_SEAT_LEVELS).getData();
        }
        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getVentedRightSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getVentedRightSeatDrawableOfBev(context, level);
        }
        TraceLog.log(Log.INFO, TAG, "VentedRightSeat : level " + level + ", mDrawable :"
                + mDrawable.length);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_VENTED_RIGHT_SEAT_DRAWABLE,
                new Integer[]{level, mDrawable.length});
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_TORO_MCA)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_BEV_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_BEV)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_RENEGADE)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_COMPASS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_WL_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_WL_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfPromaster(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_PROMASTER)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_HDCC_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DS_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DT_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DT_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param  level current level.
     * @param  context current context
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RU_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RU_SEAT_PASSENGER_VENT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_PASSENGER_VENT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_PASSENGER_VENT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param seatPosition current seat position
     * @return Drawables.
     */
    @Override
    public Drawable getDisableHeatedRightSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        Drawable mDrawable;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
        }

        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getDisableHeatedRightSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getDisableHeatedRightSeatDrawableOfBev(context, level);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfPromaster(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Util.getDrawableResource(context, ResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  seatPosition seat position.
     * @return Drawables.
     */
    @Override
    public Drawable[] getHeatedRightSeatDrawableOnModelBased(Context context, int seatPosition) {
        int level;
        if (seatPosition == ComfortSeatInterfaceConstants.SeatPosition.DRIVER) {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.DRIVER_HEATED_SEAT_LEVELS).getData();
        } else {
            level = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.PASS_HEATED_SEAT_LEVELS).getData();
        }

        Drawable[] mDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfToroMca(context, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfBev(context, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfRenegade(context, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfCompass(context, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfWl(context, level);
        } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfPromaster(context, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfHdcc(context, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfDs(context, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfDt(context, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = getHeatedRightSeatDrawableOfRu(context, level);
        } else {
            mDrawable = getHeatedRightSeatDrawableOfBev(context, level);
        }
        TraceLog.log(Log.INFO, TAG, "HeatedRightSeat : level " + level + ", mDrawable :"
                + mDrawable.length);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_HEATED_RIGHT_SEAT_DRAWABLE,
                new Integer[]{level, mDrawable.length});
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfToroMca(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_TORO_MCA)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfBev(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_BEV_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_BEV),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_BEV)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfRenegade(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants
                            .MEDIUM_RENEGADE_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RENEGADE)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfCompass(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants
                            .OFF_COMPASS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_COMPASS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_COMPASS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfWl(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_WL_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_WL_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_WL),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_WL)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfPromaster(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_PROMASTER),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_PROMASTER)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level   current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfHdcc(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_HDCC_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_HDCC)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfDs(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DS),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DS)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfDt(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_DT_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_DT_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DT),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedRightSeatDrawableOfRu(Context context, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_RU_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_RU_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RU),
                    Util.getDrawableResource(context, ResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RU)};

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT)};
        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel seat drawable.
     * @param context current context
     * @return Drawables.
     */
    @Override
    public Drawable getDisableHeatedWheelDrawableOnModelBased(Context context) {
        Drawable mDrawable = null;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_STEERING_WHEEL_TORO_MCA);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.DISABLED_STEERING_WHEEL_BEV);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.DISABLED_STEERING_WHEEL_RENEGADE);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.DISABLED_STEERING_WHEEL_COMPASS);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.DISABLED_STEERING_WHEEL_WL);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_STEERING_WHEEL_HDCC);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_STEERING_WHEEL_DT);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_STEERING_WHEEL_DS);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDrawable = Util.getDrawableResource(context,
                    ResourceConstants.DISABLED_STEERING_WHEEL_RU);
        } else {
            mDrawable = Util.getDrawableResource(context,
                        ResourceConstants.DISABLED_STEERING_WHEEL_BEV);
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel seat drawable.
     * @param context current context
     * @return Drawables.
     */
    @Override
    public Drawable[] getHeatedWheelDrawableOnModelBased(Context context) {
        int level = ClimatePropertyPool.getInstance()
                .getSeatObservable(ComfortSeatInterfaceConstants
                        .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_LEVELS)
                .getData();
        int seatPosition = getDriverSide();
        Drawable[] heatedSteeringWheelDrawable;
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfToroMca(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfBev(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfRenegade(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isCompassVehicle()
                || ScreenConfig.getInstance().isDuvVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfCompass(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfWl(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfHdcc(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfDs(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfDt(context, seatPosition, level);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfRu(context, seatPosition, level);
        } else {
            heatedSteeringWheelDrawable = getHeatedWheelDrawableOfWl(context, seatPosition, level);
        }
        TraceLog.log(Log.INFO, TAG, "HeatedWheelDrawable : level " + level + ", mDrawable :"
                + heatedSteeringWheelDrawable.length);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_UTILS_HEATED_WHEEL_SEAT_DRAWABLE,
                new Integer[]{level, heatedSteeringWheelDrawable.length});
        return heatedSteeringWheelDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfToroMca(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_TORO_MCA),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA)};
        }

        return mDrawable;
    }

    /**
     * @breif Get heated wheeldrawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfBev(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_BEV),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_BEV),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_BEV)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_BEV),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_BEV)};
        }

        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfRenegade(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_RENEGADE)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_RENEGADE),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_RENEGADE)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfCompass(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_COMPASS)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_COMPASS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_COMPASS)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfWl(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_WL),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_WL),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_WL)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_WL),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_WL)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfHdcc(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_HDCC)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_HDCC),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_HDCC)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfDs(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_DS),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_DS),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_DS)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_DS),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_DS)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfDt(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_DT),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_DT),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_DT)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_DT),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_DT)};
        }
        return mDrawable;
    }

    /**
     * @breif Get heated wheel drawable.
     * @param context current context
     * @param seatPosition : current seat position
     * @param  level current level
     * @return Drawables.
     */
    public Drawable[] getHeatedWheelDrawableOfRu(Context context, int seatPosition, int level) {
        Drawable[] mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_RU),
                    Util.getDrawableResource(context, ResourceConstants.LOW_STEERING_WHEEL_RU),
                    Util.getDrawableResource(context, ResourceConstants.MEDIUM_STEERING_WHEEL_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_RU)};

        } else {
            mDrawable = new Drawable[]{
                    Util.getDrawableResource(context, ResourceConstants.OFF_STEERING_WHEEL_RU),
                    Util.getDrawableResource(context, ResourceConstants.HIGH_STEERING_WHEEL_RU)};
        }
        return mDrawable;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param currentOpt current selected option.
     * @return Seat image mode.
     */
    private int calculateSeatMode(int currentOpt, int mAvailableOption) {
        int mode;
        if (mAvailableOption == LEVEL_HIGH) {
            mode = currentOpt;
        } else if (mAvailableOption == LEVEL_MID) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_MID;
            } else if (currentOpt == LEVEL_MID) {
                mode = Constants.INVALID_LEVEL;
            } else {
                mode = currentOpt;
            }
        } else if (mAvailableOption == LEVEL_LOW) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_LOW;
            } else if (currentOpt == LEVEL_MID
                    || currentOpt == LEVEL_LOW) {
                mode = Constants.INVALID_LEVEL;
            } else {
                mode = currentOpt;
            }
        } else {
            mode = STATE_OFF_MODE;
        }
        return mode;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param currentOpt current selected option.
     * @return Seat image mode.
     */
    private int calculateSteeringMode(int currentOpt, int mAvailableOption) {
        int mode;
        if (mAvailableOption == LEVEL_HIGH || mAvailableOption == LEVEL_LOW) {
            mode = currentOpt;
        } else if (mAvailableOption == LEVEL_MID) {
            if (currentOpt == HEIGHTS_THIRD_MODE) {
                mode =  LEVEL_MID;
            } else if (currentOpt == LEVEL_MID) {
                mode = Constants.INVALID_LEVEL;
            } else {
                mode = currentOpt;
            }
        } else {
            mode = STATE_OFF_MODE;
        }
        return mode;
    }

    /**
     * @brief Method to check if the Architecture is Pnet.
     */
    public boolean isPnetArchitecture() {
        TraceLog.entryLog();
        boolean isPnet = ((ScreenConfig.getInstance().getCanArchitectureId()
                == Constants.CanArchitecture.P_NET)
                ? true : false);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_ISPNET, isPnet);
        TraceLog.log(Log.INFO, "REFRESHTEST_CLIMATEHMI", "Util isPnet " + isPnet);
        TraceLog.exitLog();
        return isPnet;
    }

    /**
     * @brief Method to construct Shortcut Preference key
     * @param comfortId Comfort Id.
     * @param comfortShortcutId Comfort widget Id.
     * @return Prefs Key
     */
    public String getShortcutPrefsKey(int comfortId, int comfortShortcutId) {
        entryLog();
        String comfortIdStr = String.valueOf(comfortId);
        String shortcutIdStr = String.valueOf(comfortShortcutId);
        String prefsKey = comfortIdStr.concat("_").concat(shortcutIdStr);
        TraceLog.log(Log.INFO, CommonControlConstants.TAG, "Sharedprefs Shortcut key " + prefsKey);
        exitLog();
        return prefsKey;
    }

    /**
     * @brief Method to get seat Working Condtions.
     * @param workingStatus seat working status
     * @return currentWorkingCondition
     */
    private int getSeatWorkingConditions(int workingStatus) {
        int currentWorkingCondition = Constants.CLIMATE_SEAT_FEATURE_WORKING;
        if (workingStatus == ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS) {
            currentWorkingCondition = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_SEAT_WORKING_STATUS).getData();

        } else if (workingStatus == ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS) {
            currentWorkingCondition = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.VENTED_SEAT_WORKING_STATUS).getData();

        } else if (workingStatus == ComfortSeatInterfaceConstants
                .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS) {
            currentWorkingCondition = ClimatePropertyPool.getInstance()
                    .getSeatObservable(ComfortSeatInterfaceConstants
                            .ComfortSeatFeatureId.HEATED_STEERING_WHEEL_WORKING_STATUS).getData();

        } else {
            TraceLog.log(Log.DEBUG, TAG, "getSeatWorkingConditions-not related to the seats");
        }
        TraceLog.log(Log.INFO, TAG, "getSeatWorkingConditions" + currentWorkingCondition);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_SEAT_WORKNG_CONDITION, currentWorkingCondition);
        return currentWorkingCondition;
    }

    @Override
    public boolean playSoundEffect(Context context, View view) {
        boolean handled = false;
        if (view != null) {
            boolean enabled = view.isEnabled();
            TraceLog.log(Log.INFO, TAG, "onTouched enabled: " + enabled);
            sLogUtility.info(Constants.LOG_CLIMATE_HMI_SEAT_ON_TOUCH_ENABLED, enabled);
            if (enabled) {
                playTone(context, AudioManager.FX_KEY_CLICK);
                handled = true;
            } else {
                playTone(context, AudioManager.FX_KEYPRESS_INVALID);
                handled = true;
            }
        }
        TraceLog.log(Log.INFO, TAG, "onTouched handled: " + handled);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_SEAT_ON_TOUCH_HANDLED, handled);
        return handled;
    }

    /**
     * @brief Method to get the driver side zone for temperature slider and seat label
     * @return int : driver side proxy status
     */
    @Override
    public int getTempDriverSide() {
        return ClimatePropertyPool.getInstance()
                .getSeatObservable(Constants.CLIMATE_DRIVER_TEMP_ZONE).getData();
    }

    private void playTone(Context context, int fxKeyClick) {
        TraceLog.log(Log.INFO, TAG, "onTouched playTone: " + fxKeyClick);
        sLogUtility.info(Constants.LOG_CLIMATE_HMI_SEAT_ON_TOUCH_PLAYTONE_KEY, fxKeyClick);
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        audioManager.playSoundEffect(fxKeyClick);
    }

    /**
     * @brief Method to get shortcut title key
     * @pram shortcutOption : Comfort shortcut option
     * @return String : Shortcut title
     */
    private String getShortcutTitle(ComfortShortcutOption shortcutOption) {
        String shortcutTitleKey = "";
        if (getTempDriverSide() == HvacServiceInterfaceConstants.DriverSide.LEFT) {
            switch (shortcutOption.getComfortId()) {
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_HEATED_STEERING_WHEEL;
                    break;
                default:
                    TraceLog.log(Constants.TAG, "Invalid Comfort Id");
                    break;
            }
        } else {
            switch (shortcutOption.getComfortId()) {
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                    break;
                case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                    shortcutTitleKey = ResourceConstants.SHORTCUT_HEATED_STEERING_WHEEL;
                    break;
                default:
                    TraceLog.log(Constants.TAG, "Invalid Comfort Id");
                    break;
            }
        }
        return shortcutTitleKey;
    }
}