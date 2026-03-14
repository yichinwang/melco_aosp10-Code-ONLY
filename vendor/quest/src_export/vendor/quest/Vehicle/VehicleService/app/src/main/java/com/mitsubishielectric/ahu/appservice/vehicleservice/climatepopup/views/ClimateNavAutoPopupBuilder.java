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
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate power view.
 */
public class ClimateNavAutoPopupBuilder extends PopupConfiguration {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private ClimateNavAutoViewBuilder mClimateAutoPopupView;

    /**
     * @brief Default constructor.*/
    public ClimateNavAutoPopupBuilder(Context context) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_AUTO_POPUP, PopupId.NAV_AUTO);
    }

    /**
     * @brief Default constructor.*/
    private ClimateNavAutoPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_AUTO_POPUP, PopupId.NAV_AUTO);
        TraceLog.entryLog();

        createOffView(builder.mContext, builder.mAutoStatus);
        mReqInfo = constructorMethodCall();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param autoStatus auto status value
     */
    private void createOffView(Context context, int autoStatus) throws PopupBuilderException {
        TraceLog.entryLog();
        mClimateAutoPopupView = ClimateNavAutoViewBuilder.Builder
                .newInstance(context)
                .setAutoStatus(autoStatus)
                .build();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view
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
                .setContent(mClimateAutoPopupView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateAutoPopupView.getButtonIds();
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
     * @breif Method to check the supported type changed to this pop up.
     * @param type Value change type.
     * @return Support or not.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        boolean isSupported;
        isSupported = type == ClimatePopUpConstant.ValueType.BLOWER_AUTO_STATE_CHANGED;

        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);

        return isSupported;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        /**
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the Auto state.
         */
        private int mAutoStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the pointer.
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
         * @param autoStatus set auto status value.
         * @return Class instance.
         */
        public Builder setAutoStatus(int autoStatus) {
            this.mAutoStatus = autoStatus;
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
        public ClimateNavAutoPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavAutoPopupBuilder(this);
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