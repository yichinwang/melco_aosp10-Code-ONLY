/**
 * @file      BlowerNavModePopUpBuilder.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IBlowerSpeedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateBlowerModeUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate temp popup view.
 */
public class BlowerNavModePopUpBuilder extends PopupConfiguration implements IClimateBlowerModeUpdater,
        IBlowerSpeedUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of the Context
     */
    private Context mContext;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private BlowerNavModeViewBuilder mBlowerModeView;

    /**
     * @brief Parameterize constructor for wl car line.
     * @param context Current context.
     * @param mode Blower mode.
     */
    public BlowerNavModePopUpBuilder(Context context, int zone, int mode,
                                     Point mPoint) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_BLOWER_MODE_POPUP, PopupId.NAV_MODE);
        TraceLog.entryLog();

        mContext = context;
        mReqInfo = constructorMethodCalls(context, zone, mode);
        if (mPoint != null) {
            updatePosition(mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Default constructor.
     */
    private BlowerNavModePopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_BLOWER_MODE_POPUP, PopupId.NAV_MODE);
        TraceLog.entryLog();
        mContext = builder.mContext;
        mReqInfo = constructorMethodCalls(builder.mContext, builder.mBlowerSpeed, builder.mBlowerMode);
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param speed temp status value
     * @param mode blower mode.
     * @return ExtPopupReqInfo object.
     */
    private ExtPopupReqInfo constructorMethodCalls(Context context, int speed, int mode) throws PopupBuilderException {
        ExtPopupReqInfo extPopupReqInfo;
        createNavBlowerModeView(context, speed, mode);
        extPopupReqInfo = addDefaultReqInfo();
        return extPopupReqInfo;
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param speed temp status value
     * @param mode blower mode.
     */
    public void createNavBlowerModeView(Context context, int speed, int mode) throws PopupBuilderException {
        TraceLog.entryLog();
        mBlowerModeView = BlowerNavModeViewBuilder.Builder
                .newInstance(context)
                .setBlowerSpeed(speed)
                .setBlowerMode(mode, speed)
                .build();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to create request data.
     */
    public ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
                .setContent(mBlowerModeView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }


    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpHeight() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_popup_navigation_height);
    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpWidth() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_popup_navigation_width);
    }

    /**
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    private void updatePosition(Point point) {
        TraceLog.entryLog();
        mReqInfo.setDisplayPosition(point, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the supported type of the PopUp
     * @param type value change type.
     * @return supported value.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        TraceLog.entryLog();

        boolean isSupported;
        if (type == ClimatePopUpConstant.ValueType.BLOWER_MODE_STATE_CHANGED) {
            isSupported = true;
        } else {
            isSupported = false;
        }

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);
        TraceLog.exitLog();
        return isSupported;
    }

    /**
     * @brief Method to update the blower speed.
     * @param mode Current mode.
     * @param zone Current zone.
     */
    @Override
    public Bundle updateBlowerModeBitmap(int mode, int zone) {
        Bundle bundle;
        try {
            bundle = mBlowerModeView.getBlowerModeUpdate(mode, zone);
        } catch (ImageNotFoundError e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_MODE_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the blower speed.
     * @param speed temperature index value.
     * @param powerStatus Current power status
     */
    @Override
    public Bundle updateBlowerSpeedBitmap(int speed, int powerStatus) {
        Bundle bundle;
        try {
            bundle = mBlowerModeView.getBlowerSpeedUpdate(speed);
        } catch (ImageNotFoundError e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_BLOWER_SPEED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the reference.
         */
        private Context mContext;

        /**
         * Instance of the reference.
         */
        private int mBlowerSpeed = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the reference.
         */
        private int mBlowerMode = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the reference.
         */
        private Point mPoint = null;

        /**
         * Default constructor
         */
        private Builder(Context context) {
            this.mContext = context;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance(Context context) {
            return new Builder(context);
        }

        /**
         * @brief Method to set the command.
         * @param speed set temp value.
         * @return Class instance.
         */
        public Builder setBlowerSpeed(int speed) {
            this.mBlowerSpeed = speed;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param mode set temp value.
         * @return Class instance.
         */
        public Builder setBlowerMode(int mode) {
            this.mBlowerMode = mode;
            return this;
        }

        /**
         * @breif Method to set the points details.
         * @param point Current points.
         * @return Current instance.
         */
        public Builder setPosition(Point point) {
            this.mPoint = point;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public BlowerNavModePopUpBuilder build() throws PopupBuilderException {
            return new BlowerNavModePopUpBuilder(this);
        }
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    public ExtPopupReqInfo getReqInfo() {
        return mReqInfo;
    }

    /**
     * @breif Method to get the intent list.
     * @return Action intent list.
     */
    @Override
    public List<Intent> getIntentList() {
        return Collections.emptyList();
    }

    /**
     * @breif Method to get the log utility.
     * @return LogUtility instance.
     */
    public LogUtility getLogUtility() {
        return LOG_UTILITY;
    }
}