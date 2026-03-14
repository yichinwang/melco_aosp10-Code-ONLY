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
import android.os.Bundle;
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
public class ClimateNavOffOnViewBuilder extends ViewsConfiguration {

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
    public ClimateNavOffOnViewBuilder(Context context, int powerStatus) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createDriverTempView(context);
        constructorMethodCall(context, powerStatus);
        setMargin();
    }

    /**
     * @brief Default constructor.
     */
    private ClimateNavOffOnViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(builder.mContext);
        constructorMethodCall(builder.mContext, builder.mPowerStatus);
        setMargin();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param powerStatus power status value
     * @return ExtPopupReqInfo object.
     */
    private void constructorMethodCall(Context context, int powerStatus)
            throws PopupBuilderException {
        addClickListener(context);
        setPowerStatus(powerStatus);
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @return Remote views.
     */
    public final RemoteViews createDriverTempView(Context context) {
        TraceLog.log(Log.WARN, "MENU_POS", "createNavOffOnView remote");
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_off_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public void addClickListener(Context context) {
        TraceLog.entryLog();
        if (!ScreenConfig.getInstance().isTenPointTwoFiveInch() && !ScreenConfig.getInstance().isSevenInch()) {
            Intent powerIntent = createActionIntent(context);
            powerIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED,
                    powerIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            getRemoteViews().setOnClickPendingIntent(R.id.text_climate_popup_off, pendingIntent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.text_climate_popup_off};
    }

    /**
     * @breif Method to update the climate power details.
     * @param status Progress value.
     */
    public void setPowerStatus(int status) throws OutOfRangeException {
        if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            throw new OutOfRangeException("Wrong power range : " + status);
        }

        if (status ==  HvacServiceInterfaceConstants.SyncStatus.OFF) {
            mRemoteViews.setTextViewText(R.id.text_climate_popup_off, Utils.getStringResource(mContext,
                    UiResourceConstants.CF_TEXT_POPUP_CLIMATE_OFF));
        } else {
            mRemoteViews.setTextViewText(R.id.text_climate_popup_off, Utils.getStringResource(mContext,
                    UiResourceConstants.CF_TEXT_POPUP_CLIMATE_ON));
        }
    }

    /**
     * @breif Method to update the climate power details.
     * @param status Progress value.
     */
    public Bundle getPowerStatusTextBundle(int status) throws OutOfRangeException {
        if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN
                && status != HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            throw new OutOfRangeException("Wrong power range : " + status);
        }

        String statusText;
        if (status ==  HvacServiceInterfaceConstants.SyncStatus.OFF) {
            statusText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_POPUP_CLIMATE_OFF);
        } else {
            statusText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_POPUP_CLIMATE_ON);
        }
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.text_climate_popup_off), statusText);
        return bundle;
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
         * @param powerStatus set power status value.
         * @return Class instance.
         */
        public Builder setPowerStatus(int powerStatus) {
            this.mPowerStatus = powerStatus;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateNavOffOnViewBuilder build() throws PopupBuilderException {
            return new ClimateNavOffOnViewBuilder(this);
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
