/**
 * @file      ClimateAlternateRearBlowerPopupBuilder.java
 * @brief     This is class for climate alternate rear view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Vivek Mampilly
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

import java.util.List;

/**
 * @breif Method to update the climate alternate rear view.
 */
public class ClimateAlternateRearBlowerPopupBuilder extends PopupConfiguration {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private ClimateAlternateRearBlowerViewBuilder mClimateAlternateRearBlowerPopupView;

    /**
     * @brief Default constructor.*/
    public ClimateAlternateRearBlowerPopupBuilder(Context context,
                                                  int powerStatus, Point point) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_ALTERNATE_BLOWER_POPUP,
                PopupId.ALTERNATE_REAR_BLOWER);

        TraceLog.entryLog();
        createAlternateRearView(context);
        mReqInfo = addDefaultReqInfo();
        if (point != null) {
            updatePosition(point);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Default constructor.*/
    private ClimateAlternateRearBlowerPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.NAV_BAR_ALTERNATE_BLOWER_POPUP,
                PopupId.ALTERNATE_REAR_BLOWER);

        TraceLog.entryLog();
        createAlternateRearView(builder.mContext);
        mReqInfo = addDefaultReqInfo();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public final void createAlternateRearView(Context context) throws PopupBuilderException {
        TraceLog.entryLog();

        mClimateAlternateRearBlowerPopupView = ClimateAlternateRearBlowerViewBuilder.Builder
                .newInstance(context)
                .build();

        TraceLog.exitLog();
    }

    /**
     * @breif Method to create request data.
     */
    public final ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(0)
                .setContent(mClimateAlternateRearBlowerPopupView.getRemoteViews())
                .setUserOperation(true)
                .setOperationEnabled(true)
                .setOperationEnabledParts(getButtonsInfo());
        reqInfo.setDisplayPosition(new Point(0, 0));
        reqInfo.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return reqInfo;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateAlternateRearBlowerPopupView.getButtonIds();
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
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the context.
         */
        private Context mContext;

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
        public ClimateAlternateRearBlowerPopupBuilder build() throws PopupBuilderException {
            return new ClimateAlternateRearBlowerPopupBuilder(this);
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
        return mClimateAlternateRearBlowerPopupView.getmIntentList();
    }
}