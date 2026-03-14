/**
 * @file      ClimateNavTempViewBuilder.java
 * @brief     This is class for climate Temperature view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindase E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the climate temp popup view.
 */
public class ClimateNavTempViewBuilder extends ViewsConfiguration {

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
    public ClimateNavTempViewBuilder(Context context, int tempStatus) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createDriverTempView(context);
        addClickListener(context);
        setTempStatus(tempStatus);
        setMargin();
    }

    /**
     * @brief Default constructor.
     */
    private ClimateNavTempViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(builder.mContext);
        addClickListener(builder.mContext);
        setTempStatus(builder.mTempStatus);
        setMargin();
    }

    /**
     * @breif Method to create the Remote view for the Climate temp.
     * @param context Current context.
     * @return Remote views.
     */
    public final RemoteViews createDriverTempView(Context context) {
        TraceLog.log(Log.WARN, "MENU_POS", "createDriverTempView remote");
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_temp_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public final void addClickListener(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            TraceLog.log(Log.INFO, "addClickListener", context.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to update the climate temp details.
     * @param status temp value.
     */
    private void setTempStatus(int status) throws OutOfRangeException {
        String tempString = ClimatePopupUtil.getInstance().getRelatedTemp(mContext, status);
        if (tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MAX)
                || tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MIN)) {
            tempString = Utils.getStringResource(mContext, tempString);
        } else {
            tempString = tempString + ClimatePopUpConstant.DEGREE_SYMBOL;
        }

        mRemoteViews.setTextViewText(R.id.text_climate_popup_temp, tempString);
    }

    /**
     * @breif Method to update the climate temp text details.
     * @param progress temp value.
     */
    public Bundle getDriverTempTextUpdate(int progress) throws OutOfRangeException {
        String tempString = ClimatePopupUtil.getInstance().getRelatedTemp(mContext, progress);
        if (tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MAX)
                || tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MIN)) {
            tempString = Utils.getStringResource(mContext, tempString);
        } else {
            tempString = tempString + ClimatePopUpConstant.DEGREE_SYMBOL;
        }

        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.text_climate_popup_temp), tempString);
        return bundle;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of the context class.
         */
        private Context mContext;

        /**
         * Instance of the temp data.
         */
        private int mTempStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
         * @param powerStatus set temp status value.
         * @return Class instance.
         */
        public Builder setTempStatus(int powerStatus) {
            this.mTempStatus = powerStatus;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateNavTempViewBuilder build() throws PopupBuilderException {
            return new ClimateNavTempViewBuilder(this);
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
