/**
 * @file      BlowerNavSpeedWlPopUpBuilder.java
 * @brief     This is class for climate blower status view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IBlowerSpeedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedPopUpBuilder;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate blower view.
 */
public class BlowerNavSpeedWlPopUpBuilder extends BlowerNavSpeedPopUpBuilder implements IBlowerSpeedUpdater {

    /**
     * Instance of the blower status.
     */
    private BlowerNavSpeedWlViewBuilder mBlowerWlProgressView;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @param builder Current builder object.
     * @brief Default constructor.
     */
    private BlowerNavSpeedWlPopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, builder.mBlowerStatus, builder.mPowerStatus, builder.mPoint);
        mContext = builder.mContext;
    }

    /**
     * @breif Method to create the view for the bottom navigation bar view.
     * @param context Current context.
     * @param blowerStatus blower status value
     * @param powerStatus power status value
     * @throws  PopupBuilderException Error details
     */
    @Override
    protected void createBlowerView(Context context, int blowerStatus, int powerStatus)
            throws PopupBuilderException {
        TraceLog.entryLog();
        mBlowerWlProgressView = new BlowerNavSpeedWlViewBuilder(context, blowerStatus, powerStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the popup details.
     * @return ExtPopupReqInfo details.
     */
    @Override
    public ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
                .setContent(mBlowerWlProgressView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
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
            bundle = mBlowerWlProgressView.getBlowerSpeedUpdate(speed, powerStatus);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_BLOWER_SPEED_UPDATE_ERROR, e.getMessage());
            bundle = null;
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        return bundle;
    }


    /**
     * @breif Method to create request data.
     */
    @Override
    public int[] getButtonsInfo() {
        return mBlowerWlProgressView.getButtonIds();

    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpHeight() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_wl_manubar_nav_popup_height);
    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpWidth() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_wl_manubar_nav_popup_width);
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
         * @param powerStatus set power status.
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
        public BlowerNavSpeedWlPopUpBuilder build() throws PopupBuilderException {
            return new BlowerNavSpeedWlPopUpBuilder(this);
        }
    }
}
