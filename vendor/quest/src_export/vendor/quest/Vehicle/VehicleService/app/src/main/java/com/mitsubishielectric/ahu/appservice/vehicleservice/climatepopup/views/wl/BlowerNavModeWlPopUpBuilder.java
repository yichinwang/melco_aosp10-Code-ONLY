/**
 * @file      BlowerNavModeWlPopUpBuilder.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateBlowerModeUpdaterinterface;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateZoneUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModePopUpBuilder;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate temp popup view (8.4).
 */
public class BlowerNavModeWlPopUpBuilder extends BlowerNavModePopUpBuilder implements IClimateZoneUpdater,
        IClimateBlowerModeUpdaterinterface {

    /**
     * Instance of the wl mode view.
     */
    private BlowerNavModeWlViewBuilder mBlowerWlModeView;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @breif Default constructor of the view class.
     * @param mBuilder Builder object.
     * @throws PopupBuilderException Builder exception.
     */
    private BlowerNavModeWlPopUpBuilder(Builder mBuilder) throws PopupBuilderException {
        super(mBuilder.mContext, mBuilder.mZone, mBuilder.mBlowerMode, mBuilder.mPoint);
        mContext = mBuilder.mContext;
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param zone temp status value
     * @param mode blower mode.
     */
    @Override
    public void createNavBlowerModeView(Context context, int zone, int mode) throws PopupBuilderException {
        TraceLog.entryLog();
        mBlowerWlModeView = new BlowerNavModeWlViewBuilder(context, zone, mode);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to create request data.
     */
    @Override
    public ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
                .setContent(mBlowerWlModeView.getRemoteViews())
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
        return mBlowerWlModeView.getButtonIds();
    }

    /**
     * @brief Method to get the supported type of the PopUp
     * @param type value change type.
     * @return supported value.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        TraceLog.entryLog();
        boolean isSupported = type == ClimatePopUpConstant.ValueType.BLOWER_MODE_STATE_CHANGED;
        TraceLog.log(Log.DEBUG, ClimatePopUpConstant.TAG, "Supported status" + isSupported);
        LOG_UTILITY.debug(ClimatePopUpConstant.LOG_NAV_MODE_POPUP_SUPPORTED_STATUS,
                "Supported status" + isSupported);
        TraceLog.exitLog();
        return isSupported;
    }

    /**
     * @brief Method to update the blower speed.
     * @param zone temperature index value.
     */
    @Override
    public Bundle updateZone(int zone) {
        return mBlowerWlModeView.getZoneStatusTextBundle(zone);
    }

    @Override
    public Bundle updateColor(int mode, int zone) {
        return mBlowerWlModeView.getTextColor(mode, zone);
    }

    @Override
    public Bundle updateIconColor(int mode) {
        return mBlowerWlModeView.getIconColor(mode);
    }

    /**
     * @brief Method to update the blower speed.
     * @param mode current mode.
     * @param zone current zone.
     */
    @Override
    public Bundle updateBlowerModeBitmap(int mode, int zone) {
        Bundle bundle;
        try {
            bundle = mBlowerWlModeView.getBlowerModeUpdate(mode, zone);
        } catch (ImageNotFoundError e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_MODE_UPDATE_ERROR, e.getMessage());
            bundle = null;
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        return bundle;
    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpHeight() {
        int height;
        if (ScreenConfig.getInstance().isTenPointOneInchL()) {
            height = (int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_height);
        } else {
            height = (int) mContext.getResources()
                    .getDimension(R.dimen.climate_popup_navigation_popup_height);
        }
        return height;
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
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the reference.
         */
        private Context mContext;

        /**
         * Instance of the reference.
         */
        private int mZone = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
         * @param zone set temp value.
         * @return Class instance.
         */
        public Builder setModeZone(int zone) {
            this.mZone = zone;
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
        public BlowerNavModeWlPopUpBuilder build() throws PopupBuilderException {
            return new BlowerNavModeWlPopUpBuilder(this);
        }
    }
}
