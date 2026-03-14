/**
 * @file      ClimateNavTempPopupBuilder.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate temp popup view.
 */
public class ClimateNavTempWlPopupBuilder extends ClimateNavTempPopupBuilder {

    /**
     * Instance of ClimateNavTempWlViewBuilder*/
    private ClimateNavTempWlViewBuilder mClimateNavTempWlViewBuilder;

    /**
     * @param builder Current context.
     * @brief Default constructor.
     */
    public ClimateNavTempWlPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext);
        createDefView(builder.mContext, builder.mTempStatus, builder.mPowerStatus);
        setReqInfo(addDefaultReqInfo());
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param type auto status value
     */
    private void createDefView(Context context, int type, int powerStatus) throws PopupBuilderException {
        TraceLog.entryLog();
        mClimateNavTempWlViewBuilder = new ClimateNavTempWlViewBuilder(context, type, powerStatus);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to create request data.
     */
    @Override
    public final ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
                .setContent(mClimateNavTempWlViewBuilder.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method to update the blower speed.
     * @param tempIndex temperature index value.
     */
    @Override
    public Bundle updateClimateTempText(int zone, int tempIndex) {
        Bundle bundle;
        try {
            bundle = mClimateNavTempWlViewBuilder.getDriverTempTextUpdate(tempIndex);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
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
         * Instance of teh status
         */
        private int mPowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
         * @param powerStatus Current points.
         * @return Current instance.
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
        public ClimateNavTempWlPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavTempWlPopupBuilder(this);
        }
    }
}
