/**
 * @file      ClimateNavOffOnWlPopupBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate power view.
 */
public class ClimateNavOffOnWlPopupBuilder extends ClimateNavOffOnPopupBuilder {

    /**
     * Instance of the ClimateNavOffOnWlViewBuilder.
     */
    private ClimateNavOffOnWlViewBuilder mClimateNavOffOnWlViewBuilder;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.
     */
    public ClimateNavOffOnWlPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, builder.mPowerStatus, builder.mPoint);
        mContext = builder.mContext;
    }

    /**
     * @brief create off view.
     */
    @Override
    public void createOffView(Context context, int powerStatus) throws PopupBuilderException {
        mClimateNavOffOnWlViewBuilder = new ClimateNavOffOnWlViewBuilder(context, powerStatus);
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
                .setContent(mClimateNavOffOnWlViewBuilder.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method to update the power.
     */
    @Override
    public Bundle updateClimatePowerStatusText(int status) {
        Bundle bundle;
        try {
            bundle = mClimateNavOffOnWlViewBuilder.getPowerStatusTextBundle(status);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_STATUS_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateNavOffOnWlViewBuilder.getButtonIds();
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
        public ClimateNavOffOnWlPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavOffOnWlPopupBuilder(this);
        }
    }
}
