/**
 * @file      ClimateNavTempPopupBuilder.java
 * @brief     This is class for climate temp view for the data update.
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateTempUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate temp popup view.
 */
public class ClimateNavTempPopupBuilder extends PopupConfiguration implements IClimateTempUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private ClimateNavTempViewBuilder mClimateTempView;

    /**
     * @brief Default constructor.*/
    public ClimateNavTempPopupBuilder(Context context) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_TEMP_POPUP, PopupId.NAV_TEMP);
    }

    /**
     * @brief Default constructor.*/
    private ClimateNavTempPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_TEMP_POPUP, PopupId.NAV_TEMP);

        TraceLog.entryLog();
        createTempView(builder.mContext, builder.mTempStatus);
        mReqInfo = constructorMethodCall();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param tempStatus temp status value
     */
    private void createTempView(Context context, int tempStatus) throws PopupBuilderException {

        TraceLog.entryLog();

        mClimateTempView = ClimateNavTempViewBuilder.Builder
                .newInstance(context)
                .setTempStatus(tempStatus)
                .build();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @return ExtPopupReqInfo object.
     */
    private ExtPopupReqInfo constructorMethodCall() {
        ExtPopupReqInfo reqInfo;
        reqInfo = addDefaultReqInfo();
        return reqInfo;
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
                .setContent(mClimateTempView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    public final void updatePosition(Point point) {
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
        isSupported = type == ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED;

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);
        LOG_UTILITY.debug(ClimatePopUpConstant.LOG_NAV_TEMP_POPUP_SUPPORTED_STATUS,
                "Supported status" + isSupported);
        return isSupported;
    }

    /**
     * @brief Method to update the blower speed.
     * @param tempIndex temperature index value.
     */
    @Override
    public Bundle updateClimateTempText(int zone, int tempIndex) {
        Bundle bundle;
        try {
            bundle = mClimateTempView.getDriverTempTextUpdate(tempIndex);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the blower speed.
     * @param tempIndex temperature index value.
     */
    @Override
    public Bundle updateClimateTempProgress(int zone, int tempIndex) {
        return null;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /*
        * Instance for the Context*/
        private Context mContext;

        /**
         * Instance of teh status
         */
        private int mTempStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of points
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
         * @param tempStatus set temp value.
         * @return Class instance.
         */
        public Builder setTempStatus(int tempStatus) {
            this.mTempStatus = tempStatus;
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
        public ClimateNavTempPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavTempPopupBuilder(this);
        }
    }

    /**
     * @breif Method to set request info.
     * @param info Info data.
     */
    public void  setReqInfo(ExtPopupReqInfo info) {
        mReqInfo = info;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    @Override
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