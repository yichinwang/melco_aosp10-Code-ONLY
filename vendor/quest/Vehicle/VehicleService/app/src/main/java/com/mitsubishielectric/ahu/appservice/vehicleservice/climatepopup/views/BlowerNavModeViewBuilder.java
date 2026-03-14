/**
 * @file BlowerNavModeViewBuilder.java
 * @brief This is class for climate blower mode view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the climate temp popup view.
 */
public class BlowerNavModeViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    private RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    private Context mContext;

    /**
     * @brief Parameterize constructor.
     */
    public BlowerNavModeViewBuilder(Context context, int mode, int zone) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createBlowerModeView(context);
        constructorMethodCall(context, mode, zone);
    }

    /**
     * @brief Default constructor.
     */
    private BlowerNavModeViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createBlowerModeView(builder.mContext);
        constructorMethodCall(builder.mContext, builder.mBlowerMode, builder.mZone);
        setBlowerSpeed(builder.mBlowerSpeed);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param zone temp status value
     * @param mode blower mode.
     */
    private void constructorMethodCall(Context context, int mode, int zone) throws PopupBuilderException {
        addClickListener(context);
        setBlowerMode(mode, zone);
    }

    /**
     * @breif Method to create the Remote view for the Climate temp.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createBlowerModeView(Context context) {
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_blower_mode_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public void addClickListener(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the climate temp details.
     * @param speed temp value.
     */
    public final void setBlowerSpeed(int speed) throws PopupBuilderException {
        int bitmap = speed;
        if (speed > HvacServiceInterfaceConstants.INVALID_VALUE) {
            bitmap = ClimatePopupUtil.getInstance().getBlowerRoundDrawable(mContext, speed);
            log(Log.WARN, HvacServiceConstants.TAG, "147289 aravind line 88 speed:" + speed);
        }
        mRemoteViews.setImageViewResource(R.id.img_nav_bar_popup_blower_round, bitmap);

    }

    /**
     * @breif Method to update the climate temp details.
     * @param mode Current mode.
     * @param zone Current zone.
     */
    public void setBlowerMode(int mode, int zone) throws PopupBuilderException {
        int bitmap = ClimatePopupUtil.getInstance().updateBlowerMode(mContext, mode);
        mRemoteViews.setImageViewResource(R.id.img_nav_bar_popup_blower_icon, bitmap);
    }

    /**
     * @breif Method to update the climate temp details.
     * @param speed temp value.
     */
    public Bundle getBlowerSpeedUpdate(int speed) throws ImageNotFoundError {
        int bitmap = speed;

        if (bitmap > HvacServiceInterfaceConstants.INVALID_VALUE) { /* Else Return -1 */
            bitmap = ClimatePopupUtil.getInstance().getBlowerRoundDrawable(mContext, speed);
            log(Log.WARN, HvacServiceConstants.TAG, "147289 aravind line 113 getspeed:" + speed);
        }
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.img_nav_bar_popup_blower_round), bitmap);
        return bundle;
    }

    /**
     * @breif Method to update the climate temp details.
     * @param mode Current mode.
     * @param zone Current zone
     */
    public Bundle getBlowerModeUpdate(int mode, int zone) throws ImageNotFoundError {
        int bitmap = ClimatePopupUtil.getInstance().updateBlowerMode(mContext, mode);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.img_nav_bar_popup_blower_icon), bitmap);
        return bundle;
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
        private int mBlowerSpeed = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the reference.
         */
        private int mBlowerMode = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the reference.
         */
        private int mZone = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Default constructor*/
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
         * @param speed set temp status value.
         * @return Class instance.
         */
        public Builder setBlowerSpeed(int speed) {
            this.mBlowerSpeed = speed;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param mode set temp status value.
         * @param zone current zone
         * @return Class instance.
         */
        public Builder setBlowerMode(int mode, int zone) {
            this.mBlowerMode = mode;
            this.mZone = zone;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public BlowerNavModeViewBuilder build() throws PopupBuilderException {
            return new BlowerNavModeViewBuilder(this);
        }
    }

    /**
     * @breif Method to get the remote views.
     * @return Remote views.
     */
    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }

    /**
     * @breif Method to get the context.
     * @return Current context.
     */
    public Context getContext() {
        return mContext;
    }
}
