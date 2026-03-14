/**
 * @file       ScreenConfig.java
 * @brief      ScreenConfig class provides all functionality related to ComfortSeatService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the screen config an vehicle model details.
 */
public class ScreenConfig {

    /**
     * Class constant.
     */
    private static final ScreenConfig SCREEN_CONFIG = new ScreenConfig();

    /**
     * Instance of the vehicle.
     */
    private int mScreenSize;

    /**
     * Instance of the vehicle.
     */
    private int mVehicleModel;

    /**
     * Instance of MenuBarSupport
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * @breif Default constructor.
     */
    private ScreenConfig() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @breif Single tone class
     * @return
     */
    public static ScreenConfig getInstance() {
        return SCREEN_CONFIG;
    }

    /**
     * @brief Method to set the vehicle screen sze
     * @return current screen size.
     */
    public int getScreenSize() {
        return mScreenSize;
    }


    /**
     * @brief Method to set the vehicle screen sze
     */
    public void setScreenSize(int mScreenSize) {
        this.mScreenSize = mScreenSize;
    }


    /**
     * @brief Method to set the vehicle screen sze
     */
    public void setVehicleModel(int mVehicleModel) {
        this.mVehicleModel = mVehicleModel;
    }

    /**
     * Constants for Vehicle Model.
     */
    public int getVehicleModel() {
        return this.mVehicleModel;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isToroVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.TORO;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isStradaVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.STRADA;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isBevVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.BEV;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isGChreokeeVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.G_CHEROKEE;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isCompassVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.COMPASS;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isToroMcaVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.TORO_MCA;
    }

    /**
     * Constants for Vehicle Model.
     */
    public boolean isRenegadeVehicle() {
        return mVehicleModel == HvacServiceInterfaceConstants.VehicleModel.RENEGADE;
    }

    /**
     * Constants for Promaster Vehicle Model.
     */
    public boolean isPromasterVehicle() {
        return mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.PROMASTER;
    }

    /**
     * Constants for HDCC Vehicle Model.
     */
    public boolean isHdccVehicle() {
        return mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.HDCC;
    }

    /**
     * Constants for DT Vehicle Model.
     */
    public boolean isDtVehicle() {
        return mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.DT;
    }

    /**
     * Constants for DS Vehicle Model.
     */
    public boolean isDsVehicle() {
        return mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.DS;
    }

    /**
     * Constants for RU Vehicle Model.
     */
    public boolean isRuVehicle() {
        return mVehicleModel == ComfortSeatInterfaceConstants.VehicleModel.RU;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isSevenInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.SEVEN_INCH;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isEightInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.EIGHT_INCH;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isNineInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.NINE_INCH;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isTenInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.TEN_INCH;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isTenPointTwoFiveInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isEightPointFourInch() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR;
    }

    /**
     * Constants for Vehicle size.
     */
    public boolean isTenPointOneInchP() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief Method to check screen size is equal to 10.1 L
     * @return boolean : status
     */
    public boolean isTenPointOneInchL() {
        return mScreenSize ==  CommonControlConstants.ScreenSize.TEN_POINT_ONE;
    }

    /**
     * Constants for Back Hard Key
     */
    public boolean isBackHkAllowed() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return isDsVehicle() && isEightPointFourInch();
    }

    /**
     * @brief Method to set Menu Bar Instance
     * @param  menuBarInstance : Menu bar instance
     */
    public void setMenuBarInstance(MenuBarSupport menuBarInstance) {
        mMenuBarSupport = menuBarInstance;
    }

    /**
     * @breif Method to check the rear tabe is available.
     * @return Available or not.
     */
    public boolean isSeatTabAvailable() {
        boolean isAlternate = isAlternateTriModeAvailable();
        boolean isTenPointTwoFive = isTenPointTwoFiveInch();
        boolean seatTabStatus;
        if (isAlternate) {
            seatTabStatus = !isTenPointTwoFive;
        } else {
            boolean isTriMode = isTriModeAvailable();
            boolean airFlowMode = isAirflowModeAvailable();
            seatTabStatus = !isTriMode && airFlowMode && !isTenPointTwoFive;
        }
        TraceLog.log(ClimatePopUpConstant.TAG, "Service-Flag status"
                + isAlternate + " : " + seatTabStatus);
        return seatTabStatus;
    }

    /**
     * @breif Method to check the
     * @return Tri mode available
     */
    private boolean isTriModeAvailable() {
        return FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
    }

    /**
     * @breif Method to check the
     * @return Alternate tri mode available
     */
    private boolean isAlternateTriModeAvailable() {
        return FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants
                        .FeatureKind.FEATURE_ALTERNATE_TRI_MODE);
    }

    /**
     * @breif Method to check the
     * @return Airflow mode available
     */
    private boolean isAirflowModeAvailable() {
        return FeatureSetServiceManager.getInstance()
                .isHvacFeatureAvailable(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
    }

    /**
     * @brief Method to get Comfort Icon position
     * @return int : Comfort Icon position
     */
    public int getComfortIconPosition() {
        int position = VehicleServiceConstants.DEFAULT_INT_VALUE;
        if (mMenuBarSupport != null) {
            TraceLog.log(Log.WARN, "MENU_POS", "mMenuBarSupport is not null");
            try {
                String value = mMenuBarSupport.getItemPosition(MenuBarSupport.ITEM_COMFORT);
                TraceLog.log(Log.WARN, "MENU_POS", "getItemPosition " + value);
                mLoggerInstance.info(HvacServiceLogId.HVAC_COMFORT_POSITION_MENU_BAR_DATA, value);
                String[] details = value.split(VehicleServiceConstants.FORWARD_SLASH);
                position = Integer.parseInt(details[VehicleServiceConstants.DEFAULT_INT_VALUE]);
            } catch (NumberFormatException exception) {
                TraceLog.exceptionLog("Number format Exception in getComfort Icon position: ", exception);
                mLoggerInstance.info(HvacServiceLogId.HVAC_COMFORT_POSITION_NF_EXCEPTION,
                        exception.toString());
            } catch (ArrayIndexOutOfBoundsException exception) {
                TraceLog.exceptionLog("array index out of bound Exception in "
                        + "getComfort Icon position index : ", exception);
                mLoggerInstance.info(HvacServiceLogId.HVAC_COMFORT_POSITION_AI_EXCEPTION,
                        exception.toString());
            }
        } else {
            TraceLog.log(Log.WARN, "MENU_POS", "mMenuBarSupport is null");
        }
        return position;
    }

    /**
     * @brief Method to get Nav bar Item count
     * @return int :  Nav bar Item count
     */
    public int getNavBarItemsCount() {
        int count = VehicleServiceConstants.DEFAULT_INT_VALUE;
        if (mMenuBarSupport != null) {
            TraceLog.log(Log.WARN, "MENU_POS", "mMenuBarSupport is not null");
            try {
                String value = mMenuBarSupport.getItemPosition(MenuBarSupport.ITEM_COMFORT);
                mLoggerInstance.info(HvacServiceLogId.HVAC_NAV_ITEM_COUNT_MENU_BAR_DATA, value);
                String[] details = value.split(VehicleServiceConstants.FORWARD_SLASH);
                count = Integer.parseInt(details[VehicleServiceConstants
                        .DEFAULT_SETTING_VALUE_INDEX_SECOND]);
                TraceLog.log(Log.WARN, "MENU_POS", "getItemCount " + count);
            } catch (NumberFormatException exception) {
                TraceLog.exceptionLog("Number format exception occured: ", exception);
                mLoggerInstance.info(HvacServiceLogId.HVAC_NAV_ITEM_COUNT_NF_EXCEPTION,
                        exception.toString());
            } catch (ArrayIndexOutOfBoundsException exception) {
                TraceLog.exceptionLog("array index of bounc occured : ",
                        exception);
                mLoggerInstance.info(HvacServiceLogId.HVAC_NAV_ITEM_COUNT_AI_EXCEPTION,
                        exception.toString());
            }
        } else {
            TraceLog.log(Log.WARN, "MENU_POS", "mMenuBarSupport is null");
        }
        return count;
    }

    /**
     * @brief Method check weather menu bar is bottom bar or not.
     * @return
     */
    public boolean isBottomMenuBar() {
        return CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR == mScreenSize
                || CommonControlConstants.ScreenSize.TEN_POINT_ONE_P == mScreenSize
                || CommonControlConstants.ScreenSize.TEN_POINT_ONE == mScreenSize;
    }
}
