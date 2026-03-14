/**
 * @file      PopupConfiguration.java
 * @brief     This is parent class for the all climate related popup.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.util.Log;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.NavBlowerMeterPos;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @breif Method to update the pop up details.
 */
public abstract class PopupConfiguration {

    /**
     * Instance of the LogUtil.
     */
    public static final LogUtility LOG_UTILITY = LogUtility.getLogUtilityInstance(
            LogUtility.VF_SRV_FUNCTION_ID);

    /**
     * Display time showing in 3 sec.
     */
    public static final int NAV_DEFAULT_DISPLAY_TIME = 3;

    /**
     * Display time showing in 5 sec.
     */
    public static final int STATUS_BRA_DEFAULT_DISPLAY_TIME = 5;

    /**
     * PopUp default priority.
     */
    public static final int POP_UP_DEFAULT_PRIORITY = 3;

    /**
     * Popup display position.
     */
    private Point mDisplayPosition;

    /**
     * Instance for the Pop up type.
     */
    private int mPopUpType;

    /**
     * Instance for the Pop up display type.
     */
    private int mPopupDisplayType;

    /**
     * Instance for the Pop up id
     */
    private int mPopupId;

    /**
     * Instance of ScreenConfig.
     */
    private ScreenConfig mScreenConfig = ScreenConfig.getInstance();

    /**
     * @param context Current context.
     * @param type    Popup type.
     * @brief Default constructor of the pop up details and type
     */
    PopupConfiguration(Context context, int dspType, int type, int popupId) {
        this.mPopUpType = type;
        this.mPopupDisplayType = dspType;
        this.mPopupId = popupId;
        if (dspType == PopupDisplayType.NAV_POPUP) {
            if (type == PopupType.NAV_BAR_BLOWER_POPUP) {
                createNavSpeedPosition(screenSize(context), context);
            } else {
                if ((type == PopupType.NAV_BAR_BLOWER_MODE_POPUP && mScreenConfig.isBottomMenuBar())
                       || ((type == PopupType.NAV_BAR_OFF_POPUP  || type == PopupType.NAV_BAR_AUTO_POPUP)
                        && mScreenConfig.isTenPointOneInchP())) {
                    createNavModeDisplayPosition(context);
                } else {
                    createNavDisplayPosition(context);
                }
            }
        } else {
            createStatusBarDisplayPosition(context);
        }
    }

    /**
     * @brief Method to get popup display type
     * @return display type
     */
    public int getPopupDisplayType() {
        return mPopupDisplayType;
    }

    /**
     * @brief Method to get popup display type
     * @return display type
     */
    public int getPopupId() {
        return mPopupId;
    }

    /**
     * Method to set popup display type
     * @param popupDisplayType : Popup display type
     */
    public void setPopupDisplayType(int popupDisplayType) {
        mPopupDisplayType = popupDisplayType;
    }

    /**
     * @return Type.
     * @brief Method to get the pop type.
     */
    public int getPopUpType() {
        return mPopUpType;
    }

    /**
     * @param type value change type.
     * @return supported value.
     * @brief Method to get the supported type of the PopUp
     */
    public abstract boolean isSupportedValueType(int type);

    /**
     * @return ExtPopupReqInfo details.
     * @breif Method to get the request info.
     */
    public abstract ExtPopupReqInfo getReqInfo();

    /**
     * @return Action intent list.
     * @breif Method to get the intent list.
     */
    public abstract List<Intent> getIntentList();

    /**
     * @param context Current context.
     * @return Screen size.
     * @breif Method to collect the screen size.
     */
    private int screenSize(Context context) {
        return ScreenResolution.getInstance(context.getApplicationContext()).getScreenSize();
    }

    /**
     * @param context Current screen size.
     * @breif Method to create the pop up display position.
     * @apiNote This position need to calculated dynamically so, Screen size calculation is
     *           required.
     */
    private void createNavDisplayPosition(Context context) {
        TraceLog.entryLog();
        int x;
        int y = 0;
        int marginValue;
        TraceLog.log(Log.WARN, "MENU_POS", "Items Count " + mScreenConfig.getNavBarItemsCount());
        TraceLog.log(Log.WARN, "MENU_POS", "Icon Position " + mScreenConfig.getComfortIconPosition());
        LOG_UTILITY.info(HvacServiceLogId.HVAC_SCREEN_SIZE, mScreenConfig.isEightPointFourInch());
        LOG_UTILITY.info(HvacServiceLogId.HVAC_COMFORT_POSITION, mScreenConfig.getComfortIconPosition());
        LOG_UTILITY.info(HvacServiceLogId.HVAC_NAV_ITEM_COUNT, mScreenConfig.getNavBarItemsCount());

        if (mScreenConfig.isSevenInch() || mScreenConfig.isTenPointTwoFiveInch()) {
            x = context.getResources().getInteger(R.integer.menu_popup_x_position);

            if (mScreenConfig.getNavBarItemsCount()
                    == VehicleServiceConstants.NavBarItemCount.SIX) {
                switch (mScreenConfig.getComfortIconPosition()) {
                    case VehicleServiceConstants.NavBarItemCount.ONE:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_1);
                        break;
                    case VehicleServiceConstants.NavBarItemCount.TWO:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_2);
                        break;
                    case VehicleServiceConstants.NavBarItemCount.THREE:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_3);
                        break;
                    case VehicleServiceConstants.NavBarItemCount.FOUR:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_4);
                        break;
                    case VehicleServiceConstants.NavBarItemCount.FIVE:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_5);
                        break;
                    case VehicleServiceConstants.NavBarItemCount.SIX:
                        marginValue = context.getResources().getInteger(R.integer.menu_popup_y_position_6_6);
                        break;
                    default:
                        marginValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                        break;
                }
                y = marginValue;
            }
        } else  {
            x = context.getResources().getInteger(R.integer.menu_popup_x_position);
            y = context.getResources().getInteger(R.integer.menu_popup_y_position);

        }
        TraceLog.log(Log.WARN, "MENU_POS", "X: " + x + ", Y: " + y);
        setDisplayPosition(new Point(x, y));
        TraceLog.exitLog();

    }

    /**
     * @param context Current screen size.
     * @breif Method to create the pop up display position.
     * @apiNote This position need to calculated dynamically so, Screen size calculation is
     *           required.
     */
    private void createNavModeDisplayPosition(Context context) {
        TraceLog.entryLog();
        int x = 0;
        int y = context.getResources().getInteger(R.integer.menu_mode_popup_y_position);
        int marginValue;

        if (mScreenConfig.getNavBarItemsCount()
                == VehicleServiceConstants.NavBarItemCount.SIX) {
            switch (mScreenConfig.getComfortIconPosition()) {
                case VehicleServiceConstants.NavBarItemCount.ONE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_1);
                    break;
                case VehicleServiceConstants.NavBarItemCount.TWO:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_2);
                    break;
                case VehicleServiceConstants.NavBarItemCount.THREE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_3);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FOUR:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_4);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FIVE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_5);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SIX:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_6_6);
                    break;
                default:
                    marginValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                    break;
            }
            x = marginValue;

        } else if (mScreenConfig.getNavBarItemsCount()
                == VehicleServiceConstants.NavBarItemCount.SEVEN) {
            switch (mScreenConfig.getComfortIconPosition()) {
                case VehicleServiceConstants.NavBarItemCount.ONE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_1);
                    break;
                case VehicleServiceConstants.NavBarItemCount.TWO:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_2);
                    break;
                case VehicleServiceConstants.NavBarItemCount.THREE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_3);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FOUR:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_4);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FIVE:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_5);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SIX:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_6);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SEVEN:
                    marginValue = context.getResources().getInteger(R.integer.menu_mode_popup_x_position_7_7);
                    break;
                default:
                    marginValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                    break;
            }
            x = marginValue;
        } else {
            x = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
        }

        TraceLog.log(Log.WARN, "MENU_POS", "Nav Mode - X: " + x + ", Y: " + y);
        setDisplayPosition(new Point(x, y));
        TraceLog.exitLog();
    }

    /**
     * @param size Current screen size.
     * @breif Method to create the pop up display position.
     * @apiNote This position need to be calculated dynamically so, Screen size calculation is
     *           required.Don't remove this size calculation.
     */
    private void createNavSpeedPosition(int size, Context context) {
        switch (size) {
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                createNavDisplayPosition(context);
                break;
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                setDisplayPosition(new Point(NavBlowerMeterPos.X_TEN_POINT_ONE,
                        NavBlowerMeterPos.Y_TEN_POINT_ONE));
                break;

            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                setDisplayPosition(new Point(NavBlowerMeterPos.X_TEN_POINT_FIVE,
                        NavBlowerMeterPos.Y_TEN_POINT_FIVE));
                TraceLog.log(Log.WARN, "MENU_POS", "mDisplayPosition: " + mDisplayPosition);
                break;

            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                mDisplayPosition = new Point(NavBlowerMeterPos.X_TEN_POINT_ONE_P,
                        NavBlowerMeterPos.Y_TEN_POINT_ONE_P);
                break;

            default:
                setDisplayPosition(new Point(NavBlowerMeterPos.X,
                        NavBlowerMeterPos.Y + ClimatePopUpConstant.Position.TWO));
                TraceLog.log(Log.WARN, "MENU_POS", "mDisplayPosition 7: " + mDisplayPosition);
                break;
        }
    }

    /**
     * @brief Method to update status bar position.
     */
    private void createStatusBarDisplayPosition(Context context) {
        TraceLog.entryLog();
        int x = context.getResources().getInteger(R.integer.status_popup_x_position);
        int y = context.getResources().getInteger(R.integer.status_popup_y_position);
        setDisplayPosition(new Point(x, y));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to getting display position.
     * @return mDisplayPosition : display position
     */
    public Point getDisplayPosition() {
        return mDisplayPosition;
    }

    /**
     * @brief Method to getting display position.
     * @return mDisplayPosition : display position
     */
    public int getPopUpWidth() {
        return ViewGroup.LayoutParams.WRAP_CONTENT;
    }

    /**
     * @brief Method to getting display position.
     * @return mDisplayPosition : display position
     */
    public int getPopUpHeight() {
        return ViewGroup.LayoutParams.WRAP_CONTENT;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    public int[] getButtonsInfo() {
        return new int[0];
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    public int[] getSeekbarInfo() {
        return new int[0];
    }

    /**
     * @brief Method to setting display position.
     * @param point : display point
     */
    public void setDisplayPosition(Point point) {
        mDisplayPosition = point;
    }
}
