/**
 * @file ClimateNavAutoWlPopupBuilder.java
 * @brief This is class for climate auto builder view for the data update for Wl.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Siresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.graphics.Point;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoPopupBuilder;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to update the wl popup details.
 */
public class ClimateNavAutoWlPopupBuilder extends ClimateNavAutoPopupBuilder {

    /**
     * Instance of the wl pop up view.
     */
    private ClimateNavAutoWlViewBuilder mClimateNavAutoWlViewBuilder;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @breif Default constructor of the view class.
     * @param builder Builder object.
     * @throws PopupBuilderException Builder exception.
     */
    private ClimateNavAutoWlPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext);
        TraceLog.entryLog();
        mContext = builder.mContext;
        createOffView(builder.mContext, builder.mAutoStatus, builder.mPowerStatus);
        setReqInfo(addDefaultReqInfo());
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
        TraceLog.exitLog();
    }


    private void createOffView(Context context, int autoStatus, int powerStatus) throws PopupBuilderException {
        TraceLog.entryLog();
        mClimateNavAutoWlViewBuilder = new ClimateNavAutoWlViewBuilder(context, autoStatus, powerStatus);
        TraceLog.exitLog();
    }

    @Override
    public final ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
            .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
            .setContent(mClimateNavAutoWlViewBuilder.getRemoteViews())
            .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    @Override
    public int[] getButtonsInfo() {
        return mClimateNavAutoWlViewBuilder.getButtonIds();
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
         * Instance of the Auto state.
         */
        private int mAutoStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Auto state.
         */
        private int mPowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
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
        public ClimateNavAutoWlPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavAutoWlPopupBuilder(this);
        }
    }
}
