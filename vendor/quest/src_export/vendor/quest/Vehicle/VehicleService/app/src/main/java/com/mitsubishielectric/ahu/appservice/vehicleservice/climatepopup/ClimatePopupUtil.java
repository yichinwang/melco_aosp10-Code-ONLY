/**
 * @file      ClimatePopupUtil.java
 * @brief     This class ClimatePopupUtil to get the all the related util method for view update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;


/**
 * @brief Util class for the popup manager.
 */
public class ClimatePopupUtil implements IClimatePopupUtil {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "ClimatePopupUtil";

    /**
     * Constant for Wrong right vented index value
     */
    private static final String WRONG_RIGHT_VENTED_INDEX_VALUE = "Wrong right vented index value : ";

    /**
     * Constant for image not found
     */
    private static final String IMAGE_NOT_FOUND = "Related image not found for status ";

    /**
     * HMI constant package name
     */
    private static final String PACKAGE_NAME = "hmi.common.resources";

    /**
     * Instance fo the sUtil.
     */
    private  static  IClimatePopupUtil sIClimatePopupUtil;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Variable to store blower drawables.
     */
    private String[] mBlowerRound;

    /**
     * Instance for vented drawable.
     */
    private Drawable[] mLeftVentedDrawable = null;

    /**
     * Instance for vented indicator drawable.
     */
    private Drawable[] mIndicatorVentedDrawable = null;

    /**
     * Instance for vented indicator drawable.
     */
    private Drawable[] mIndicatorHeatedDrawable = null;

    /**
     * Instance for HSW indicator drawable.
     */
    private Drawable[] mIndicatorHeatedWheelDrawable = null;

    /**
     * Instance for vented drawable.
     */
    private Drawable[] mStatusLeftVentedDrawable = null;

    /**
     * Instance for vented drawable.
     */
    private Drawable[] mRightVentedDrawable = null;

    /**
     * Instance for vented drawable.
     */
    private Drawable[] mStatusRightVentedDrawable = null;

    /**
     * Instance for heated drawable.
     */
    private Drawable[] mLeftHeatedDrawable = null;

    /**
     * Instance for heated drawable.
     */
    private Drawable[] mStatusLeftHeatedDrawable = null;

    /**
     * Instance for heated drawable.
     */
    private Drawable[] mRightHeatedDrawable = null;

    /**
     * Instance for heated drawable.
     */
    private Drawable[] mStatusRightHeatedDrawable = null;

    /**
     * Instance for heated wheel drawable.
     */
    private Drawable[] mHeatedWhealDrawable = null;

    /**
     * Instance for heated wheel drawable.
     */
    private Drawable[] mStatusHeatedWhealDrawable = null;

    /**
     * Instance for  disabled heated drawable.
     */
    private Drawable mLeftDisabledHeatedDrawable = null;

    /**
     * Instance for  disabled heated drawable.
     */
    private Drawable mRightDisabledHeatedDrawable = null;

    /**
     * Instance for vented drawable.
     */
    private Drawable mLeftDisabledVentedDrawable = null;

    /**
     * Instance for vented drawable.
     */
    private Drawable mRightDisabledVentedDrawable = null;

    /**
     * Instance for heated wheel drawable.
     */
    private Drawable mDisabledHeatedWhealDrawable = null;

    /**
     * Instance for vented indicator drawable.
     */
    private Drawable mDisabledIndicatorVentedDrawable = null;

    /**
     * Instance for Heated indicator drawable.
     */
    private Drawable mDisabledIndicatorHeatedDrawable = null;

    /**
     * Instance for Heated wheel indicator drawable.
     */
    private Drawable mDisabledIndicatorHeatedWheelDrawable = null;

    /**
     * Instance for heated wheel drawable.
     */
    private ResourceProvider mResourceProvider;

    /**
     * Variable to check whether temp value is valid or not
     */
    private int mValidDrvTemp = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to check whether temp value is valid or not
     */
    private int mValidPsgTemp = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to check whether temp value is valid or not
     */
    private int mValidRearLeftTemp = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to check whether temp value is valid or not
     */
    private int mValidRearRightTemp = HvacServiceInterfaceConstants.INVALID_VALUE;


    /**
     * @breif Default constructor
     */
    private ClimatePopupUtil() {
        mResourceProvider = ResourceProvider.getInstance();
    }

    /**
     * @brief Method to provide the current class instance.
     * @return Current class instance.
     */
    public static IClimatePopupUtil getInstance() {
        synchronized (IClimatePopupUtil.class) {
            if (sIClimatePopupUtil == null) {
                sIClimatePopupUtil = new ClimatePopupUtil();
            }
        }
        return sIClimatePopupUtil;
    }

    /**
     * @brief Method to convert array to list.
     * @param ids array id.
     * @return List
     */
    @Override
    public List<Integer> convertIdToList(int[] ids) {
        List<Integer> intList = new ArrayList<>();
        for (int data: ids) {
            intList.add(data);
        }
        return intList;
    }

    /**
     * @brief Method to convert array to list.
     * @param integers array list id.
     * @return array.
     */
    @Override
    public int[] convertIntegers(List<Integer> integers) {
        int[] ret = new int[integers.size()];
        Iterator<Integer> iterator = integers.iterator();
        for (int i = 0; i < ret.length; i++) {
            ret[i] = iterator.next();
        }
        return ret;
    }

    /**
     * @brief Method to get blower round drawable.
     * @param context context
     * @param status status
     * @return drawable
     */
    @Override
    public int getBlowerRoundDrawable(Context context, int status) throws ImageNotFoundError {
        if (mBlowerRound == null) {
            mBlowerRound = new String[]{UiResourceConstants
                    .IC_INDICATOR_7_0_100, UiResourceConstants
                    .IC_INDICATOR_7_1_100, UiResourceConstants
                    .IC_INDICATOR_7_2_100, UiResourceConstants
                    .IC_INDICATOR_7_3_100, UiResourceConstants
                    .IC_INDICATOR_7_4_100, UiResourceConstants
                    .IC_INDICATOR_7_5_100, UiResourceConstants
                    .IC_INDICATOR_7_6_100, UiResourceConstants
                    .IC_INDICATOR_7_7_100};
        }

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                ||  status >= mBlowerRound.length) {
            throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        } else {
            return getResourceId(context, mBlowerRound[status]);
        }
    }

    /**
     * @brief Method to get the temp list in Fahrenheit temp.
     * @return Map list of temp list.
     */
    @Override
    public Map<Integer, Integer> getTemperatureFahrenheitTempList() {
        Map<Integer, Integer> mFahrenheitTempList = new HashMap<>();
        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ZERO,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.FULL_COLD);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ONE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_60);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWO,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_61);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THREE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_62);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOUR,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_63);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIVE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_64);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIX,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_65);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_66);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHT,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_67);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_68);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_69);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ELEVEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_70);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWELVE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_71);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THIRTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_72);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOURTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_73);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIFTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_74);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIXTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_75);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVENTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_76);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHTEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_77);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINETEEN,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_78);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_79);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_ONE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_80);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_TWO,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_81);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_THREE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_82);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FOUR,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_83);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FIVE,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.LEVEL_84);

        mFahrenheitTempList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX,
                HvacServiceInterfaceConstants.TemperatureFahrenheitRange.FULL_HOT);
        return mFahrenheitTempList;
    }

    /**
     * @brief Method to get the temp list in Celsius temp.
     * @return Map list of temp list.
     */
    @Override
    public Map<Integer, Float> getTemperatureCelsiusRange() {
        Map<Integer, Float> mTemperatureCelsiusList = new HashMap<>();
        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ZERO,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.FULL_COLD);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ONE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_16);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWO,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_16_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THREE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_17);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOUR,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_17_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIVE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_18);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIX,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_18_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_19);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHT,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_19_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_20);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_20_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ELEVEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_21);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWELVE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_21_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THIRTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_22);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOURTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_22_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIFTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_23);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIXTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_23_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVENTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_24);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHTEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_24_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINETEEN,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_25);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_25_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_ONE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_26);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_TWO,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_26_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_THREE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_27);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FOUR,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_27_5);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FIVE,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.LEVEL_28);

        mTemperatureCelsiusList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX,
                HvacServiceInterfaceConstants.TemperatureCelsiusRange.FULL_HOT);
        return mTemperatureCelsiusList;
    }

    /**
     * @brief Method to get the temp list in manual temp.
     * @return Map list of temp list.
     */
    @Override
    public Map<Integer, Integer> getTemperatureManualRange() {
        Map<Integer, Integer> mTemperatureManualList = new HashMap<>();

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ZERO,
                HvacServiceInterfaceConstants.TemperatureManualRange.FULL_COLD);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ONE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_4);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWO,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_8);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THREE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_12);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOUR,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_15);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIVE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_19);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIX,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_23);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_27);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHT,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_31);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_35);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_38);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_ELEVEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_42);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWELVE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_46);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_THIRTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_50);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FOURTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_54);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_FIFTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_58);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SIXTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_62);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_SEVENTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_65);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_EIGHTEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_69);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_NINETEEN,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_73);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_77);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_ONE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_81);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_TWO,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_85);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_THREE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_88);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FOUR,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_92);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_FIVE,
                HvacServiceInterfaceConstants.TemperatureManualRange.LEVEL_96);

        mTemperatureManualList.put(ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX,
                HvacServiceInterfaceConstants.TemperatureManualRange.FULL_HOT);

        return mTemperatureManualList;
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
        formattedValue = decimalFormat.format(value).replace(ClimatePopUpConstant.TARGET,
                ClimatePopUpConstant.REPLACEMENT);
        return formattedValue;
    }

    /**
     * @brief Method to get the String value of the Celsius temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    @Override
    public String getValueOfCelsius(int index) {
        String data;
        if (index <= ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            data = UiResourceConstants.CF_TEXT_TEMP_MIN;
        } else if (index >= ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            data = UiResourceConstants.CF_TEXT_TEMP_MAX;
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
    @Override
    public String getValueOfFahrenheit(int index) {
        String data;
        if (index <= ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            data = UiResourceConstants.CF_TEXT_TEMP_MIN;
        } else if (index >= ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            data = UiResourceConstants.CF_TEXT_TEMP_MAX;
        } else {
            Map<Integer, Integer> temp = getTemperatureFahrenheitTempList();
            Integer value = temp.get(index);
            data = "" + value;
        }
        return data;
    }

    /**
     * @brief Method to get the String value of the manual temp from the hash map
     *        list for given index.
     * @return String data value.
     */
    private String getValueOfManual(Context context, int index) {
        String data;
        if (index <= ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            data = Utils.getStringResource(context, UiResourceConstants.CF_TEXT_TEMP_MIN);
        } else if (index >= ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            data = Utils.getStringResource(context, UiResourceConstants.CF_TEXT_TEMP_MAX);
        } else {
            Map<Integer, Integer> temp = getTemperatureManualRange();
            Integer value = temp.get(index);
            data = "" + value;
        }
        return data;
    }

    /**
     * @breif Method to update the get the temp string.
     * @param status index value of the given temp.
     * @return String data.
     */
    @Override
    public String getRelatedTemp(Context context, int status) throws OutOfRangeException {

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SEVEN) {
            throw new OutOfRangeException("Temp range error : " + status);
        }

        String value;
        if (getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
            value = getValueOfManual(context, status);
        } else {
            if (HvacServiceManager.getInstance()
                    .getTempUnit() == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                value = getValueOfCelsius(status);
            } else {
                value = getValueOfFahrenheit(status);
            }
        }

        return value;
    }

    /**
     * @breif Method to get Temp Up arrow
     * */
    @Override
    public Integer getTempUpArrow(Context context) {
        String resource;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            resource = UiResourceConstants.IC_TEMP_UP_BEV_SELECTOR;

        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {

            resource = UiResourceConstants.IC_TEMP_UP_WL_SELECTOR;
        } else if (ScreenConfig.getInstance().isCompassVehicle()) {

            resource = UiResourceConstants.IC_TEMP_UP_COMPASS_SELECTOR;
        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {

            resource = UiResourceConstants.IC_TEMP_UP_RENEGADE_SELECTOR;
        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {

            resource = UiResourceConstants.IC_TEMP_UP_TORO_MCA_SELECTOR;
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            resource = UiResourceConstants.IC_TEMP_UP_HDCC_SELECTOR;
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            resource = UiResourceConstants.IC_TEMP_UP_DS_SELECTOR;
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            resource = UiResourceConstants.IC_TEMP_UP_DT_SELECTOR;
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            resource = UiResourceConstants.IC_TEMP_UP_RU_SELECTOR;
        } else {
            resource = UiResourceConstants.IC_TEMP_UP_BEV_SELECTOR;
        }

        return getResourceId(context, resource);
    }

    /**
     * @breif Method to get Temp Up arrow
     * */
    @Override
    public Integer getTempDownArrow(Context context) {
        String resource;
        if (ScreenConfig.getInstance().isBevVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_BEV_SELECTOR;

        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_WL_SELECTOR;

        } else if (ScreenConfig.getInstance().isCompassVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_COMPASS_SELECTOR;

        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_RENEGADE_SELECTOR;

        } else if (ScreenConfig.getInstance().isToroMcaVehicle()) {

            resource = UiResourceConstants.IC_TEMP_DOWN_TORO_MCA_SELECTOR;
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_HDCC_SELECTOR;
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_DS_SELECTOR;
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_DT_SELECTOR;
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            resource = UiResourceConstants.IC_TEMP_DOWN_RU_SELECTOR;
        } else {
            resource = UiResourceConstants.IC_TEMP_DOWN_BEV_SELECTOR;
        }

        return getResourceId(context, resource);
    }

    /**
     * Method to collect the temp index value according to the unit.
     * @param tempValue Temp object contains all temp details.
     * @return index value.
     */
    @Override
    public int getTempIndex(TemperatureValue tempValue) {
        int index;
        if (tempValue != null) {
            if (getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
                index = getIndexValueOfManual(tempValue.getRotationAngle());
            } else {
                if (HvacServiceManager.getInstance()
                        .getTempUnit() == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                    index = getIndexValueOfCelsius(tempValue.getCelsius());
                } else {
                    index = getIndexValueOfFahrenheit(tempValue.getFahrenheit());
                }
            }
        } else {
            index = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @brief Method to get the index value of the Celsius temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfCelsius(float value) {
        Map<Integer, Float> temp = getTemperatureCelsiusRange();
        int index = ClimatePopUpConstant.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Float> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureCelsiusRange.INITIALIZATION) {
            index = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @brief Method to get the index value of the Fahrenheit temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfFahrenheit(int value) {
        Map<Integer, Integer> temp = getTemperatureFahrenheitTempList();
        int index = ClimatePopUpConstant.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Integer> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
                break;
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureFahrenheitRange.INITIALIZATION) {
            index = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }
        return index;
    }

    /**
     * @brief Method to get the index value of the Manual temp from the hash map list.
     * @return index value.
     */
    private int getIndexValueOfManual(int value) {
        Map<Integer, Integer> temp = getTemperatureManualRange();
        int index = ClimatePopUpConstant.INVALID_DATA_VALUE;
        for (Map.Entry<Integer, Integer> entry : temp.entrySet()) {
            if (Objects.equals(value, entry.getValue())) {
                index = entry.getKey();
                break;
            }
        }
        if (value == HvacServiceInterfaceConstants.TemperatureManualRange.INITIALIZATION) {
            index = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }
        return index;
    }


    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    private Drawable getStatusVentedLeftSeatDrawable(Context context, int index, int seatSide)
            throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (mStatusLeftVentedDrawable == null) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mStatusLeftVentedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_OFF_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_LOW_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_MEDIUM_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_HIGH_40)};
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mStatusLeftVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_PASSENGER_VENT_1_OFF_40), Utils.getDrawableResource(context,
                        UiResourceConstants.IC_SEAT_PASSENGER_VENT_1_LOW_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_VENT_1_HIGH_40)};
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mStatusLeftVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_DRIVER_VENT_OFF_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_HIGH_40)};
            } else {
                mStatusLeftVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_DRIVER_VENT_OFF_40)};
            }
        }
        return mStatusLeftVentedDrawable[validIndex];
    }


    /**
     * @breif Get right vented seat drawable.
     * @return Drawables.
     */
    private Drawable getStatusVentedRightSeatDrawable(Context context, int index, int seatSide)
            throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);

        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (mStatusRightVentedDrawable == null) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mStatusRightVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_PASSENGER_VENT_OFF_40), Utils.getDrawableResource(context,
                        UiResourceConstants.IC_SEAT_PASSENGER_VENT_LOW_40), Utils.getDrawableResource(context,
                        UiResourceConstants.IC_SEAT_PASSENGER_VENT_MEDIUM_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_VENT_HIGH_40)};
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mStatusRightVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_DRIVER_HEAT_1_OFF_40), Utils.getDrawableResource(context,
                        UiResourceConstants.IC_SEAT_DRIVER_VENT_1_LOW_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_VENT_1_HIGH_40)};
            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mStatusRightVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_PASSENGER_VENT_OFF_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_VENT_HIGH_40)};
            } else {
                mStatusRightVentedDrawable = new Drawable[]{Utils.getDrawableResource(context, UiResourceConstants
                        .IC_SEAT_PASSENGER_VENT_OFF_40)};
            }
        }
        return mStatusRightVentedDrawable[validIndex];
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    private Drawable getStatusHeatedLeftSeatDrawable(Context context, int index, int seatSide)
            throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);

        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (mStatusLeftHeatedDrawable == null) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mStatusLeftHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_1_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_2_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_3_40)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mStatusLeftHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_2_OFF_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_2_LOW_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_2_HIGH_40)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mStatusLeftHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_3_40)};
            } else {
                mStatusLeftHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_DRIVER_HEAT_0_40)};
            }

        }
        return mStatusLeftHeatedDrawable[validIndex];
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable getStatusHeatedRightSeatDrawable(Context context, int index, int seatSide)
            throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (mStatusRightHeatedDrawable == null) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mStatusRightHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_1_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_2_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_3_40)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mStatusRightHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_2_OFF_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_2_LOW_64),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_2_HIGH_64)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mStatusRightHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_3_40)};

            } else {
                mStatusRightHeatedDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_SEAT_PASSENGER_HEAT_0_40)};
            }
        }
        return mStatusRightHeatedDrawable[validIndex];
    }

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getHeatedWheelBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable = getOtherHeatedWheelBitmapOnModelBasedStatusbar(context, index);
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getHeatedWheelId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getOtherHeatedWheelBitmapOnModelBased(context, index);
        return getResourceId(context, drawable);
    }


    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     */
    private int validSeatImageStatus(int status, int maxLevel) throws OutOfRangeException {
        int statusData;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            statusData = status;
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                throw new OutOfRangeException("Mid level  not supported for the Level 2");
            } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                statusData = ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO;
            } else {
                statusData = status;
            }
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                statusData = ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE;
            } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO
                    || status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                throw new OutOfRangeException("Mid and level 1 level  not supported for seat");
            } else {
                statusData = status;
            }
        } else {
            statusData = ClimatePopUpConstant.DEFAULT_LEVEL_POSITION;
        }
        return statusData;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     */
    private int validSteeringImageStatus(int status, int maxLevel) throws OutOfRangeException {
        int statusData;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
                || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            statusData = status;
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                throw new OutOfRangeException("Mid level  not supported for the Level 2");
            } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                statusData = ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO;
            } else {
                statusData = status;
            }
        } else {
            statusData = ClimatePopUpConstant.DEFAULT_LEVEL_POSITION;
        }
        return statusData;
    }

    /**
     * @brief Get the drawable for wheel selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Bitmap getSelectionBitmapIndicator(Context context) {
        Drawable drawable = Utils.getDrawableResource(context, UiResourceConstants.IC_CIRCLE_SELECTED_24);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @brief Get the drawable for un selection
     * @param context Current activity context.
     * @return Drawable.
     */
    @Override
    public Bitmap getUnSelectionBitmapIndicator(Context context) {
        Drawable drawable = Utils.getDrawableResource(context, UiResourceConstants.IC_CIRCLE_DISABLED_24);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getDriverVentedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getVentedLeftSeatDrawableOnModelBasedStatusbar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = getVentedRightSeatDrawableOnModelBasedStatusbar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getDriverVentedId(Context context, int index) throws OutOfRangeException {
        String drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = AssetsResourceId.getInstance().getVentedLeftSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = AssetsResourceId.getInstance().getVentedRightSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getDriverVentedIndicatorBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        drawable = getVentedIndicatorDrawable(context, index,
                ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getDriverVentedIndicatorId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getVentedIndicatorString(context, index,
                ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getPassengerVentedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getVentedRightSeatDrawableOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getVentedLeftSeatDrawableOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getPassengerVentedStatusBarBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getVentedRightSeatDrawableOnModelBasedStatusbar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getVentedLeftSeatDrawableOnModelBasedStatusbar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Integer getPassengerVentedId(Context context, int index) throws OutOfRangeException {
        String drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = AssetsResourceId.getInstance().getVentedRightSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = AssetsResourceId.getInstance().getVentedLeftSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getPassengerVentedIndicatorBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        drawable = getVentedIndicatorDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Integer getPassengerVentedIndicatorId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getVentedIndicatorString(context, index,
                ComfortSeatInterfaceConstants.SeatPosition.PASS);
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getDriverHeatedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getHeatedLeftDriverSeatDrawableOnModelBasedStatusBar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = getHeatedRightDriverSeatDrawableOnModelBasedStatusbar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getDriverHeatedId(Context context, int index) throws OutOfRangeException {
        String  drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = AssetsResourceId.getInstance().getHeatedLeftSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = AssetsResourceId.getInstance().getHeatedRightSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getDriverHeatedIndicatorBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        drawable = getHeatedIndicatorDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getDriverHeatedIndicatorId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getHeatedIndicatorString(context, index,
                ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getHeatedWheelIndicatorBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        drawable = getHeatedWheelIndicatorDrawable(context, index);
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getHeatedWheelIndicatorId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getHeatedWheelIndicatorString(context, index);
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getPassengerHeatedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getHeatedRightSeatDrawableOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getHeatedLeftSeatDrawableOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getPassengerHeatedId(Context context, int index) throws OutOfRangeException {
        String drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = AssetsResourceId.getInstance().getHeatedRightSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = AssetsResourceId.getInstance().getHeatedLeftSeatStringOnModelBased(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getResourceId(context, drawable);
    }

    /**
     * @breif Method to load the driver view according to the driver zone.
     */
    @Override
    public Bitmap getPassengerHeatedIndicatorBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        drawable = getHeatedIndicatorDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        return getBitmapFromDrawable(drawable);
    }

    @Override
    public Integer getPassengerHeatedIndicatorId(Context context, int index) throws OutOfRangeException {
        String drawable = AssetsResourceId.getInstance().getHeatedIndicatorString(context, index,
                ComfortSeatInterfaceConstants.SeatPosition.PASS);
        return getResourceId(context, drawable);
    }

    /**
     * @brief Method to get the bitmap from the drawable object.*/
    private Bitmap getBitmapFromDrawable(Drawable drawable) {
        Bitmap bitmap;
        if (drawable != null) {
            bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                    drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        } else {
            bitmap = null;
        }
        return bitmap;
    }

    /**
     * @biref Method to get Resource name.
     * @param context Context.
     * @param drawableName name of the drawable.
     * @return resource id.
     */
    private int getResourceId(Context context, String drawableName) {
        return context.getResources()
                .getIdentifier(drawableName, CommonControlConstants.RESOURSE_TYPE_DRAWABLE, PACKAGE_NAME);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerMode(Context context, int status) throws ImageNotFoundError {
        String drawable;

        if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE)) {

            if (status == HvacServiceInterfaceConstants.ModeStatus.DEFROST && !mUtil.isPNetArchitecture()) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.MIX) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.PANEL) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_ON_64;
                }
            } else {
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
            }

        } else {

            if (status == HvacServiceInterfaceConstants.ModeStatus.DEFROST && !mUtil.isPNetArchitecture()) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_ON_64;
                }

            } else if (status == HvacServiceInterfaceConstants.ModeStatus.MIX) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DEFROST_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.FLOOR) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.BILVI) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_FLOOR_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.PANEL) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_DASHBOARD_ON_64;
                }
            } else if (status == HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL) {
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_637_SELECTOR;
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_HDCC_SELECTOR;
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DS_SELECTOR;
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_DT_SELECTOR;
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    drawable = UiResourceConstants.IC_AIRFLOW_RU_SELECTOR;
                } else {
                    drawable = UiResourceConstants.IC_AIRFLOW_64;
                }
            } else {
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
            }
        }
        return getResourceId(context, drawable);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerModeWl(Context context, int status) throws ImageNotFoundError {
        String drawable;

        if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
                .FeatureKind.AIR_FLOW_MODE)) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE_AND_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD_AND_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD;
                    break;

                default:
                    throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE;
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE_AND_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD_AND_FEET;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD_AND_FACE;
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_WINDSHIELD_AND_FACE_AND_FEET;
                    break;

                default:
                    throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
            }
        }
        return getResourceId(context, drawable);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerModeWlBg(Context context, int status) throws ImageNotFoundError {
        String drawable;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                drawable = UiResourceConstants.COMFORT_POPUP_FACE_BG_SELECTOR;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                drawable = UiResourceConstants.COMFORT_POPUP_FEET_BG_SELECTOR;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                drawable = UiResourceConstants.COMFORT_POPUP_WIND_BG_SELECTOR;
                break;

            default:
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        }

        return getResourceId(context, drawable);
    }


    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerModeWlBgSelected(Context context, int status) throws ImageNotFoundError {
        String drawable;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                drawable = UiResourceConstants.COMFORT_POPUP_FACE_BG_SELECTED;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                drawable = UiResourceConstants.COMFORT_POPUP_FEET_BG_SELECTED;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                drawable = UiResourceConstants.COMFORT_POPUP_WIND_BG_SELECTED;
                break;

            default:
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        }

        return getResourceId(context, drawable);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerModeWlIcon(Context context, int status) throws ImageNotFoundError {
        String drawable;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                drawable = UiResourceConstants.COMFORT_POPUP_FACE_BTN_SELECTOR;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                drawable = UiResourceConstants.COMFORT_POPUP_FEET_BTN_SELECTOR;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                drawable = UiResourceConstants.COMFORT_POPUP_WIND_BTN_SELECTOR;
                break;

            default:
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        }

        return getResourceId(context, drawable);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param status value of the status.
     */
    @Override
    public int updateBlowerModeWlIconSelected(Context context, int status) throws ImageNotFoundError {
        String drawable;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                drawable = UiResourceConstants.COMFORT_POPUP_FACE_BTN_SELECTED;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                drawable = UiResourceConstants.COMFORT_POPUP_FEET_BTN_SELECTED;
                break;

            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                drawable = UiResourceConstants.COMFORT_POPUP_WIND_BTN_SELECTED;
                break;

            default:
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        }

        return getResourceId(context, drawable);
    }


    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getDrvHeatedSeatConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getDrvVentedSeatConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the passenger heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getPsgHeatedSeatConstant() {
        int passengerZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT;
        }
        return passengerZone;
    }

    /**
     * @brief Method to update the passenger vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getPsgVentedSeatConstant() {
        int passengerZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT;
        } else {
            passengerZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT;
        }
        return passengerZone;
    }

    /**
     * @breif Method to get the bitmap from the view.
     * @param v View index of the view.
     * @return Bitmap.
     */
    @Override
    public Bitmap getViewBitmap(View v) {
        v.setDrawingCacheEnabled(true);
        v.measure(View.MeasureSpec.makeMeasureSpec(ClimatePopUpConstant.DEFAULT_INDEX_VALUE,
                View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(ClimatePopUpConstant.DEFAULT_INDEX_VALUE,
                        View.MeasureSpec.UNSPECIFIED));
        v.layout(ClimatePopUpConstant.DEFAULT_INDEX_VALUE, ClimatePopUpConstant.DEFAULT_INDEX_VALUE,
                v.getMeasuredWidth(), v.getMeasuredHeight());
        v.buildDrawingCache(true);
        Bitmap temp = v.getDrawingCache();
        Bitmap b = null;
        if (temp != null) {
            b = Bitmap.createBitmap(temp);
        }
        v.setDrawingCacheEnabled(false);
        return b;
    }

    /**
     * @breif Method to get the previous temperature on decrease click.
     * @param zone Driver or passenger, RIGHT OR LEFT
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getPrevTempValue(int zone) {
        int currentIndex = getTempIndex(HvacServiceManager.getInstance().getTemperature(zone));
        TemperatureValue temperatureValue = new TemperatureValue();
        if (getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
            int data = getPrevTempManual(currentIndex);
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Decrease M " + data);
            if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                temperatureValue.setRotationAngle(data);
            } else {
                temperatureValue = null;
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "INVALID decrease M " + data);
            }
        } else {
            int unit = HvacServiceManager.getInstance().getTempUnit();
            if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                float data = getPrevTempCelsius(currentIndex);
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "decrease C" + data);
                if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    temperatureValue.setCelsius(data);
                } else {
                    temperatureValue = null;
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "INVALID decrease " + data);
                }
            } else {
                int data = getPrevTempFahrenheit(currentIndex);
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Decrease F " + data);
                if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    temperatureValue.setFahrenheit(data);
                } else {
                    temperatureValue = null;
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "INVALID decrease " + data);
                }
            }
        }
        return temperatureValue;
    }

    /**
     * @breif Method to get the next temperature on decrease click.
     * @param zone Driver or passenger
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getNextTempTemp(int zone) {
        int currentIndex = getTempIndex(HvacServiceManager.getInstance().getTemperature(zone));
        TemperatureValue temperatureValue = new TemperatureValue();

        if (getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
            int data = getNextTempManual(currentIndex);
            TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Increase M " + data);
            if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                temperatureValue.setRotationAngle(data);
            } else {
                temperatureValue = null;
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "INVALID right M " + data);
            }
        } else {
            int unit = HvacServiceManager.getInstance().getTempUnit();
            if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                float data = getNextTempCelsius(currentIndex);
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Increase " + data);
                if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    temperatureValue.setCelsius(data);
                } else {
                    temperatureValue = null;
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG,
                            "INVALID right Increase " + data);
                }
            } else {
                int data = getNextTempFahrenheit(currentIndex);
                TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "Increase F " + data);
                if (data != ClimatePopUpConstant.INVALID_DATA_VALUE) {
                    temperatureValue.setFahrenheit(data);
                } else {
                    temperatureValue = null;
                    TraceLog.log(Log.INFO, ClimatePopUpConstant.TAG, "INVALID right Increase " + data);
                }
            }
        }
        return temperatureValue;
    }


    /**
     * @breif  Method to get the driver side.*/
    @Override
    public int getDriverSeatPosition() {
        return ComfortSeatServiceManager.getInstance().getSeatDriverSide();
    }

    /**
     * @breif Get Nav bar Temp popup show condition.
     * @return boolean.
     */
    @Override
    public boolean isNavBarTempPopupRequired() {
        boolean isRequired = ClimatePopupUtil.getInstance().getTempStateType()
                == HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
        return isRequired;
    }

    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getDriverHeatedSeatErrorConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getDriverVentedSeatErrorConstant() {
        int driverZone;
        if (getDriverSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver heated seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getPassengerHeatedSeatErrorConstant() {
        int driverZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }

    /**
     * @brief Method to update the driver vented seat property constant
     *        according to driver seat zone.
     * @return Property constant.
     */
    @Override
    public int getPassengerVentedSeatErrorConstant() {
        int driverZone;
        if (getPassengerSeatPosition() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            driverZone = ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT_ERROR_STATUS;
        } else {
            driverZone = ComfortSeatInterfaceConstants.ComfortSeatFeatureId
                    .FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS;
        }
        return driverZone;
    }


    /**
     * @breif  Method to get the driver side.*/
    @Override
    public int getPassengerSeatPosition() {
        int psgSide;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            psgSide = ComfortSeatInterfaceConstants.SeatZone.RIGHT;
        } else {
            psgSide = ComfortSeatInterfaceConstants.SeatZone.LEFT;
        }
        return psgSide;
    }

    /**
     * @param context Current context.
     * @return Screen size.
     * @breif Method to collect the screen size.
     */
    @Override
    public int screenSize(Context context) {
        int size;
        if (context == null) {
            size = -1;
        } else {
            size = ScreenResolution.getInstance(context.getApplicationContext()).getScreenSize();
        }
        return size;
    }

    /**
     * @breif Method to check the screen size is eight point four or not.
     * */
    @Override
    public boolean isWlScreen(Context context) {
        return CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR == screenSize(context)
                || CommonControlConstants.ScreenSize.TEN_POINT_ONE == screenSize(context);
    }

    /**
     * @breif Get right vented seat drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getStatusDriverVentedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getStatusVentedLeftSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = getStatusVentedRightSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Get right vented seat drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getStatusPassengerVentedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getStatusVentedRightSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getStatusVentedLeftSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getStatusDriverHeatedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getStatusHeatedLeftSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        } else {
            drawable = getStatusHeatedRightSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getStatusPassengerHeatedBitmap(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getStatusHeatedRightSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getStatusHeatedLeftSeatDrawable(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    @Override
    public Bitmap getStatusHeatedWheelBitmap(Context context, int index) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }
        if (mStatusHeatedWhealDrawable == null) {
            if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                mStatusHeatedWhealDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_1_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_2_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_3_40)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
                mStatusHeatedWhealDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_1_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_3_40)};

            } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                mStatusHeatedWhealDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_0_40),
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_3_40)};
            } else {
                mStatusHeatedWhealDrawable = new Drawable[]{
                        Utils.getDrawableResource(context, UiResourceConstants.IC_STEELING_WHEEL_0_40)};
            }
        }
        return getBitmapFromDrawable(mStatusHeatedWhealDrawable[validIndex]);
    }

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    @Override
    public int getTempStateType() {
        int isAutomatic;
        if (FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.FRONT_AUTO_TEMPERATURE)) {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
        } else {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
        }
        return isAutomatic;
    }

    /**
     * @brief Method the check the temperature type.
     * @return Auto or manual.
     */
    @Override
    public int getRearTempStateType() {
        int isAutomatic;
        if (FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.REAR_AUTO_TEMPERATURE)) {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC;
        } else {
            isAutomatic = HvacServiceInterfaceConstants.TemperatureType.MANUAL;
        }
        return isAutomatic;
    }

    /**
     * @breif Method to get the Next Temp in Manual.
     * @param lastIndex For given property.
     * @return int value.
     */
    private int getNextTempManual(int lastIndex) {
        int selectedData;
        if (lastIndex > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData = getTemperatureManualRange().get(lastIndex);
            } else {
                selectedData = getTemperatureManualRange().get(lastIndex + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Celsius.
     * @param lastIndex For given property.
     * @return Float value.
     */
    private float getNextTempCelsius(int lastIndex) {
        float selectedData;
        if (lastIndex > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData =  getTemperatureCelsiusRange().get(lastIndex);
            } else {
                selectedData = getTemperatureCelsiusRange().get(lastIndex + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the Next Temp in Fahrenheit.
     * @param lastIndex For given property.
     * @return int value.
     */
    private int getNextTempFahrenheit(int lastIndex) {
        int selectedData;
        if (lastIndex > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
                selectedData =  getTemperatureFahrenheitTempList().get(lastIndex);
            } else {
                selectedData = getTemperatureFahrenheitTempList().get(lastIndex + 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the prev Temp in Fahrenheit.
     * @param lastIndex For given property.
     * @return int value.
     */
    private int getPrevTempManual(int lastIndex) {
        int selectedData;

        if (lastIndex < ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
                selectedData = ClimatePopUpConstant.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData = getTemperatureManualRange().get(lastIndex - 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the prev Temp in Celsius.
     * @param lastIndex For given property.
     * @return Float value.
     */
    private float getPrevTempCelsius(int lastIndex) {
        float selectedData;

        if (lastIndex < ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
                selectedData = ClimatePopUpConstant.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData = getTemperatureCelsiusRange().get(lastIndex - 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the prev Temp in Fahrenheit.
     * @param lastIndex For given property.
     * @return int value.
     */
    private int getPrevTempFahrenheit(int lastIndex) {
        int selectedData;
        if (lastIndex < ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            selectedData = ClimatePopUpConstant.INVALID_DATA_VALUE;
        } else {
            if (lastIndex == ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
                selectedData = ClimatePopUpConstant.TemperatureRange.RANGE_ZERO;
            } else {
                selectedData = getTemperatureFahrenheitTempList().get(lastIndex - 1);
            }
        }
        return selectedData;
    }

    /**
     * @breif Method to get the temp value from the given index.
     * @return TemperatureValue value.
     */
    @Override
    public TemperatureValue getTempValueFromIndex(int status)
            throws OutOfRangeException {
        if (status > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX
                || status < ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            throw new OutOfRangeException("Temp index error : " + status
                    + " , Must be in between 0 and 26");
        }

        TemperatureValue temperatureValue =  new TemperatureValue();
        if (getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.MANUAL) {
            temperatureValue.setRotationAngle(getTemperatureManualRange().get(status));
        } else {
            int unit = HvacServiceManager.getInstance().getTempUnit();
            if (unit == HvacServiceInterfaceConstants.TemperatureUnit.CELSIUS) {
                float data =  getTemperatureCelsiusRange().get(status);
                temperatureValue.setCelsius(data);
            } else {
                int data = getTemperatureFahrenheitTempList().get(status);
                temperatureValue.setFahrenheit(data);
            }
        }
        return temperatureValue;
    }

    /**
     * @breif Method to get left padding according to the comfort item icon position
     *        according to the comfort position. arrow had has to visible.
     * @param mContext Current active context.
     * @return Item left padding.
     */
    @Override
    public int getBottomLeftArrowPadding(Context mContext) {
        int marginLeftValue = 0;
        if (ScreenConfig.getInstance().getNavBarItemsCount()
                == VehicleServiceConstants.NavBarItemCount.SIX) {
            switch (ScreenConfig.getInstance().getComfortIconPosition()) {
                case VehicleServiceConstants.NavBarItemCount.ONE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_1);
                    break;
                case VehicleServiceConstants.NavBarItemCount.TWO:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_2);
                    break;
                case VehicleServiceConstants.NavBarItemCount.THREE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_3);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FOUR:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_4);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FIVE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_5);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SIX:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_6);
                    break;
                default:
                    marginLeftValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                    break;
            }
        } else if (ScreenConfig.getInstance().getNavBarItemsCount()
                == VehicleServiceConstants.NavBarItemCount.SEVEN) {
            switch (ScreenConfig.getInstance().getComfortIconPosition()) {
                case VehicleServiceConstants.NavBarItemCount.ONE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_1);
                    break;
                case VehicleServiceConstants.NavBarItemCount.TWO:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_2);
                    break;
                case VehicleServiceConstants.NavBarItemCount.THREE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_3);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FOUR:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_4);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FIVE:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_5);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SIX:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_6);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SEVEN:
                    marginLeftValue = (int) mContext.getResources()
                            .getDimension(R.dimen.climate_nav_down_arrow_margin_left_7_7);
                    break;
                default:
                    marginLeftValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                    break;
            }
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, "Type not handled ");
        }
        return marginLeftValue;
    }


    /**
     * @brief Method is to get the drawable according to Airflow mode.
     * @param status value of the airflow mode status.
     */
    @Override
    public Bitmap getAirflowModeIcon(Context context, int status) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarAirflowModeIconResource(context, status);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @brief Method is to get the drawable according to Airflow mode when selected.
     * @param status value of the airflow mode status.
     */
    @Override
    public Bitmap getAirflowModeIconSelected(Context context, int status) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarAirflowModeSelectedResource(context, status);
        return writeToBitmap(drawable, true);
    }

    /**
     * @brief Method is to get the drawable according to tri mode.
     * @param status value of the tri mode status.
     */
    @Override
    public Bitmap getTriModeIcon(Context context, int status) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarTriModeResource(context, status);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @brief Method is to get the drawable according to tri mode when selected
     * @param status value of the tri mode status.
     */
    @Override
    public Bitmap getTriModeIconSelected(Context context, int status) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarTriModeSelectedResource(context, status);
        return writeToBitmap(drawable, true);
    }

    /**
     * @breif Method is to get the drawable for Climate off.
     * @param context Current Context
     * @param isVisible boolean for Climate HMI visible or not
     * @return Bitmap Drawable bitmap.
     */
    @Override
    public Bitmap getClimateOffIcon(Context context, boolean isVisible) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarClimateOffResource(context, isVisible);
        return writeToBitmap(drawable, isVisible);
    }

    /**
     * @brief Method is to get the drawable according to blower speed.
     * @param context Current Context
     * @param speed value of the blower speed.
     */
    @Override
    public Bitmap getBlowerSpeedIcon(Context context, int speed) throws ImageNotFoundError {
        Drawable drawable = mResourceProvider.getMenuBarBlowerSpeedIcon(context, speed);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @brief Method is to get the drawable according to blower speed.
     * @param context Current Context
     * @param speed value of the blower speed.
     */
    @Override
    public Bitmap getBlowerSpeedIconSelected(Context context, int speed) throws ImageNotFoundError {
        Drawable drawable = null;
        drawable = mResourceProvider.getMenuBarBlowerSpeedIconSelected(context, speed);
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @brief Method is to get the drawable according to blower mode.
     * @param context Current Context
     * @param isActive Climate module is visible or not
     * @return Bitmap Drawable Bitmap
     */
    @Override
    public Bitmap getBlowerModeAuto(Context context, Boolean isActive) {
        Drawable drawable = mResourceProvider.getMenuBarAirflowModeAutoResource(context, isActive);
        return writeToBitmap(drawable, isActive);
    }

    /**
     * @brief Method is to convert drawable to bitmap.
     * @param drawable drawable icon.
     * @param flag selected or not
     * @return bitmap.
     */
    private Bitmap writeToBitmap(Drawable drawable, boolean flag) {
        Bitmap bitmap;
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.setState(new int[]{flag ? android.R.attr.state_selected : -android.R.attr.state_selected});
        final int saveCount = canvas.save();
        drawable.draw(canvas);
        canvas.restoreToCount(saveCount);
        return bitmap;
    }

    /**
     * @brief Get left vented seat drawable.
     * @return Drawables.
     */
    private Drawable getVentedLeftSeatDrawableOnModelBased(Context context, int index,
                                                           int seatSide) throws OutOfRangeException {
        Drawable disableVentedLeftSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfRu(context, maxLevel);
                } else {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfBev(context, maxLevel);
                }
            }
            disableVentedLeftSeatDrawable = mLeftDisabledVentedDrawable;
        } else {
            if (mLeftVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfToroMca(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfBev(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfRenegade(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfCompass(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfWl(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfPromaster(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isHdccVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfHdcc(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDsVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfDs(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDtVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfDt(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRuVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfRu(context, maxLevel);
                } else {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfBev(context, maxLevel);
                }
            }
            disableVentedLeftSeatDrawable = mLeftVentedDrawable[validIndex];
        }
        return disableVentedLeftSeatDrawable;
    }


    /**
     * @brief Get left vented seat drawable.
     * @return Drawables.
     */
    private Drawable getVentedLeftSeatDrawableOnModelBasedStatusbar(Context context, int index,
                                                           int seatSide) throws OutOfRangeException {
        Drawable disableVentedLeftSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledVentedDrawable = getDisableVentedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftDisabledVentedDrawable
                            = getDisableVentedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disableVentedLeftSeatDrawable = mLeftDisabledVentedDrawable;
        } else {
            if (mLeftVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isHdccVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDsVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDtVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRuVehicle())) {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftVentedDrawable = getVentedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disableVentedLeftSeatDrawable = mLeftVentedDrawable[validIndex];
        }
        return disableVentedLeftSeatDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_VENT)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_TORO_MCA),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_TORO_MCA)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_TORO_MCA)};
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT)};
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfToroMcaStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_TORO_MCA), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfBev(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_BEV_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_BEV_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_BEV), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfBevStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_BEV_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_BEV), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RENEGADE),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_RENEGADE), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRenegadeStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_RENEGADE), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_COMPASS), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfCompassStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_COMPASS), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfWl(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_WL_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_WL_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_WL),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context, UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT)};
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfWlStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_WL_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_WL_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfPromaster(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfPromasterStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfHdccStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDs(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDsStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDt(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfDtStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRu(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedLeftSeatDrawableOfRuStatusbar(Context context, int maxLevel) {
        Drawable[] leftVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL), };
        } else {
            leftVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT_STATUS_BAR), };
        }
        return leftVentedDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @return Drawables.
     */
    private Drawable getVentedRightSeatDrawableOnModelBased(Context context, int index,
                                                            int seatSide) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        Drawable disabledVentedRightSeatDrawable;
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfRu(context, maxLevel);
                } else {
                    mRightDisabledVentedDrawable = getDisableVentedRightSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledVentedRightSeatDrawable = mRightDisabledVentedDrawable;
        } else {
            if (mRightVentedDrawable == null) {
                if ((ScreenConfig.getInstance().isToroMcaVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfToroMca(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfBev(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfRenegade(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfCompass(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfWl(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfPromaster(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isHdccVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfHdcc(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDsVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfDs(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDtVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfDt(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRuVehicle())) {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfRu(context, maxLevel);
                } else {
                    mRightVentedDrawable = getVentedRightSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledVentedRightSeatDrawable = mRightVentedDrawable[validIndex];
        }
        return disabledVentedRightSeatDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @return Drawables.
     */
    private Drawable getVentedRightSeatDrawableOnModelBasedStatusbar(Context context, int index,
                                                            int seatSide) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        Drawable disabledVentedRightSeatDrawable;
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightDisabledVentedDrawable
                            = getDisableVentedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledVentedRightSeatDrawable = mRightDisabledVentedDrawable;
        } else {
            if (mRightVentedDrawable == null) {
                if ((ScreenConfig.getInstance().isToroMcaVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isHdccVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDsVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDtVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRuVehicle())) {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightVentedDrawable
                            = getVentedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledVentedRightSeatDrawable = mRightVentedDrawable[validIndex];
        }
        return disabledVentedRightSeatDrawable;
    }

    /**
     * @breif Get left vented indicator drawable.
     * @return Drawables.
     */
    private Drawable getVentedIndicatorDrawable(Context context, int index, int seatSide) throws OutOfRangeException {
        Drawable disabledVentedIndicatorDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfToroMcaVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfBevVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfRenegadeVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfCompassVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfWlVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfHdccVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfDsVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfDtVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfRuVehicle(context, maxLevel);
                } else {
                    mDisabledIndicatorVentedDrawable = getDisabledDrawableOfBevVehicle(context, maxLevel);
                }
            }
            disabledVentedIndicatorDrawable = mDisabledIndicatorVentedDrawable;
        } else {
            if (mIndicatorVentedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfRu(context, maxLevel);
                } else {
                    mIndicatorVentedDrawable = getVentedIndicatorDrawableOfBev(context, maxLevel);
                }
            }
            disabledVentedIndicatorDrawable = mIndicatorVentedDrawable[validIndex];
        }
        return disabledVentedIndicatorDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_VENT)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_TORO_MCA), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfToroMcaStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_TORO_MCA), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfBev(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_BEV_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_VENT)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_BEV)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_BEV), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT)};
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfBevStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_BEV_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_BEV), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_RENEGADE), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRenegadeStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_RENEGADE), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfCompassStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfWl(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfWlStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfPromaster(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfPromasterStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfHdccStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDs(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDsStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDt(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfDtStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRu(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_VENT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_VENT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedRightSeatDrawableOfRuStatusbar(Context context, int maxLevel) {
        Drawable[] rightVentedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_VENT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_VENT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL), };
        } else {
            rightVentedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT_STATUS_BAR), };
        }
        return rightVentedDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_TORO_MCA), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_TORO_MCA), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfBev(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_INDICATOR_VENT_BEV)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_BEV), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_BEV), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RENEGADE), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_RENEGADE), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_COMPASS), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_COMPASS), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfWl(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_WL), };
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_WL), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_WL), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_HDCC), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_HDCC), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfDt(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DT), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_DT), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfDs(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                                UiResourceConstants.OFF_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DS), };
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DS), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_DS), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get vented indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getVentedIndicatorDrawableOfRu(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_VENT_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RU), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_VENT_RU), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedLeftSeatDrawableOnModelBased(Context context, int index,
                                                           int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedLeftSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRu(context, maxLevel);
                } else {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftDisabledHeatedDrawable;
        } else {
            if (mLeftHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfRu(context, maxLevel);
                } else {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftHeatedDrawable[validIndex];
        }
        return disabledHeatedLeftSeatDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedLeftDriverSeatDrawableOnModelBasedStatusBar(Context context, int index,
                                                           int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedLeftSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftDisabledHeatedDrawable;
        } else {
            if (mLeftHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftHeatedDrawable
                            = getHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftHeatedDrawable[validIndex];
        }
        return disabledHeatedLeftSeatDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;

    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfToroMcaStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_TORO_MCA_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_TORO_MCA_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_TORO_MCA_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;

    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfBev(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_BEV_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfBevStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_BEV_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_BEV_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_BEV_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_BEV_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT), };
        }
        return  leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRenegadeStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RENEGADE_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RENEGADE_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RENEGADE_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                                UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return  leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfCompassStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_COMPASS_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_COMPASS_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_COMPASS_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfWl(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfWlStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_WL_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_WL_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_WL_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfPromaster(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfPromasterStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_PROMASTER_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfHdccStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_HDCC_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_HDCC_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_HDCC_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDs(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }


    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDsStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DS_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DS_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DS_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDt(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfDtStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRu(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfRuStatusbar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RU_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RU_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RU_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedRightSeatDrawableOnModelBased(Context context, int index,
                                                            int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedRightSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRu(context, maxLevel);
                } else {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightDisabledHeatedDrawable;
        } else {
            if (mRightHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfRu(context, maxLevel);
                } else {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightHeatedDrawable[validIndex];
        }
        return disabledHeatedRightSeatDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedRightDriverSeatDrawableOnModelBasedStatusbar(Context context, int index,
                                                            int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedRightSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightDisabledHeatedDrawable;
        } else {
            if (mRightHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightHeatedDrawable
                            = getHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightHeatedDrawable[validIndex];
        }
        return disabledHeatedRightSeatDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfToroMcaStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfBev(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_BEV_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfBevStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfRenegadeStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfCompassStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfWl(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfWlStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_WL_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfPromaster(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfPromasterStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfHdccStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfDs(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT)};
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfDsStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfDt(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfDtStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_DT_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfRu(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfRuStatusbar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_RU_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_OFF_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_LOW_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_HIGH_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    private Drawable getHeatedIndicatorDrawable(Context context, int index, int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedIndicatorDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorHeatedDrawable = getDisableIndicatorHeatSeatDrawableOfRu(context, maxLevel);
                } else {
                    mDisabledIndicatorHeatedDrawable
                            = getDisableIndicatorHeatSeatDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedIndicatorDrawable = mDisabledIndicatorHeatedDrawable;
        } else {
            if (mIndicatorHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfRu(context, maxLevel);
                } else {
                    mIndicatorHeatedDrawable
                            = getHeatedIndicatorDrawableOfBev(context, maxLevel);
                }
            }
            disabledHeatedIndicatorDrawable
                    = mIndicatorHeatedDrawable[validIndex];
        }
        return disabledHeatedIndicatorDrawable;
    }

    /**
     * @breif Get heated wheel indicator drawable. Indicator is same as Heated Seat.
     * @return Drawables.
     */
    private Drawable getHeatedWheelIndicatorDrawable(Context context, int index) throws OutOfRangeException {
        Drawable heatedWheelIndicatorDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorHeatedWheelDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfRu(context, maxLevel);
                } else {
                    mDisabledIndicatorHeatedWheelDrawable
                            = getDisableIndicatorHeatSeatDrawableOfBev(context, maxLevel);
                }
            }
            heatedWheelIndicatorDrawable = mDisabledIndicatorHeatedDrawable;
        } else {
            if (mIndicatorHeatedWheelDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfRu(context, maxLevel);
                } else {
                    mIndicatorHeatedWheelDrawable
                            = getHeatedIndicatorDrawableOfBev(context, maxLevel);
                }
            }
            heatedWheelIndicatorDrawable = mIndicatorHeatedWheelDrawable[validIndex];
        }
        return heatedWheelIndicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfToroMca(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfBev(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_BEV), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context, UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context, UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_BEV)};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_BEV),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_BEV), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_BEV), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfRenegade(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RENEGADE), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RENEGADE),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RENEGADE), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfCompass(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_COMPASS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_COMPASS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_COMPASS), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfWl(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_WL), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_WL),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_WL), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_WL), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfHdcc(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_HDCC), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_HDCC),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_HDCC), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_HDCC), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfDt(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DT), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DT),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DT), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_DT), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfDs(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DS), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DS),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DS), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_DS), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get heated indicator drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedIndicatorDrawableOfRu(Context context, int maxLevel) {
        Drawable[] indicatorDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_INDICATOR_HEAT_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RU), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RU),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RU), };
        } else {
            indicatorDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_INDICATOR_HEAT_RU), };
        }
        return indicatorDrawable;
    }

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    private Drawable getOtherHeatedWheelBitmapOnModelBasedStatusbar(Context context,
                                                                    int index) throws OutOfRangeException {
        Drawable disabledHeatedWheelDrawable = null;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        int seatPosition = ComfortSeatServiceManager.getInstance().getSeatDriverSide();

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledHeatedWhealDrawable == null) {
                mDisabledHeatedWhealDrawable = getDisabledHeatedWheelDrawableOnModelBasedStatusBar(context,
                        seatPosition);
            }
            disabledHeatedWheelDrawable = mDisabledHeatedWhealDrawable;
        } else {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_WL_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_WL_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_HDCC_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_HDCC_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_HDCC_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_HDCC_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_DS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_DS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DS_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DS_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_DT_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_DT_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DT_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DT_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_RU_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_RU_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RU_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RU_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU_STATUS_BAR), };
                    }
                }
            } else {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };
                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR), };
                    }
                }
            }
            if (mHeatedWhealDrawable != null) {
                disabledHeatedWheelDrawable = mHeatedWhealDrawable[validIndex];
            }
        }
        return disabledHeatedWheelDrawable;
    }

    /**
     * @breif Get right heated wheal drawable.
     * @return Drawables.
     */
    private Drawable getOtherHeatedWheelBitmapOnModelBased(Context context, int index) throws OutOfRangeException {
        Drawable disabledHeatedWheelDrawable = null;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        int seatPosition = ComfortSeatServiceManager.getInstance().getSeatDriverSide();

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledHeatedWhealDrawable == null) {
                mDisabledHeatedWhealDrawable = getDisabledHeatedWheelDrawableOnModelBasedStatusBar(context,
                        seatPosition);
            }
            disabledHeatedWheelDrawable = mDisabledHeatedWhealDrawable;
        } else {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_COMPASS_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_WL_STATUS_BAR), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_WL_STATUS_BAR), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_WL_STATUS_BAR), };
                    }
                }
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_HDCC),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_HDCC),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_HDCC), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_HDCC), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_HDCC), };
                    }
                }
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_DS),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_DS),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DS), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DS), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DS), };
                    }
                }
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_DT),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_DT),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DT), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_DT), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_DT), };
                    }
                }
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_RU),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_RU),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RU), };

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_RU), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_RU), };
                    }
                }
            } else {
                if (mHeatedWhealDrawable == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.LOW_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV_STATUS_BAR), };
                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR),
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.HIGH_STEERING_WHEEL_BEV), };
                    } else {
                        mHeatedWhealDrawable = new Drawable[]{
                                Utils.getDrawableResource(context,
                                        UiResourceConstants.OFF_STEERING_WHEEL_BEV_STATUS_BAR), };
                    }
                }
            }
            if (mHeatedWhealDrawable != null) {
                disabledHeatedWheelDrawable = mHeatedWhealDrawable[validIndex];
            }
        }
        return disabledHeatedWheelDrawable;
    }


    /**
     * @brief Method to get the bitmap object from drawable.
     * @param drawable Current drawable.
     * @return Bitmap object.
     */
    private Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap = null;
        try {

            bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(),
                    Bitmap.Config.ARGB_8888);

            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        } catch (OutOfMemoryError e) {
            TraceLog.log(Log.WARN, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                    "Error occured in conversion of VectorDrawable to Bitmap");
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);

        }
        return bitmap;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfToroMcaStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_TORO_MCA_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfBevStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_BEV_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfRenegadeStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RENEGADE_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfPromaster(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfPromasterStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_PROMASTER_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfHdcc(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfHdccStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_HDCC_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfDs(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfDsStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DS_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /** @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */

    public Drawable getDisabledHeatedLeftSeatDrawableOfDt(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /** @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */

    public Drawable getDisabledHeatedLeftSeatDrawableOfDtStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfRu(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfRuStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RU_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfCompassStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_COMPASS_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfWlStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_WL_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfToroMcaStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfBevStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfRenegadeStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfCompassStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfWlStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfPromasterStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfHdccStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfDtStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfDsStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfRuStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_STATUSBAR_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfToroMca(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfToroMcaStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT_STATUS_BAR);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Integer getDisableVentedLeftSeatIdOfToroMca(Context context, int level) {
        String id;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            id = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            id = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            id = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA;
        } else {
            id = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT;
        }
        return getResourceId(context, id);
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfBev(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfBevStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT_STATUS_BAR);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Integer getDisableVentedLeftSeatIdOfBev(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV;
        } else {
            mDrawable = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT;

        }
        return getResourceId(context, mDrawable);
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfRenegade(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfRenegadeStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT_STATUS_BAR);

        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Integer getDisableVentedLeftSeatIdOfRenegade(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE;
        } else {
            mDrawable = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT;

        }
        return getResourceId(context, mDrawable);
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfCompass(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfCompassStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Integer getDisableVentedLeftSeatIdOfCompass(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS;
        } else {
            mDrawable = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT;
        }
        return getResourceId(context, mDrawable);
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfWl(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfWlStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_PROMASTER);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfPromasterStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_PROMASTER);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfHdccStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfDsStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfDtStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get left vented seat drawable.
     * @param context current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableVentedLeftSeatDrawableOfRuStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT_STATUS_BAR);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_STATUSBAR_DISABLED_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @param context current context
     * @param level current level
     * @return Drawables.
     * @breif Get left vented seat drawable.
     */
    public Integer getDisableVentedLeftSeatIdOfWl(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mDrawable = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT;
        }
        return getResourceId(context, mDrawable);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfToroMcaStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT_STATUS_BAR);
        }
        return mDrawable;
    }


    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Integer getDisableVentedRightSeatIdOfToroMca(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA;
        } else {
            mDrawable = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT;
        }
        return getResourceId(context, mDrawable);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfBevStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT_STATUS_BAR);
        }
        return mDrawable;
    }


    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Integer getDisableVentedRightSeatIdOfBev(Context context, int level) {
        String mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV;
        } else {
            mDrawable =  UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT;
        }
        return getResourceId(context, mDrawable);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfRenegadeStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfCompassStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfWlStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfPromasterStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfHdccStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfDsStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfRuStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT_STATUS_BAR);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT);
        }
        return mDrawable;
    }


    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisableVentedRightSeatDrawableOfDtStatusbar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_STATUSBAR_DISABLED_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param seatPosition : current seatPosition
     * @return Drawables.
     */
    public Drawable getDisabledHeatedWheelDrawableOnModelBased(Context context, int seatPosition) {
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_TORO_MCA_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_BEV_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_RENEGADE_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isCompassVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_COMPASS_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_WL_STATUS_BAR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_HDCC);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_DT);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_DS);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_RU);
        } else {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_BEV);
        }
        return mDisabledHeatedWhealDrawable;
    }

    /**
     * @breif Get right vented seat drawable.
     * @param context : current context
     * @param seatPosition : current seatPosition
     * @return Drawables.
     */
    public Drawable getDisabledHeatedWheelDrawableOnModelBasedStatusBar(Context context, int seatPosition) {
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_TORO_MCA_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_BEV_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_RENEGADE_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isCompassVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                        UiResourceConstants.DISABLED_STEERING_WHEEL_COMPASS_STATUS_BAR);

        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_WL_STATUS_BAR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_HDCC_STATUS_BAR);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_DT_STATUS_BAR);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_DS_STATUS_BAR);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_RU_STATUS_BAR);
        } else {
            mDisabledHeatedWhealDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_STEERING_WHEEL_BEV_STATUS_BAR);
        }
        return mDisabledHeatedWhealDrawable;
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_TORO_MCA);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_BEV);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RENEGADE);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_COMPASS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_WL);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_HDCC);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DS);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DT);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_VENT_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RU);

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU);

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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_BEV);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_BEV);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_BEV);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RENEGADE);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RENEGADE);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_COMPASS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_COMPASS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_WL);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_WL);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_WL);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_HDCC);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_HDCC);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_HDCC);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DT);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DT);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_DT);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DS);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DS);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_DS);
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
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RU);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RU);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_INDICATOR_HEAT_RU);
        }
        return mDrawable;
    }


    /**
     * @brief Method to get the driver side proxi.
     * @return int : driver side status.
     */
    @Override
    public int getDriverSide() {
        return ComfortSeatServiceManager.getInstance().getSeatDriverSide();
    }



    /**
     * @param context Current context.
     * @return
     */
    @Override
    public boolean isBevScreen(Context context) {
        return (ScreenConfig.getInstance().isBevVehicle()
                && (CommonControlConstants.ScreenSize.SEVEN_INCH == screenSize(context)
                || CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH == screenSize(context)));
    }

    /**
     * @breif Method to get the screen size.
     * @param seatId Current context.
     * @return Eight point four screen or not.
     */
    @Override
    public boolean comfortStatusAvailability(int seatId) {
        TraceLog.entryLog();
        boolean isAvailability = false;
        ConcurrentHashMap<Integer, Object> featureAvailableMap = FeatureSetServiceManager
                .getInstance().getComfortFeatureMap();
        for (Map.Entry<Integer, Object> entry : featureAvailableMap.entrySet()) {
            if (entry.getValue() instanceof Boolean && entry.getKey() == seatId) {
                isAvailability = (Boolean) entry.getValue();
            }
        }
        TraceLog.exitLog();
        return isAvailability;
    }

    /**
     * @breif Method to get the screen size.
     * @param popupType Current context.
     * @return Eight point four screen or not.
     */
    @Override
    public Point leftControlPopupPosition(Context context, int popupType, boolean appStatus) {
        TraceLog.entryLog();
        int mY = 0;
        int mX;
        /*
         *App is in foreground */
        if (appStatus) {

            int powerStatus = HvacServiceManager.getInstance()
                    .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
            if (ScreenConfig.getInstance().isSeatTabAvailable()) {
                if (ScreenConfig.getInstance().isSevenInch()) {
                    mX = context.getResources().getInteger(R.integer.comfort_left_x_position_seat_pnet);
                } else {
                    if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mX = context.getResources().getInteger(R.integer.comfort_left_x_position_seat_pnet_eight);
                    } else {
                        mX = context.getResources().getInteger(R.integer.comfort_left_x_position_seat);
                    }
                }
            } else {
                mX = context.getResources().getInteger(R.integer.comfort_left_x_position);
                if (ScreenConfig.getInstance().isTenPointTwoFiveInch()
                        && powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                    mX = context.getResources().getInteger(R.integer.comfort_left_x_position_off);
                }
            }
            boolean heatedAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT);
            boolean heatedWheelAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
            boolean ventedAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT);
            int driverSide = ComfortSeatServiceManager.getInstance().getSeatDriverSide();
            TraceLog.log(ClimatePopUpConstant.TAG, "ventedAvl: " + ventedAvl);
            if (popupType == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                    || popupType == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED) {
                mY = context.getResources().getInteger(R.integer.comfort_left_heated_y_position);

                if (mUtil.isPNetArchitecture()) {
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isSevenInch()) {
                        if (heatedAvl && !heatedWheelAvl && !ventedAvl || (heatedAvl && heatedWheelAvl && !ventedAvl)) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        } else {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            if (!heatedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_one_seat_y_position);
                            } else if (!ventedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_one_seat_heat_y_position);
                            } else {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_position_psgr_seat);
                            }
                        } else {
                            if ((heatedAvl && !heatedWheelAvl && !ventedAvl)) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_drvr_one_seat_heat_y_position);
                            } else if (heatedWheelAvl && !ventedAvl)  {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_position_two_seat);
                            }  else if (!heatedWheelAvl && ventedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heatedseat_vented_y_position_two_seat);
                            } else {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_position_seat);
                            }
                        }
                    }
                    if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT
                            && ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                        mY = context.getResources().getInteger(R.integer.comfort_right_heated_y_position);
                    }
                } else {
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_heated_y_position_seat);
                    } else if (ScreenConfig.getInstance().isTenPointTwoFiveInch()
                            && powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_heated_y_position_off);
                    } else {
                        TraceLog.log(ClimatePopUpConstant.TAG, "Type not handled ");
                    }
                }
            } else if (popupType == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED) {

                if (!heatedAvl && !ventedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_left_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_one_seat_steering_y_position);
                    }
                } else if (!heatedAvl && ventedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_left_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_wheel_y_position_psgr_seat);
                    }
                } else if (!ventedAvl && heatedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_left_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_two_seat_last_wheel_y_position);
                    }
                } else {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_left_wheel_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_wheel_y_position_pnet);
                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_wheel_y_position_driver_seat);
                        }
                    } else {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_wheel_y_position_seat);
                        }
                    }
                }
            } else if (popupType == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                    || popupType == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED) {

                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    if ((heatedAvl && ventedAvl && !heatedWheelAvl) || (ventedAvl && heatedWheelAvl && !heatedAvl)) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_vented_y_position);

                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isEightPointFourInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_vent_wheel_seat_last_y_position);
                            }
                        } else {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isEightPointFourInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_vented_y_position_seat);
                            }
                        }
                    } else if ((!heatedAvl && !heatedWheelAvl) && ventedAvl) {
                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_one_seat_vented_y_position);
                        }
                    } else {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_heated_y_position);

                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                            if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_vented_y_position_driver_seat);
                            }

                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_vented_y_position_driver_seat);
                        }
                    }
                } else {
                    if (!heatedAvl || !ventedAvl) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_vented_y_position);
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_one_seat_vented_y_position);
                        }
                    } else {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_left_heated_y_position);
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_two_seat_last_y_position);
                        }
                    }
                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        }
                        if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_vented_y_position_driver_seat);
                        }
                    }
                }
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, "Type not handled " + popupType);
                mY = 0;
            }
        } else {
            mX = context.getResources().getInteger(R.integer.comfort_bg_left_x_position);
            mY = context.getResources().getInteger(R.integer.comfort_bg_left_y_position);
        }
        TraceLog.exitLog();
        return new Point(mX, mY);
    }

    /**
     * @breif Method to get the screen size.
     * @param popupType Current context.
     * @return Eight point four screen or not.
     */
    @Override
    public Point rightControlPopupPosition(Context context, int popupType, boolean appStatus) {
        TraceLog.entryLog();
        int mY = 0;
        int mX;
        /*
         *App is in foreground */
        if (appStatus) {
            int powerStatus = HvacServiceManager.getInstance()
                    .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
            if (ScreenConfig.getInstance().isSeatTabAvailable()) {
                if (ScreenConfig.getInstance().isSevenInch()) {
                    mX = context.getResources().getInteger(R.integer.comfort_right_x_position_seat_pnet);
                } else {
                    if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mX = context.getResources().getInteger(R.integer.comfort_right_x_position_seat_pnet_eight);
                    } else {
                        mX = context.getResources().getInteger(R.integer.comfort_right_x_position_seat);
                    }
                }
            } else {
                mX = context.getResources().getInteger(R.integer.comfort_right_x_position);
                if (ScreenConfig.getInstance().isTenPointTwoFiveInch()
                        && powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                    mX = context.getResources().getInteger(R.integer.comfort_right_x_position_off);
                }
            }
            boolean heatedAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT);
            boolean ventedAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT);
            boolean heatedWheelAvl = comfortStatusAvailability(ComfortSeatInterfaceConstants
                    .ComfortSeatFeatureId.HEATED_STEERING_WHEEL);
            int driverSide = ComfortSeatServiceManager.getInstance().getSeatDriverSide();
            TraceLog.log(ClimatePopUpConstant.TAG, "ventedAvl: " + ventedAvl);
            if (popupType == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                    || popupType == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED) {

                mY = context.getResources().getInteger(R.integer.comfort_right_heated_y_position);

                if (mUtil.isPNetArchitecture()) {
                    if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                        if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                            mY = context.getResources().getInteger(R.integer.comfort_left_heated_y_position);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isSevenInch()) {
                        if ((heatedAvl && !heatedWheelAvl && !ventedAvl)
                                || (heatedAvl && heatedWheelAvl && !ventedAvl)) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        } else {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                            if ((heatedAvl && !heatedWheelAvl && !ventedAvl)) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_drvr_one_seat_heat_y_position);
                            } else if (heatedWheelAvl && !ventedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_heated_y_position_two_seat);
                            } else if (!heatedWheelAvl && ventedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_heatedseat_vented_y_position_two_seat);
                            } else {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_heated_y_position_seat);
                            }
                        } else {
                            if (!heatedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_one_seat_y_position);
                            } else if (!ventedAvl) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_one_seat_heat_y_position);
                            } else {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_heated_y_position_psgr_seat);
                            }
                        }
                    }
                } else {
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_heated_y_position_seat);
                    } else if (ScreenConfig.getInstance().isTenPointTwoFiveInch()
                            && powerStatus == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_heated_y_position_off);
                    } else {
                        TraceLog.log(ClimatePopUpConstant.TAG, "Type not handled ");
                    }
                }

            } else if (popupType == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED) {
                if (!heatedAvl && !ventedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_right_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_one_seat_y_position);
                    }
                } else if (!heatedAvl && ventedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_right_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_heatedwheel_y_position_psgr_seat);
                    }
                } else if (!ventedAvl && heatedAvl) {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_right_heated_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_middle_position_seat_pnet);
                        }
                    }
                    if (ScreenConfig.getInstance().isSeatTabAvailable()
                            && ScreenConfig.getInstance().isEightPointFourInch()) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_two_seat_last_wheel_y_position);
                    }
                } else {
                    mY = context.getResources().getInteger(R.integer
                            .comfort_right_wheel_y_position);

                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_wheel_y_position_pnet);
                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_wheel_y_position_driver_seat);
                            } else {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_wheel_y_position_psgr_seat);
                            }
                        }
                    } else {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_right_wheel_y_position_psgr_seat);
                        }
                    }
                }
            } else if (popupType == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                    || popupType == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED) {

                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
                    if ((heatedAvl && ventedAvl && !heatedWheelAvl) || (ventedAvl && heatedWheelAvl && !heatedAvl)) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_vented_y_position);

                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isEightPointFourInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_two_seat_last_y_position);
                            }
                        } else {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isEightPointFourInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_right_vented_y_position_seat);
                            }
                        }
                    } else if ((!heatedAvl && !heatedWheelAvl) && ventedAvl) {
                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_right_one_seat_vent_y_position);
                        }
                    } else {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_heated_y_position);

                        if (mUtil.isPNetArchitecture()) {
                            if (ScreenConfig.getInstance().isSeatTabAvailable()
                                    && ScreenConfig.getInstance().isSevenInch()) {
                                mY = context.getResources().getInteger(R.integer
                                        .comfort_left_heated_y_seven_position_seat_pnet);
                            }
                        }
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_right_vented_y_position_driver_seat);
                        }
                        if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                            mY = context.getResources().getInteger(R.integer.comfort_right_vented_y_position);
                        }
                    }
                } else {
                    if (!heatedAvl || !ventedAvl) {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_vented_y_position);
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_right_one_vent_seat_y_position);
                        }
                    } else {
                        mY = context.getResources().getInteger(R.integer
                                .comfort_right_heated_y_position);
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isEightPointFourInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_right_two_vented_seat_last_y_position);
                        }
                        if (ScreenConfig.getInstance().isTenPointTwoFiveInch()) {
                            mY = context.getResources().getInteger(R.integer.comfort_right_vented_y_position);
                        }
                    }
                    if (mUtil.isPNetArchitecture()) {
                        if (ScreenConfig.getInstance().isSeatTabAvailable()
                                && ScreenConfig.getInstance().isSevenInch()) {
                            mY = context.getResources().getInteger(R.integer
                                    .comfort_left_heated_y_seven_position_seat_pnet);
                        }
                    }
                }
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, "Type not handled " + popupType);
                mY = 0;
            }
        } else {
            mX = context.getResources().getInteger(R.integer.comfort_bg_right_x_position);
            mY = context.getResources().getInteger(R.integer.comfort_bg_left_y_position);
        }
        TraceLog.exitLog();
        return new Point(mX, mY);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param context Current context
     * @param status Value of the status.
     */
    @Override
    public int updateRearBlowerModeWl(Context context, int status) throws ImageNotFoundError {
        String drawable;
        switch (status) {
            case HvacServiceInterfaceConstants.RearModeStatus.PNL_MD:
                drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE;
                break;
            case HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD:
                drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FACE_AND_FEET;
                break;

            case HvacServiceInterfaceConstants.RearModeStatus.FLR_MD:
                drawable = UiResourceConstants.GRAPHICS_COMFORT_POPUP_FEET;
                break;

            default:
                throw new ImageNotFoundError(IMAGE_NOT_FOUND + status);
        }
        return getResourceId(context, drawable);
    }

    /**
     * @brief Method is to get the Tir mode status.
     * @param context Current context
     * @param strResource Resource string.
     */
    @Override
    public int getComfortResource(Context context, String strResource) {
        return getResourceId(context, strResource);
    }

    @Override
    public Bitmap getPassengerHeatedBitmapStatusBar(Context context, int index) throws OutOfRangeException {
        Drawable drawable;
        if (ComfortSeatServiceManager.getInstance().getSeatDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            drawable = getHeatedRightSeatDrawableOnModelBasedStatusBar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        } else {
            drawable = getHeatedLeftSeatDrawableOnModelBasedStatusBar(context, index,
                    ComfortSeatInterfaceConstants.SeatPosition.PASS);
        }
        return getBitmapFromDrawable(drawable);
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedRightSeatDrawableOnModelBasedStatusBar(Context context, int index,
                                                            int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedRightSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightDisabledHeatedDrawable
                            = getDisableHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightDisabledHeatedDrawable;
        } else {
            if (mRightHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mRightHeatedDrawable = getHeatedRightSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedRightSeatDrawable = mRightHeatedDrawable[validIndex];
        }
        return disabledHeatedRightSeatDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    private Drawable getHeatedLeftSeatDrawableOnModelBasedStatusBar(Context context, int index,
                                                           int seatSide) throws OutOfRangeException {
        Drawable disabledHeatedLeftSeatDrawable;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
                && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftDisabledHeatedDrawable
                            = getDisabledHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftDisabledHeatedDrawable;
        } else {
            if (mLeftHeatedDrawable == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfToroMcaStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfRenegadeStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfCompassStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfWlStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfPromasterStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfHdccStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfDsStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfDtStatusbar(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfRuStatusbar(context, maxLevel);
                } else {
                    mLeftHeatedDrawable = getHeatedLeftSeatDrawableOfBevStatusbar(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatDrawable = mLeftHeatedDrawable[validIndex];
        }
        return disabledHeatedLeftSeatDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @param context : current context
     * @param level current level
     * @return Drawables.
     */
    public Drawable getDisableHeatedRightSeatDrawableOfPromasterStatusBar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get right heated seat drawable.
     * @return Drawables.
     */
    private Drawable[] getHeatedRightSeatDrawableOfPromasterStatusBar(Context context, int maxLevel) {
        Drawable[] rightHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        } else {
            rightHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT_STATUS_BAR), };
        }
        return rightHeatedDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @param context : current context
     * @param level : current level
     * @return Drawables.
     */
    public Drawable getDisabledHeatedLeftSeatDrawableOfPromasterStatusBar(Context context, int level) {
        Drawable mDrawable;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_PROMASTER);
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        } else {
            mDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR);
        }
        return mDrawable;
    }

    /**
     * @breif Get left heated seat drawable.
     * @return Drawables.
     */
    public Drawable[] getHeatedLeftSeatDrawableOfPromasterStatusBar(Context context, int maxLevel) {
        Drawable[] leftHeatedDrawable;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_PROMASTER),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER), };

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR),
                    Utils.getDrawableResource(context,
                            UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };
        } else {
            leftHeatedDrawable = new Drawable[]{
                    Utils.getDrawableResource(context,
                            UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT_STATUS_BAR), };
        }
        return leftHeatedDrawable;
    }

    /**
     * @brief Method to check whether rear left temp is valid or not
     * @return mValidRearTemp
     */
    @Override
    public int getValidRearLeftTemp() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        log(Log.WARN, HvacServiceConstants.TAG, "getValidRearTemp" + mValidRearLeftTemp);
        return mValidRearLeftTemp;
    }

    /**
     * @brief Method to check whether drv temp is valid or not
     * @return mValidFrontTemp
     */
    @Override
    public int getValidDrvTemp() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        log(Log.WARN, HvacServiceConstants.TAG, "getValidFrontTemp" + mValidDrvTemp);
        return mValidDrvTemp;
    }

    /**
     * @brief Method to set drv temp is valid or not
     * @param validtTemp : validtTemp
     */
    @Override
    public void setValidDrvTemp(int validtTemp) {
        TraceLog.entryLog();
        mValidDrvTemp = validtTemp;
        log(Log.WARN, HvacServiceConstants.TAG, "setValidFrontTemp" + mValidDrvTemp);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set rear left temp is valid or not
     * @param validRearTemp : validRearTemp
     */
    @Override
    public void setValidRearLeftTemp(int validRearTemp) {
        TraceLog.entryLog();
        mValidRearLeftTemp = validRearTemp;
        log(Log.WARN, HvacServiceConstants.TAG, "setValidRearTemp" + mValidRearLeftTemp);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether passenger temp is valid or not
     * @return mValidPsgTemp
     */
    public int getValidPsgTemp() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mValidPsgTemp;
    }

    /**
     * @brief Method to set passenger temp is valid or not
     * @param validPsgTemp : validPsgTemp
     */
    public void setValidPsgTemp(int validPsgTemp) {
        TraceLog.entryLog();
        mValidPsgTemp = validPsgTemp;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether rear right temp is valid or not
     * @return mValidRearRightTemp
     */
    public int getValidRearRightTemp() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mValidRearRightTemp;
    }

    /**
     * @brief Method to set rear right temp is valid or not
     * @param validRearRightTemp : validRearRightTemp
     */
    public void setValidRearRightTemp(int validRearRightTemp) {
        mValidRearRightTemp = validRearRightTemp;
    }

    /**
     * @brief Method to chech front or rear zone temperature valid or not
     * @param tempZone  : tempZone
     * @return True if temp is valid  or else false
     */
    public int isValidTemp(int tempZone) {
        entryLog();
        int isValid = HvacServiceConstants.INITIAL_VALUE;

        switch (tempZone) {
            case HvacServiceInterfaceConstants.FeatureKind.DRIVER_TEMP_CTRL:
                isValid = ClimatePopupUtil.getInstance().getValidDrvTemp();
                break;
            case HvacServiceInterfaceConstants.FeatureKind.PASS_TEMP_CTRL:
                isValid = ClimatePopupUtil.getInstance().getValidPsgTemp();
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_LEFT_TEMP_CTRL:
            case HvacServiceInterfaceConstants.FeatureKind.REAR_ZONE_TEMPERATURE:
                isValid = ClimatePopupUtil.getInstance().getValidRearLeftTemp();
                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_RIGHT_TEMP_CTRL:
                isValid = ClimatePopupUtil.getInstance().getValidRearRightTemp();
                break;
            default:
                break;

        }
        exitLog();
        log(Log.WARN, HvacServiceConstants.TAG, "isValidTemp" + tempZone + ":" + isValid);
        return isValid;
    }

    /**
     * @bried Method to get the driver side
     * @return int : driver side
     */
    @Override
    public int getTempDriverSide() {
        return ComfortSeatServiceManager.getInstance().getTempDriverSide();
    }
}

