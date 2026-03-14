/**
 * @file      ClimateNavOffOnPopupBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas e
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IPowerStatusUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate power view.
 */
public class ClimateNavOffOnPopupBuilder extends PopupConfiguration implements IPowerStatusUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private ClimateNavOffOnViewBuilder mClimateOffPopupView;

    /**
     * @brief Default constructor.*/
    public ClimateNavOffOnPopupBuilder(Context context, int powerStatus, Point point) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_OFF_POPUP, PopupId.COMFORT_NAV_OFF_ON);

        TraceLog.entryLog();
        mReqInfo = constructorMethodCall(context, powerStatus);
        if (point != null) {
            updatePosition(point);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Default constructor.*/
    private ClimateNavOffOnPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_OFF_POPUP, PopupId.COMFORT_NAV_OFF_ON);

        TraceLog.entryLog();
        mReqInfo = constructorMethodCall(builder.mContext, builder.mPowerStatus);
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param powerStatus power status value
     * @return ExtPopupReqInfo object.
     */
    private ExtPopupReqInfo constructorMethodCall(Context context, int powerStatus)
            throws PopupBuilderException {
        ExtPopupReqInfo reqInfo;
        createOffView(context, powerStatus);
        reqInfo = addDefaultReqInfo();
        return reqInfo;
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param powerStatus power status value
     */
    public void createOffView(Context context, int powerStatus) throws PopupBuilderException {
        TraceLog.entryLog();

        mClimateOffPopupView = ClimateNavOffOnViewBuilder.Builder
                .newInstance(context)
                .setPowerStatus(powerStatus)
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
                .setContent(mClimateOffPopupView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateOffPopupView.getButtonIds();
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
        boolean isSupported;
        isSupported = type == ClimatePopUpConstant.ValueType.CLIMATE_POWER_STATE_CHANGED;

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);
        LOG_UTILITY.debug(ClimatePopUpConstant.LOG_NAV_OFF_POPUP_SUPPORTED_STATUS,
                "Supported status" + isSupported);

        return isSupported;
    }

    /**
     * @brief Method to update the power.
     */
    @Override
    public Bundle updateClimatePowerStatusText(int status) {
        Bundle bundle;
        try {
            bundle = mClimateOffPopupView.getPowerStatusTextBundle(status);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_STATUS_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the power status.
         */
        private int mPowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Pointer.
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
         * @param driverTemp set sync value.
         * @return Class instance.
         */
        public Builder setPowerStatus(int driverTemp) {
            this.mPowerStatus = driverTemp;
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
        public ClimateNavOffOnPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavOffOnPopupBuilder(this);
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
}