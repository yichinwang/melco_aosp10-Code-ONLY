package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief: Clas to collect the resource id.
 */
public class AssetsResourceId {

    /**
     * Instance for Heated wheel indicator String.
     */
    private static AssetsResourceId sAssetsResourceId = null;

    /**
     * Constant for Wrong right vented index value
     */
    private static final String WRONG_RIGHT_VENTED_INDEX_VALUE = "Wrong right vented index value : ";

    /**
     * Instance for vented String.
     */
    private String[] mLeftVentedString = null;

    /**
     * Instance for vented indicator String.
     */
    private String[] mIndicatorVentedString = null;

    /**
     * Instance for vented indicator String.
     */
    private String[] mIndicatorHeatedString = null;

    /**
     * Instance for HSW indicator String.
     */
    private String[] mIndicatorHeatedWheelString = null;

    /**
     * Instance for vented String.
     */
    private String[] mRightVentedString = null;

    /**
     * Instance for heated String.
     */
    private String[] mLeftHeatedString = null;

    /**
     * Instance for heated String.
     */
    private String[] mRightHeatedString = null;

    /**
     * Instance for heated wheel String.
     */
    private String[] mHeatedWhealString = null;


    /**
     * Instance for  disabled heated String.
     */
    private String mLeftDisabledHeatedString = null;

    /**
     * Instance for  disabled heated String.
     */
    private String mRightDisabledHeatedString = null;

    /**
     * Instance for vented String.
     */
    private String mLeftDisabledVentedString = null;

    /**
     * Instance for vented String.
     */
    private String mRightDisabledVentedString = null;

    /**
     * Instance for heated wheel String.
     */
    private String mDisabledHeatedWhealString = null;

    /**
     * Instance for vented indicator String.
     */
    private String mDisabledIndicatorVentedString = null;

    /**
     * Instance for Heated indicator String.
     */
    private String mDisabledIndicatorHeatedString = null;

    /**
     * Instance for Heated wheel indicator String.
     */
    private String mDisabledIndicatorHeatedWheelString = null;

    /**
     * Instance for Heated wheel indicator String.
     */
    public static synchronized AssetsResourceId getInstance() {
        if (sAssetsResourceId == null) {
            sAssetsResourceId = new AssetsResourceId();
        }
        return sAssetsResourceId;
    }

    /**
     * @return Strings.
     * @brief Get left vented seat String.
     */
    public String getVentedLeftSeatStringOnModelBased(Context context, int index,
                                                      int seatSide) throws OutOfRangeException {
        String disableVentedLeftSeatString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId", "getVentedLeftSeatStringOnModelBased level: "
                + maxLevel + ",index: " + index);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledVentedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfRu(context, maxLevel);
                } else {
                    mLeftDisabledVentedString = getDisableVentedLeftSeatStringOfBev(context, maxLevel);
                }
            }
            disableVentedLeftSeatString = mLeftDisabledVentedString;
        } else {
            if (mLeftVentedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftVentedString = getVentedLeftSeatStringOfToroMca(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfBev(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfRenegade(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfCompass(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfWl(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isHdccVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfHdcc(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDsVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfDs(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isDtVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfDt(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRuVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfRu(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mLeftVentedString = getVentedLeftSeatStringOfPromaster(context, maxLevel);
                } else {
                    mLeftVentedString = getVentedLeftSeatStringOfBev(context, maxLevel);
                }
            }
            disableVentedLeftSeatString = mLeftVentedString[validIndex];
        }
        return disableVentedLeftSeatString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_TORO_MCA,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_TORO_MCA};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_BEV_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_BEV_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_BEV,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_BEV};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_DRIVER_VENT};
        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_RENEGADE,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_RENEGADE};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_VENT};
        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_COMPASS};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_WL_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_WL_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_HDCC_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_DRIVER_VENT};
        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_DT_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_DT_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_DS_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_DS_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_RU_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_RU_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_WL};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_DRIVER_VENT};

        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedLeftSeatStringOfPromaster(Context context, int maxLevel) {
        printContext(context);
        String[] leftVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT,
                UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_VENT,
                UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_VENT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_OFF_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_LOW_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_HIGH_PROMASTER};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_ON_COMPASS};
        } else {
            leftVentedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_VENT};
        }
        return leftVentedString;
    }

    /**
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getVentedRightSeatStringOnModelBased(Context context, int index,
                                                       int seatSide) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId", "getVentedRightSeatStringOnModelBased level: "
                + maxLevel + ",index: " + index);
        String disabledVentedRightSeatString;
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledVentedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfRu(context, maxLevel);
                } else {
                    mRightDisabledVentedString = getDisableVentedRightSeatStringOfBev(context, maxLevel);
                }
            }
            disabledVentedRightSeatString = mRightDisabledVentedString;
        } else {
            if (mRightVentedString == null) {
                if ((ScreenConfig.getInstance().isToroMcaVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfToroMca(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isBevVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfBev(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isRenegadeVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfRenegade(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isCompassVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfCompass(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isGChreokeeVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfWl(context, maxLevel);
                } else if ((ScreenConfig.getInstance().isPromasterVehicle())) {
                    mRightVentedString = getVentedRightSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightVentedString = getVentedRightSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightVentedString = getVentedRightSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightVentedString = getVentedRightSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightVentedString = getVentedRightSeatStringOfRu(context, maxLevel);
                } else {
                    mRightVentedString = getVentedRightSeatStringOfBev(context, maxLevel);
                }
            }
            disabledVentedRightSeatString = mRightVentedString[validIndex];
        }
        return disabledVentedRightSeatString;
    }

    /**
     * @return Strings.
     * @breif Get left vented indicator String.
     */
    public String getVentedIndicatorString(Context context, int index, int seatSide) throws OutOfRangeException {
        String disabledVentedIndicatorString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getVentedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId", "getVentedIndicatorString level: " + maxLevel + ",index: " + index);

        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException("Wrong left vented index value : " + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorVentedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfToroMcaVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfBevVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfRenegadeVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfCompassVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfWlVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfHdccVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfDsVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfDtVehicle(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorVentedString = getDisabledStringOfRuVehicle(context, maxLevel);
                } else {
                    mDisabledIndicatorVentedString = getDisabledStringOfBevVehicle(context, maxLevel);
                }
            }
            disabledVentedIndicatorString = mDisabledIndicatorVentedString;
        } else {
            if (mIndicatorVentedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorVentedString = getVentedIndicatorStringOfRu(context, maxLevel);
                } else {
                    mIndicatorVentedString = getVentedIndicatorStringOfBev(context, maxLevel);
                }
            }
            disabledVentedIndicatorString = mIndicatorVentedString[validIndex];
        }
        return disabledVentedIndicatorString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_TORO_MCA,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_TORO_MCA, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_BEV_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_BEV};


        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_BEV,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_BEV, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_RENEGADE,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_RENEGADE, };


        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_WL_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_WL_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_WL};


        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_WL,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_WL, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_PASSENGER_VENT};

        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfPromaster(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_PROMASTER};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };
        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_DS_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_DS_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_DT_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_DT_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String[] getVentedRightSeatStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] rightVentedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT,
                UiResourceConstants.LOW_RU_SEAT_PASSENGER_VENT,
                UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_VENT,
                UiResourceConstants.HIGH_RU_SEAT_PASSENGER_VENT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightVentedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_OFF_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_LOW_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_HIGH_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightVentedString = new String[]{
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_OFF_COMPASS,
                UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_ON_COMPASS, };

        } else {
            rightVentedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_PASSENGER_VENT};
        }
        return rightVentedString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.LOW_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.HIGH_INDICATOR_VENT_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_TORO_MCA,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_TORO_MCA};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_TORO_MCA};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_BEV,
                UiResourceConstants.LOW_INDICATOR_VENT_BEV,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_BEV,
                UiResourceConstants.HIGH_INDICATOR_VENT_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_BEV,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_BEV,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_BEV,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_BEV};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_BEV};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.LOW_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.HIGH_INDICATOR_VENT_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RENEGADE,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RENEGADE};

        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_RENEGADE};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_COMPASS,
                UiResourceConstants.LOW_INDICATOR_VENT_COMPASS,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_COMPASS,
                UiResourceConstants.HIGH_INDICATOR_VENT_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_COMPASS,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_COMPASS,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_COMPASS,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_COMPASS};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_COMPASS};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_WL,
                UiResourceConstants.LOW_INDICATOR_VENT_WL,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_WL,
                UiResourceConstants.HIGH_INDICATOR_VENT_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_WL,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_WL,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_WL,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_WL};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_WL};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_HDCC,
                UiResourceConstants.LOW_INDICATOR_VENT_HDCC,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_HDCC,
                UiResourceConstants.HIGH_INDICATOR_VENT_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_HDCC,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_HDCC,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_HDCC,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_HDCC};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_HDCC};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_DS,
                UiResourceConstants.LOW_INDICATOR_VENT_DS,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_DS,
                UiResourceConstants.HIGH_INDICATOR_VENT_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DS,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DS,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DS,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DS};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_DS};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_DT,
                UiResourceConstants.LOW_INDICATOR_VENT_DT,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_DT,
                UiResourceConstants.HIGH_INDICATOR_VENT_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_DT,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_DT,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_DT,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_DT};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_DT};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get vented indicator String.
     */
    public String[] getVentedIndicatorStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_RU,
                UiResourceConstants.LOW_INDICATOR_VENT_RU,
                UiResourceConstants.MEDIUM_INDICATOR_VENT_RU,
                UiResourceConstants.HIGH_INDICATOR_VENT_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_VENT_RU,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_VENT_RU,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_VENT_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_VENT_RU,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_VENT_RU};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_VENT_RU};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getHeatedLeftSeatStringOnModelBased(Context context, int index,
                                                      int seatSide) throws OutOfRangeException {
        String disabledHeatedLeftSeatString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId",
                "getHeatedLeftSeatStringOnModelBased level: " + maxLevel + ",index: " + index);


        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mLeftDisabledHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfRu(context, maxLevel);
                } else {
                    mLeftDisabledHeatedString = getDisabledHeatedLeftSeatStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatString = mLeftDisabledHeatedString;
        } else {
            if (mLeftHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mLeftHeatedString = getHeatedLeftSeatStringOfRu(context, maxLevel);
                } else {
                    mLeftHeatedString = getHeatedLeftSeatStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedLeftSeatString = mLeftHeatedString[validIndex];
        }
        return disabledHeatedLeftSeatString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_TORO_MCA_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_TORO_MCA_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_DRIVER_HEAT};
        }
        return leftHeatedString;

    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_BEV_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_BEV_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_BEV_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_RENEGADE_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_RENEGADE_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_COMPASS_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_COMPASS_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_COMPASS_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_DRIVER_HEAT};
        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_WL_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_WL_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_WL_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfPromaster(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_PROMASTER_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_PROMASTER_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_PROMASTER};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_HDCC_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_HDCC_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_HDCC_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_DS_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_DS_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_DS_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_DT_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_DT_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_DT_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String[] getHeatedLeftSeatStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] leftHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT,
                UiResourceConstants.LOW_RU_SEAT_DRIVER_HEAT,
                UiResourceConstants.MEDIUM_RU_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            leftHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_OFF_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_LOW_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_HIGH_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT,
                UiResourceConstants.HIGH_RU_SEAT_DRIVER_HEAT};
        } else {
            leftHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_DRIVER_HEAT};

        }
        return leftHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getHeatedRightSeatStringOnModelBased(Context context, int index,
                                                       int seatSide) throws OutOfRangeException {
        String disabledHeatedRightSeatString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId",
                "getHeatedRightSeatStringOnModelBased level: " + maxLevel + ",index: " + index);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mRightDisabledHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfRu(context, maxLevel);
                } else {
                    mRightDisabledHeatedString = getDisableHeatedRightSeatStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedRightSeatString = mRightDisabledHeatedString;
        } else {
            if (mRightHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfPromaster(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mRightHeatedString = getHeatedRightSeatStringOfRu(context, maxLevel);
                } else {
                    mRightHeatedString = getHeatedRightSeatStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedRightSeatString = mRightHeatedString[validIndex];
        }
        return disabledHeatedRightSeatString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_TORO_MCA_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_TORO_MCA_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_TORO_MCA,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_TORO_MCA_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_TORO_MCA_SEAT_PASSENGER_HEAT};
        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_BEV_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_BEV_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_BEV,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_BEV_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_BEV_SEAT_PASSENGER_HEAT};

        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_RENEGADE_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_RENEGADE_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RENEGADE,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_RENEGADE_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RENEGADE_SEAT_PASSENGER_HEAT};

        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_COMPASS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_COMPASS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_COMPASS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_COMPASS_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_COMPASS_SEAT_PASSENGER_HEAT};

        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_WL_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_WL_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_WL,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_WL_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_WL_SEAT_PASSENGER_HEAT};
        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfPromaster(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{

                UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_PROMASTER_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_PROMASTER_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_PROMASTER,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_PROMASTER};


        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_PROMASTER_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_PROMASTER_SEAT_PASSENGER_HEAT};

        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_HDCC_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_HDCC_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_HDCC,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_HDCC_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_HDCC_SEAT_PASSENGER_HEAT};
        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_DS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_DS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DS,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_DS_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DS_SEAT_PASSENGER_HEAT};
        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_DT_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_DT_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_DT,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_DT_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_DT_SEAT_PASSENGER_HEAT};
        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get right heated seat String.
     */
    private String[] getHeatedRightSeatStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] rightHeatedString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT,
                UiResourceConstants.LOW_RU_SEAT_PASSENGER_HEAT,
                UiResourceConstants.MEDIUM_RU_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            rightHeatedString = new String[]{
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_OFF_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_LOW_RU,
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_HIGH_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT,
                UiResourceConstants.HIGH_RU_SEAT_PASSENGER_HEAT, };

        } else {
            rightHeatedString = new String[]{
                UiResourceConstants.OFF_RU_SEAT_PASSENGER_HEAT};

        }
        return rightHeatedString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String getHeatedIndicatorString(Context context, int index, int seatSide) throws OutOfRangeException {
        String disabledHeatedIndicatorString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSeatLevel(seatSide);
        TraceLog.log(Log.WARN, "AssetResourceId", "getHeatedIndicatorString level: " + maxLevel + ",index: " + index);
        /*
         * Collecting the valid index.*/
        int validIndex = validSeatImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfRu(context, maxLevel);
                } else {
                    mDisabledIndicatorHeatedString = getDisableIndicatorHeatSeatStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedIndicatorString = mDisabledIndicatorHeatedString;
        } else {
            if (mIndicatorHeatedString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfRu(context, maxLevel);
                } else {
                    mIndicatorHeatedString = getHeatedIndicatorStringOfBev(context, maxLevel);
                }
            }
            disabledHeatedIndicatorString = mIndicatorHeatedString[validIndex];
        }
        return disabledHeatedIndicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated wheel indicator String. Indicator is same as Heated Seat.
     */
    public String getHeatedWheelIndicatorString(Context context, int index) throws OutOfRangeException {
        String heatedWheelIndicatorString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        TraceLog.log(Log.WARN, "AssetResourceId",
                "getHeatedWheelIndicatorString level: " + maxLevel + ",index: " + index);

        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledIndicatorHeatedWheelString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfRu(context, maxLevel);
                } else {
                    mDisabledIndicatorHeatedWheelString
                        = getDisableIndicatorHeatSeatStringOfBev(context, maxLevel);
                }
            }
            heatedWheelIndicatorString = mDisabledIndicatorHeatedWheelString;
        } else {
            if (mIndicatorHeatedWheelString == null) {
                if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfToroMca(context, maxLevel);
                } else if (ScreenConfig.getInstance().isBevVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfBev(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfRenegade(context, maxLevel);
                } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfCompass(context, maxLevel);
                } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfWl(context, maxLevel);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfHdcc(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfDs(context, maxLevel);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfDt(context, maxLevel);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfRu(context, maxLevel);
                } else {
                    mIndicatorHeatedWheelString = getHeatedIndicatorStringOfBev(context, maxLevel);
                }
            }
            heatedWheelIndicatorString = mIndicatorHeatedWheelString[validIndex];
        }
        return heatedWheelIndicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfToroMca(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.LOW_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.HIGH_INDICATOR_HEAT_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfBev(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_BEV,
                UiResourceConstants.LOW_INDICATOR_HEAT_BEV,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_BEV,
                UiResourceConstants.HIGH_INDICATOR_HEAT_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_BEV,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_BEV,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_BEV};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_BEV,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_BEV};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_BEV};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfRenegade(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.LOW_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.HIGH_INDICATOR_HEAT_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RENEGADE};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RENEGADE,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RENEGADE};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfCompass(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.LOW_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.HIGH_INDICATOR_HEAT_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_COMPASS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_COMPASS,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_COMPASS};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_TORO_MCA};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfHdcc(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_HDCC,
                UiResourceConstants.LOW_INDICATOR_HEAT_HDCC,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_HDCC,
                UiResourceConstants.HIGH_INDICATOR_HEAT_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_HDCC,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_HDCC,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_HDCC};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_HDCC,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_HDCC};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_HDCC};

        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfDs(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_DS,
                UiResourceConstants.LOW_INDICATOR_HEAT_DS,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_DS,
                UiResourceConstants.HIGH_INDICATOR_HEAT_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DS,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DS,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DS};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DS,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DS};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_DS};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfDt(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_DT,
                UiResourceConstants.LOW_INDICATOR_HEAT_DT,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_DT,
                UiResourceConstants.HIGH_INDICATOR_HEAT_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_DT,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_DT,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_DT};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_DT,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_DT};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_DT};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfRu(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_RU,
                UiResourceConstants.LOW_INDICATOR_HEAT_RU,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_RU,
                UiResourceConstants.HIGH_INDICATOR_HEAT_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_RU,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_RU,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_RU};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_RU,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_RU};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_RU};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get heated indicator String.
     */
    public String[] getHeatedIndicatorStringOfWl(Context context, int maxLevel) {
        printContext(context);
        String[] indicatorString;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_WL,
                UiResourceConstants.LOW_INDICATOR_HEAT_WL,
                UiResourceConstants.MEDIUM_INDICATOR_HEAT_WL,
                UiResourceConstants.HIGH_INDICATOR_HEAT_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_TWO_INDICATOR_HEAT_WL,
                UiResourceConstants.LOW_LEVEL_TWO_INDICATOR_HEAT_WL,
                UiResourceConstants.HIGH_LEVEL_TWO_INDICATOR_HEAT_WL};

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            indicatorString = new String[]{
                UiResourceConstants.OFF_LEVEL_ONE_INDICATOR_HEAT_WL,
                UiResourceConstants.ON_LEVEL_ONE_INDICATOR_HEAT_WL};
        } else {
            indicatorString = new String[]{
                UiResourceConstants.OFF_INDICATOR_HEAT_WL};
        }
        return indicatorString;
    }

    /**
     * @return Strings.
     * @breif Get right heated wheal String.
     */
    public String getOtherHeatedWheelBitmapOnModelBased(Context context, int index) throws OutOfRangeException {
        String disabledHeatedWheelString;
        int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
        TraceLog.log(Log.WARN, "AssetResourceId",
                "getOtherHeatedWheelBitmapOnModelBased level: " + maxLevel + ",index: " + index);

        /*
         * Collecting the valid index.*/
        int validIndex = validSteeringImageStatus(index, maxLevel);
        if (validIndex != ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS
            && (validIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE || validIndex > maxLevel)) {
            throw new OutOfRangeException(WRONG_RIGHT_VENTED_INDEX_VALUE + validIndex);
        }

        int seatPosition = ComfortSeatServiceManager.getInstance().getSeatDriverSide();

        if (index == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            if (mDisabledHeatedWhealString == null) {
                mDisabledHeatedWhealString = getDisabledHeatedWheelStringOnModelBased(context, seatPosition);
            }
            disabledHeatedWheelString = mDisabledHeatedWhealString;
        } else {
            if (ScreenConfig.getInstance().isToroMcaVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA,
                            UiResourceConstants.LOW_STEERING_WHEEL_TORO_MCA,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_TORO_MCA,
                            UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA,
                            UiResourceConstants.HIGH_STEERING_WHEEL_TORO_MCA};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_TORO_MCA};
                    }
                }
            } else if (ScreenConfig.getInstance().isBevVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV,
                            UiResourceConstants.LOW_STEERING_WHEEL_BEV,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV,
                            UiResourceConstants.HIGH_STEERING_WHEEL_BEV};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV,
                            UiResourceConstants.HIGH_STEERING_WHEEL_BEV};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV};
                    }
                }
            } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE,
                            UiResourceConstants.LOW_STEERING_WHEEL_RENEGADE,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_RENEGADE,
                            UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE,
                            UiResourceConstants.HIGH_STEERING_WHEEL_RENEGADE};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RENEGADE};

                    }
                }
            } else if (ScreenConfig.getInstance().isCompassVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_COMPASS,
                            UiResourceConstants.LOW_STEERING_WHEEL_COMPASS,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_COMPASS,
                            UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_COMPASS,
                            UiResourceConstants.HIGH_STEERING_WHEEL_COMPASS};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_COMPASS};

                    }
                }
            } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_WL,
                            UiResourceConstants.LOW_STEERING_WHEEL_WL,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_WL,
                            UiResourceConstants.HIGH_STEERING_WHEEL_WL};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_WL,
                            UiResourceConstants.HIGH_STEERING_WHEEL_WL};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_WL};
                    }
                }
            } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_HDCC,
                            UiResourceConstants.LOW_STEERING_WHEEL_HDCC,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_HDCC,
                            UiResourceConstants.HIGH_STEERING_WHEEL_HDCC};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_HDCC,
                            UiResourceConstants.HIGH_STEERING_WHEEL_HDCC};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_HDCC};
                    }
                }
            } else if (ScreenConfig.getInstance().isDsVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DS,
                            UiResourceConstants.LOW_STEERING_WHEEL_DS,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_DS,
                            UiResourceConstants.HIGH_STEERING_WHEEL_DS};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DS,
                            UiResourceConstants.HIGH_STEERING_WHEEL_DS};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DS};
                    }
                }
            } else if (ScreenConfig.getInstance().isDtVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DT,
                            UiResourceConstants.LOW_STEERING_WHEEL_DT,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_DT,
                            UiResourceConstants.HIGH_STEERING_WHEEL_DT};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DT,
                            UiResourceConstants.HIGH_STEERING_WHEEL_DT};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_DT};
                    }
                }
            } else if (ScreenConfig.getInstance().isRuVehicle()) {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RU,
                            UiResourceConstants.LOW_STEERING_WHEEL_RU,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_RU,
                            UiResourceConstants.HIGH_STEERING_WHEEL_RU};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RU,
                            UiResourceConstants.HIGH_STEERING_WHEEL_RU};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_RU};
                    }
                }
            } else {
                if (mHeatedWhealString == null) {
                    if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV,
                            UiResourceConstants.LOW_STEERING_WHEEL_BEV,
                            UiResourceConstants.MEDIUM_STEERING_WHEEL_BEV,
                            UiResourceConstants.HIGH_STEERING_WHEEL_BEV};

                    } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV,
                            UiResourceConstants.HIGH_STEERING_WHEEL_BEV};
                    } else {
                        mHeatedWhealString = new String[]{
                            UiResourceConstants.OFF_STEERING_WHEEL_BEV};
                    }
                }
            }

            disabledHeatedWheelString = mHeatedWhealString[validIndex];

        }
        return disabledHeatedWheelString;
    }


    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    private String getDisabledHeatedLeftSeatStringOfToroMca(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfBev(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfRenegade(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RENEGADE;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfCompass(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_COMPASS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfWl(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_WL;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfPromaster(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_PROMASTER;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfHdcc(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_HDCC;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfDs(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_DS_SEAT_DRIVER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfDt(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_DT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_DT_SEAT_DRIVER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get left heated seat String.
     */
    public String getDisabledHeatedLeftSeatStringOfRu(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_HEAT_DISABLED_RU;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_RU_SEAT_DRIVER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfToroMca(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfBev(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfRenegade(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RENEGADE;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfCompass(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_COMPASS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfWl(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_WL;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_HEAT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfPromaster(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_PROMASTER;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfHdcc(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_HDCC;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfDs(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfDt(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_DT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   current level
     * @return Strings.
     * @breif Get right heated seat String.
     */
    public String getDisableHeatedRightSeatStringOfRu(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_HEAT_DISABLED_RU;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT;
        } else {
            mString = UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_HEAT;

        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context current context
     * @param level   current level
     * @return Strings.
     */
    public String getDisableVentedLeftSeatStringOfToroMca(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_TORO_MCA;
        } else {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context current context
     * @param level   current level
     * @return Strings.
     */
    public String getDisableVentedLeftSeatStringOfBev(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_BEV;
        } else {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context current context
     * @param level   current level
     * @return Strings.
     */
    public String getDisableVentedLeftSeatStringOfRenegade(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_RENEGADE;
        } else {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_DRIVER_VENT;


        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context current context
     * @param level   current level
     * @return Strings.
     */
    public String getDisableVentedLeftSeatStringOfCompass(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_COMPASS;
        } else {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_DRIVER_VENT;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context current context
     * @param level   current level
     * @return Strings.
     */
    public String getDisableVentedLeftSeatStringOfWl(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_WL_SEAT_DRIVER_VENT;
        }
        return mString;
    }

    /**
     * @param context current context
     * @param level   current level
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String getDisableVentedLeftSeatStringOfPromaster(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_PROMASTER;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @param context current context
     * @param level   current level
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String getDisableVentedLeftSeatStringOfHdcc(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_HDCC;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @param context current context
     * @param level   current level
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String getDisableVentedLeftSeatStringOfDs(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_DS_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @param context current context
     * @param level   current level
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String getDisableVentedLeftSeatStringOfDt(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_DT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_DT_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @param context current context
     * @param level   current level
     * @return Strings.
     * @breif Get left vented seat String.
     */
    public String getDisableVentedLeftSeatStringOfRu(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_DRIVER_VENT_DISABLED_RU;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_DRIVER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_RU_SEAT_DRIVER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfToroMca(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_TORO_MCA;
        } else {
            mString = UiResourceConstants.DISABLED_TORO_MCA_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfBev(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_BEV;
        } else {
            mString = UiResourceConstants.DISABLED_BEV_SEAT_PASSENGER_VENT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfRenegade(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RENEGADE;
        } else {
            mString = UiResourceConstants.DISABLED_RENEGADE_SEAT_PASSENGER_VENT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfCompass(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_COMPASS;
        } else {
            mString = UiResourceConstants.DISABLED_COMPASS_SEAT_PASSENGER_VENT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfWl(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_WL_SEAT_PASSENGER_VENT;
        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfPromaster(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString =
                UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_PROMASTER;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_PROMASTER_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfHdcc(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_HDCC;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_HDCC_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfDs(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_DS_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfDt(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_DT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_DT_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context : current context
     * @param level   : current level
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisableVentedRightSeatStringOfRu(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.TWO_LEVEL_SEAT_PASSENGER_VENT_DISABLED_RU;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.SINGLE_LEVEL_SEAT_PASSENGER_VENT_DISABLED_WL;
        } else {
            mString = UiResourceConstants.DISABLED_RU_SEAT_PASSENGER_VENT;

        }
        return mString;
    }

    /**
     * @param context      : current context
     * @param seatPosition : current seatPosition
     * @return Strings.
     * @breif Get right vented seat String.
     */
    public String getDisabledHeatedWheelStringOnModelBased(Context context, int seatPosition) {
        printContext(context);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "seatPosition " + seatPosition);
        if (ScreenConfig.getInstance().isToroMcaVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_TORO_MCA;

        } else if (ScreenConfig.getInstance().isBevVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_BEV;

        } else if (ScreenConfig.getInstance().isRenegadeVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_RENEGADE;

        } else if (ScreenConfig.getInstance().isCompassVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_COMPASS;

        } else if (ScreenConfig.getInstance().isGChreokeeVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_WL;

        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_HDCC;
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_DT;
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_DS;
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            mDisabledHeatedWhealString = UiResourceConstants.DISABLED_STEERING_WHEEL_RU;
        } else {
            mDisabledHeatedWhealString =
                UiResourceConstants.DISABLED_STEERING_WHEEL_BEV;
        }
        return mDisabledHeatedWhealString;
    }

    /**
     * @breif Get the indicator Strings for ToroMca vehicle
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfToroMcaVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_TORO_MCA;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_TORO_MCA;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_TORO_MCA;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfBevVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_BEV;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_BEV;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_BEV;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfRenegadeVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_RENEGADE;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RENEGADE;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RENEGADE;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfCompassVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_COMPASS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_COMPASS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_COMPASS;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfWlVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_WL;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_WL;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_WL;
        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfHdccVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_HDCC;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_HDCC;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_HDCC;


        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfDtVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_DT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DT;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DT;


        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfDsVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_DS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_DS;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_DS;


        }
        return mString;
    }

    /**
     * @breif Get left vented seat String.
     * @param context : Current Context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisabledStringOfRuVehicle(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_VENT_RU;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_VENT_RU;

        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU;
        } else {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_VENT_RU;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfToroMca(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_TORO_MCA;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_TORO_MCA;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_TORO_MCA;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfBev(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_BEV;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_BEV;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_BEV;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    public String getDisableIndicatorHeatSeatStringOfRenegade(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RENEGADE;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RENEGADE;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_RENEGADE;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfCompass(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_COMPASS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_COMPASS;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_COMPASS;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfWl(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_WL;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_WL;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_WL;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_WL;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfHdcc(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_HDCC;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_HDCC;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_HDCC;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_HDCC;

        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfDt(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_DT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DT;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DT;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_DT;

        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfDs(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_DS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_DS;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_DS;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_DS;
        }
        return mString;
    }

    /**
     * @breif Get the heated seat indicator disabled String
     * @param context : Current context
     * @param level   : Current level
     * @return Strings.
     */
    private String getDisableIndicatorHeatSeatStringOfRu(Context context, int level) {
        printContext(context);
        String mString;
        if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_RU;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            mString = UiResourceConstants.DISABLED_LEVEL_TWO_INDICATOR_HEAT_RU;
        } else if (level == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            mString = UiResourceConstants.DISABLED_LEVEL_ONE_INDICATOR_HEAT_RU;
        } else {
            mString = UiResourceConstants.DISABLED_INDICATOR_HEAT_RU;

        }
        return mString;
    }

    /**
     * @param context : Current context
     * @breif method to print context
     */
    private void printContext(Context context) {
        if (context != null) {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Context " + context.toString());
        }
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status : current status.
     * @param maxLevel : Current max level for the button.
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
     * @param status : current status.
     * @param maxLevel : Current max level for the button.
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
}