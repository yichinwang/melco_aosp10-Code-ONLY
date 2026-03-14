/**
 * @file      ClimateNavDefrostWlPopupBuilder.java
 * @brief     This is class for climate power view wl for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostPopupBuilder;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the climate power view.
 */
public class ClimateNavDefrostWlPopupBuilder extends ClimateNavDefrostPopupBuilder {

    /**
     * Instance of the wl pop up view.
     */
    private ClimateNavDefrostWlViewBuilder mClimateNavDefrostWlViewBuilder;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @breif Default constructor of the view class.
     * @param builder Builder object.
     * @throws PopupBuilderException Builder exception.
     */
    private ClimateNavDefrostWlPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext);
        mContext = builder.mContext;
        TraceLog.entryLog();
        createOffView(builder.mContext, builder.mDefType, builder.mPowerStatus);
        setReqInfo(addDefaultReqInfo());
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param defrostType auto status value
     */
    private void createOffView(Context context, int defrostType,
                               int powerStatus) throws PopupBuilderException {
        TraceLog.entryLog();
        mClimateNavDefrostWlViewBuilder = new ClimateNavDefrostWlViewBuilder(context,
                defrostType, powerStatus);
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
                .setContent(mClimateNavDefrostWlViewBuilder.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateNavDefrostWlViewBuilder.getButtonIds();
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
         * Instance of the type.
         */
        private int mDefType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the type.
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
         * @param type set auto status value.
         * @return Class instance.
         */
        public Builder setDefType(int type) {
            this.mDefType = type;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param powerStatus set auto status value.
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
        public ClimateNavDefrostWlPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavDefrostWlPopupBuilder(this);
        }
    }
}
