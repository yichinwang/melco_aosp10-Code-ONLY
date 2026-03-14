/**
 * @file ComfortMenuBarSupport.java
 * @brief ComfortMenuBarSupport class for handling dynamic updation of comfort icon in menu bar.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Swarna E M
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.menubar;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.IClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class ComfortMenuBarSupport implements MenuBarSupport.OnInitializedListener {

    /**
     * Instance of ComfortMenuBarSupport.
     */
    private static ComfortMenuBarSupport sInstance;

    /**
     * Flag to update menubar.
     */
    public boolean mUpdateMenuBar;

    /**
     * Member variable holds list of mapping data
     * between property name and corresponding property
     * value of Climate Features.
     */
    private final HvacCache mHvacCache = HvacCache.getInstance();

    /**
     * Instance of MenuBarSupport.
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * @breif Instance of the climate util.
     */
    private IClimatePopupUtil mClimatePopupUtil;

    /**
     * @breif Instance of context.
     */
    private Context mContext;

    /**
     * @breif Variable to hold initial value of previous mode status.
     */
    private int mPreviousModeStatus = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * @breif Variable to hold initial value of previous speed status.
     */
    private int mPreviousSpeedStatus = HvacServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Instance of last changed mode.
     */
    private Boolean mAppVisibility = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;

    /**
     * Instance of last changed mode.
     */
    private Boolean mBlowerSpeedAutoMode = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;

    /**
     * Instance of last changed mode.
     */
    private Boolean mAirFlowAutoMode = VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * @breif Default constructor.
     */
    private ComfortMenuBarSupport() {
        TraceLog.entryLog();
        mClimatePopupUtil = ClimatePopupUtil.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the instance of ComfortMenuBarSupport.
     * @return sInstance : ComfortMenuBarSupport instance.
     */
    public static ComfortMenuBarSupport getInstance() {
        TraceLog.entryLog();
        synchronized (ComfortMenuBarSupport.class) {
            if (sInstance == null) {
                sInstance = new ComfortMenuBarSupport();
            }
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to set activity instance.
     * @param context : context instance
     */
    public void setContext(Context context) {
        TraceLog.entryLog();
        mContext = context;
        MenuBarSupport.init(mContext);
        MenuBarSupport.getInstance(this);
        TraceLog.exitLog();
    }

    /**
     * @breif Menu bar initialization.
     * @param menuBarSupport Instance object.
     */
    @Override
    public void onReady(MenuBarSupport menuBarSupport) {
        mMenuBarSupport = menuBarSupport;
        if (menuBarSupport != null) {
            TraceLog.log(Log.WARN, "MENU_BAR", " mMenuBarSupport : is not null ");
        } else {
            TraceLog.log(Log.WARN, "MENU_BAR", " mMenuBarSupport : is null ");
        }
        if (mUpdateMenuBar) {
            updateResources();
        }
    }

    /**
     * @breif Climate visibility changed..
     */
    public void onAppVisibilityChanged(boolean isVisible) {
        mAppVisibility = isVisible;
        updateResources();
    }

    /**
     * @breif To update the resources.
     */
    public void updateResources() {
        if (mContext == null) {
            return;
        }

        int status = getCurrentPowerStatus();
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
            mAirFlowAutoMode = true;
            mBlowerSpeedAutoMode = true;
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
            mAirFlowAutoMode = false;
            mBlowerSpeedAutoMode = true;
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
            mAirFlowAutoMode = true;
            mBlowerSpeedAutoMode = false;
        } else {
            mAirFlowAutoMode = false;
            mBlowerSpeedAutoMode = false;
        }

        try {
            if (mContext != null) {
                Bitmap modResource;
                Bitmap speedResource;
                if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
                    || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
                    modResource = getClimateOffMenuIcon();
                    speedResource = null;
                } else {
                    modResource = getModeResourceId(getCurrentBlowerMode());
                    speedResource = getBlowerSpeedResourceId(getCurrentBlowerSpeed());
                }
                updateMenBar(modResource, speedResource);
                mLoggerInstance.info(HvacServiceLogId.HVAC_UPDATE_RESOURCE,
                        " updateResources " + modResource + speedResource);
            }
        } catch (ImageNotFoundError error) {
            TraceLog.log(Log.INFO, "MENU_BAR", "mMenuBarSupport is null");
            //TraceLog.exceptionLog(VehicleServiceConstants.TAG,error);
        }
    }

    /**
     * @brief Method to update blower mode.
     */
    public void onAirflowModeChanged(int mode) throws ImageNotFoundError {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "MENU_BAR", "onAirflowModeChanged " + mode);
        mAirFlowAutoMode = false;
        if (mContext == null) {
            return;
        }

        if (getCurrentPowerStatus() != HvacServiceInterfaceConstants.PowerStatus.OFF) {
            Bitmap modResource = getModeResourceId(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
            Bitmap speedResource = getBlowerSpeedResourceId(getCurrentBlowerSpeed());
            updateMenBar(modResource, speedResource);
            mLoggerInstance.info(HvacServiceLogId.ON_AIRFLOW_MODE_CHANGED,
                    " OnAirflowModeChanged " + modResource + speedResource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update tri mode.
     */
    public void onTriModeChanged(int mode) throws ImageNotFoundError {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "MENU_BAR", "onTriModeChanged " + mode);
        mAirFlowAutoMode = false;
        if (mContext == null) {
            return;
        }

        if (getCurrentPowerStatus() != HvacServiceInterfaceConstants.PowerStatus.OFF) {
            Bitmap modResource = getModeResourceId(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
            Bitmap speedResource = getBlowerSpeedResourceId(getCurrentBlowerSpeed());
            updateMenBar(modResource, speedResource);
            mLoggerInstance.info(HvacServiceLogId.ON_TRI_MODE_CHANGED,
                    " onTriModeChanged  " + modResource + speedResource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update fan speed.
     */
    public void onFanSpeedChanged(int speed) throws ImageNotFoundError {
        TraceLog.entryLog();
        mBlowerSpeedAutoMode = false;
        if (mContext == null) {
            return;
        }

        if (getCurrentPowerStatus() != HvacServiceInterfaceConstants.PowerStatus.OFF) {
            Bitmap modResource = getModeResourceId(getCurrentBlowerMode());
            Bitmap speedResource = getBlowerSpeedResourceId(speed);
            updateMenBar(modResource, speedResource);
            mLoggerInstance.info(HvacServiceLogId.ON_FAN_SPEED_CHANGED,
                    " onFanSpeedChanged " + modResource + speedResource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update icon when climate off and auto on.
     */
    public void onClimateHvacPowerUpdate(int status) throws ImageNotFoundError {
        TraceLog.entryLog();
        if (mContext == null) {
            return;
        }
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO) {
            mAirFlowAutoMode = true;
            mBlowerSpeedAutoMode = true;
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN) {
            mAirFlowAutoMode = false;
            mBlowerSpeedAutoMode = true;
        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO) {
            mAirFlowAutoMode = true;
            mBlowerSpeedAutoMode = true;
        } else {
            mAirFlowAutoMode = false;
            mBlowerSpeedAutoMode = false;
        }
        Bitmap modResource;
        Bitmap speedResource;
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.SNA) {
            modResource = getClimateOffMenuIcon();
            speedResource = null;
        } else {
            modResource = getModeResourceId(getCurrentBlowerMode());
            speedResource = getBlowerSpeedResourceId(getCurrentBlowerSpeed());
        }
        updateMenBar(modResource, speedResource);
        mLoggerInstance.info(HvacServiceLogId.ON_CLIMATE_HVAC_POWER_UPDATE,
                " onClimateHvacPowerUpdate  " + modResource + speedResource);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update icon when climate off and auto on.
     */
    public void onAutoOn(int status) throws ImageNotFoundError {
        TraceLog.entryLog();
        mLoggerInstance.info(HvacServiceLogId.HVAC_AUTO_ON,
                "status: " + status);
        if (mContext == null) {
            return;
        }

        if (status == HvacServiceInterfaceConstants.AutoTempStatus.ON) {
            mAirFlowAutoMode = true;
            mBlowerSpeedAutoMode = true;
        } else {
            mAirFlowAutoMode = false;
            mBlowerSpeedAutoMode = false;
        }
        if (getCurrentPowerStatus() != HvacServiceInterfaceConstants.PowerStatus.OFF) {
            Bitmap modResource = getModeResourceId(getCurrentBlowerMode());
            Bitmap speedResource = getBlowerSpeedResourceId(getCurrentBlowerSpeed());
            updateMenBar(modResource, speedResource);
            mLoggerInstance.info(HvacServiceLogId.ON_AUTO_ON,
                    " onAutoOn " + modResource + speedResource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param modeZone Remote view
     */
    private Bitmap getModeResourceId(int modeZone) throws ImageNotFoundError {
        Bitmap resourceId;
        if (mAirFlowAutoMode) {
            resourceId = mClimatePopupUtil.getBlowerModeAuto(mContext, isViewSelected());
        } else if (isViewSelected()) {
            resourceId = getBlowerModeActiveResourceId(modeZone);
        } else {
            resourceId = getBlowerModeDeActiveResourceId(modeZone);
        }
        return resourceId;
    }

    /**
     * @brefif Method to check view is selected or not.
     */
    private boolean isViewSelected() {
        boolean isSelected;
        if (mAppVisibility) {
            isSelected = true;
        } else {
            isSelected = false;
        }
        return isSelected;
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param modeZone Remote view
     */
    private Bitmap getBlowerModeActiveResourceId(int modeZone) throws ImageNotFoundError {
        Bitmap resourceId;
        int blowerModeStatus = getCurrentBlowerModeStatus(modeZone);
        if (blowerModeStatus == HvacServiceInterfaceConstants.INVALID_VALUE) {
            resourceId = null;
        } else {
            if (modeZone == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
                resourceId = mClimatePopupUtil.getTriModeIconSelected(mContext, blowerModeStatus);
            } else {
                resourceId = mClimatePopupUtil.getAirflowModeIconSelected(mContext, blowerModeStatus);
            }
        }
        return resourceId;
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param modeZone Remote view
     */
    private Bitmap getBlowerModeDeActiveResourceId(int modeZone) throws ImageNotFoundError {
        Bitmap resourceId;
        int blowerModeStatus = getCurrentBlowerModeStatus(modeZone);
        if (blowerModeStatus == HvacServiceInterfaceConstants.INVALID_VALUE) {
            resourceId = null;
        } else {
            if (modeZone == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
                resourceId = mClimatePopupUtil.getTriModeIcon(mContext, blowerModeStatus);
            } else {
                resourceId = mClimatePopupUtil.getAirflowModeIcon(mContext, blowerModeStatus);
            }
        }
        return resourceId;
    }

    /**
     * @brief Method to get Off menu icon on Climate status change
     * @return Bitmap Drawable
     */
    private Bitmap getClimateOffMenuIcon() throws ImageNotFoundError {
        return mClimatePopupUtil.getClimateOffIcon(mContext, mAppVisibility);
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param speed Remote view
     */
    private Bitmap getBlowerSpeedResourceId(int speed) throws ImageNotFoundError {
        Bitmap resourceId;
        if (mBlowerSpeedAutoMode || mAirFlowAutoMode) {  /* No need to show Blower icon when in Auto Mode*/
            resourceId = null;
        } else {
            if (speed == HvacServiceInterfaceConstants.INVALID_VALUE) {
                resourceId = null;
            } else {
                if (mUtil.isPNetArchitecture()) {
                    if (isViewSelected()) {
                        resourceId = mClimatePopupUtil.getBlowerSpeedIconSelected(mContext, speed);
                    } else {
                        resourceId = mClimatePopupUtil.getBlowerSpeedIcon(mContext, speed);
                    }
                } else {
                    resourceId = mClimatePopupUtil.getBlowerSpeedIcon(mContext, speed);
                }
            }
        }
        return resourceId;
    }

    /**
     * @brefif Method to check and update if already updated.
     */
    private int getCurrentBlowerMode() {
        Boolean value = FeatureSetServiceManager.getInstance().getHvacSubfunctionMap()
            .get(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        int modeZone;
        if (value != null && value) {
            modeZone = HvacServiceInterfaceConstants.FeatureKind.TRI_MODE;
        } else {
            modeZone = HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE;
        }
        return modeZone;
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param mode Remote view
     */
    private int getCurrentBlowerModeStatus(int mode) {
        int status;
        if (mode == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE) {
            status = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.TRI_MODE);
        } else {
            status = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE);
        }
        if (status == HvacServiceInterfaceConstants.ModeStatus.SNA) {
            status = mPreviousModeStatus;
        } else {
            mPreviousModeStatus = status;
        }
        mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MENUBAR_BLW_STATUS, status);
        return status;
    }

    /**
     * @brefif Method to check and update if already updated.
     */
    private int getCurrentBlowerSpeed() {
        int status;
        status = mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.FRONT_BLOWER_CONTROL);
        if (status == HvacServiceInterfaceConstants.BlowerFanSpeed.SNA) {
            status = mPreviousSpeedStatus;
        } else {
            mPreviousSpeedStatus = status;
        }
        return status;
    }

    /**
     * @brefif Method to check and update if already updated.
     */
    private int getCurrentPowerStatus() {
        return mHvacCache.get(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
    }

    /**
     * @brefif Method to check and update if already updated.
     * @param modeResourceId Remote view
     */
    private void updateMenBar(Bitmap modeResourceId, Bitmap speedResourceId) {
        if (mMenuBarSupport != null) {
            mUpdateMenuBar = false;
            RemoteViews mMenuBarView = new RemoteViews(mContext.getPackageName(),
                R.layout.comfort_menu_bar_icon);

            if (speedResourceId == null && modeResourceId == null) {
                TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                    " updateMenBar speedResourceId & modeResourceId is null");
                try {
                    Bitmap offMenuIcon = getClimateOffMenuIcon();
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_round, View.INVISIBLE);
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_mode, View.VISIBLE);
                    mMenuBarView.setImageViewBitmap(R.id.img_nav_bar_comfort_blower_mode, offMenuIcon);
                } catch (ImageNotFoundError imageNotFoundError) {
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                        " ImageNotFoundError exception " + imageNotFoundError.getMessage());
                }
            } else {
                if (modeResourceId != null) {
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                        " updateMenBar modeResourceId not null");
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_mode, View.VISIBLE);
                    mMenuBarView.setImageViewBitmap(R.id.img_nav_bar_comfort_blower_mode, modeResourceId);
                } else {
                    mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MENUBAR_MODRES_NULL);
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_mode, View.INVISIBLE);
                }

                if (speedResourceId != null) {
                    TraceLog.log(Log.WARN, HvacServiceConstants.TAG,
                        " updateMenBar speedResourceId not null");
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_round, View.VISIBLE);
                    mMenuBarView.setImageViewBitmap(R.id.img_nav_bar_comfort_blower_round, speedResourceId);
                } else {
                    mMenuBarView.setViewVisibility(R.id.img_nav_bar_comfort_blower_round, View.INVISIBLE);
                }
            }
            mMenuBarSupport.updateItemView(MenuBarSupport.ITEM_COMFORT, mMenuBarView);
        } else {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_MENUBAR_SUPPORT_STATUS,
                    " updateMenBar mMenuBarSupport is null");
            mUpdateMenuBar = true;
        }
    }
}