/**
 * @file      ClimateNavOffOnViewBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindase E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the climate off.
 */
public class ClimateNavAutoViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    protected RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    protected Context mContext;

    /**
     * @brief Default constructor.
     */
    public ClimateNavAutoViewBuilder(Context context, int autoStatus) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createDriverTempView(context);
        addClickListener(context);
        updateText(autoStatus);
        setMargin();
    }

    /**
     * @brief Default constructor.
     */
    private ClimateNavAutoViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(builder.mContext);
        addClickListener(builder.mContext);
        updateText(builder.mAutoStatus);
        setMargin();
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverTempView(Context context) {
        TraceLog.log(Log.WARN, "MENU_POS", "createNavAutoView remote");
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_auto_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public final void addClickListener(Context context) {
        TraceLog.entryLog();
        if (!ScreenConfig.getInstance().isTenPointTwoFiveInch() && !ScreenConfig.getInstance().isSevenInch()) {
            Intent powerIntent = createActionIntent(context);
            powerIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED,
                    powerIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            getRemoteViews().setOnClickPendingIntent(R.id.blower_off_button, pendingIntent);


            Intent autoIntent = createActionIntent(context);
            autoIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_AUTO_CLICKED);
            PendingIntent pendingIntentAuto = PendingIntent.getBroadcast(context.getApplicationContext(),
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_AUTO_CLICKED,
                    autoIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            getRemoteViews().setOnClickPendingIntent(R.id.climate_auto_container, pendingIntentAuto);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to set the text
     */
    private void updateText(int status) throws OutOfRangeException {
        if (status != HvacServiceInterfaceConstants.AutoTempStatus.OFF
                && status != HvacServiceInterfaceConstants.AutoTempStatus.ON) {
            throw new OutOfRangeException("Wrong auto status range : " + status);
        }

        String autoText = Utils.getStringResource(mContext,
                UiResourceConstants.CF_CLIMATE_NAV_BAR_POPUP_AUTO_TEXT);
        mRemoteViews.setTextViewText(R.id.text_climate_auto_popup, autoText);
        getRemoteViews().setTextColor(R.id.blower_off_button,
                Utils.getResourceColor(getContext(), UiResourceConstants.COLOR_POPUP_DISABLED));
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the Context.
         */
        private Context mContext;

        /**
         * Instance of the auto value.
         */
        private int mAutoStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
         * @param autoStatus set auto status value.
         * @return Class instance.
         */
        public Builder setAutoStatus(int autoStatus) {
            this.mAutoStatus = autoStatus;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateNavAutoViewBuilder build() throws PopupBuilderException {
            return new ClimateNavAutoViewBuilder(this);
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
