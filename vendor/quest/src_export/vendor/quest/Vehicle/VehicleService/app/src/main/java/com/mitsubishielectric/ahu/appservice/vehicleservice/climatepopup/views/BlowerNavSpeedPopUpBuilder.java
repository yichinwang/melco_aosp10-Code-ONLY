/**
 * @file ClimateNavOffOnPopupBuilder.java
 * @brief This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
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

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IBlowerSpeedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate blower view.
 */
public class BlowerNavSpeedPopUpBuilder extends PopupConfiguration implements IBlowerSpeedUpdater {

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private BlowerNavSpeedViewBuilder mBlowerProgressView;

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * @brief Default constructor.*/
    protected BlowerNavSpeedPopUpBuilder(Context context, int status,
                                         int powerStatus, Point point) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_BLOWER_POPUP, PopupId.NAV_SPEED);
        TraceLog.entryLog();
        mReqInfo = constructorMethodCall(context, status, powerStatus);
        if (point != null) {
            updatePosition(point);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Default constructor.*/
    private BlowerNavSpeedPopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_BLOWER_POPUP, PopupId.NAV_SPEED);
        TraceLog.entryLog();
        mReqInfo = constructorMethodCall(builder.mContext, builder.mBlowerStatus, builder.mPowerStatus);
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param blowerStatus Blower status value
     * @param powerStatus power status value
     * @return ExtPopupReqInfo object.
     */
    private ExtPopupReqInfo constructorMethodCall(Context context, int blowerStatus, int powerStatus)
            throws PopupBuilderException {
        ExtPopupReqInfo reqInfo;
        createBlowerView(context, blowerStatus, powerStatus);
        reqInfo = addDefaultReqInfo();
        return reqInfo;
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param blowerStatus Blower status value
     * @param powerStatus power status value
     */
    protected void createBlowerView(Context context, int blowerStatus, int powerStatus) throws PopupBuilderException {
        TraceLog.entryLog();

        mBlowerProgressView = BlowerNavSpeedViewBuilder.Builder
            .newInstance(context)
            .setBlowerStatus(blowerStatus)
            .setPowerStatus(powerStatus)
            .build();

        TraceLog.exitLog();
    }

    /**
     * @breif Method to create request data.
     */
    protected ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
            .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
            .setContent(mBlowerProgressView.getRemoteViews())
            .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @breif Method to create request data.
     */
    @Override
    public int[] getButtonsInfo() {
        return mBlowerProgressView.getButtonIds();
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
        isSupported = type == ClimatePopUpConstant.ValueType.BLOWER_SPEED_STATE_CHANGED;

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);
        return isSupported;
    }

    /**
     * Need to work on this.
     * @brief Method to update the blower speed.
     * @param speed integer value of speed between 1 to 7.
     * @param powerStatus Current power status
     */
    @Override
    public Bundle updateBlowerSpeedBitmap(int speed, int powerStatus) {
        Bundle bundle;
        try {
            bundle = mBlowerProgressView.getBlowerSpeedUpdate(speed, powerStatus);
        } catch (OutOfRangeException e) {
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
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the blower speed.
         */
        private int mBlowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the power status.
         */
        private int mPowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Pop up position.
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
        public Builder setBlowerStatus(int driverTemp) {
            this.mBlowerStatus = driverTemp;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param powerStatus set Power status.
         * @return Class instance.
         */
        public Builder setPowerStatus(int powerStatus) {
            this.mPowerStatus = powerStatus;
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
        public BlowerNavSpeedPopUpBuilder build() throws PopupBuilderException {
            return new BlowerNavSpeedPopUpBuilder(this);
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
