/**
 * @file DriverTempViewBuilder.java
 * @brief This is class for the passenger temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;

/**
 * @brief Class to provide the driver details driver temp.
 */
class DriverTempViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    private RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.
     */
    private DriverTempViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(builder.mContext);
        int status = HvacServiceManager.getInstance()
            .getHvacPowerStatus(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER);
        if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            int tempType = ClimatePopupUtil.getInstance().getTempStateType();
            setTempTextVisible(tempType != HvacServiceInterfaceConstants.TemperatureType.MANUAL);
        } else {
            setTempTextVisible(false);
        }
        setSyncStatus(builder.mSyncStatus);
        setDriverTemp(builder.mDriverTemp, builder.mClimateStatus);
        setUpDownArrow();
        addClickDriverPassengerSeatView(builder.mPopupType);
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverTempView(Context context) {
        return new RemoteViews(context.getPackageName(), R.layout.driver_temp_popup_view);
    }

    /**
     * @brief Method to add the climate seat pop up.
     */
    private void addClickDriverPassengerSeatView(int popupType) {

        /*
         * Temp inc click*/
        Intent arrowUpIntent = createActionIntent(mContext);
        int upArrowIntentValue;
        int downArrowIntentValue;
        if (ClimatePopupUtil.getInstance().getTempDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.LEFT
                || popupType == ClimatePopUpConstant.PopupType.DRIVER_TEMP) {
            upArrowIntentValue = ClimatePopUpConstant.StatusPopUpRequestCode.DRV_TEMP_INC;
            downArrowIntentValue = ClimatePopUpConstant.StatusPopUpRequestCode.DRV_TEMP_DEC;
        } else {
            upArrowIntentValue = ClimatePopUpConstant.StatusPopUpRequestCode.PSG_TEMP_INC;
            downArrowIntentValue = ClimatePopUpConstant.StatusPopUpRequestCode.PSG_TEMP_DEC;
        }
        arrowUpIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            upArrowIntentValue);
        PendingIntent arrowUpClicked = PendingIntent
            .getBroadcast(mContext, upArrowIntentValue, arrowUpIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteViews.setOnClickPendingIntent(R.id.left_climate_popup_uparrow, arrowUpClicked);
        getmIntentList().add(arrowUpIntent);

        /*
         * Temp dec click*/
        Intent arrowDownIntent = createActionIntent(mContext);
        arrowDownIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            downArrowIntentValue);
        PendingIntent onDriverDownArrow = PendingIntent
            .getBroadcast(mContext, downArrowIntentValue, arrowDownIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteViews.setOnClickPendingIntent(R.id.left_climate_popup_downarrow, onDriverDownArrow);
        getmIntentList().add(arrowDownIntent);

        /*
         * Temp sync click*/
        Intent syncIntent = createActionIntent(mContext);
        syncIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.TEMP_SYNC);
        PendingIntent onDriverSyncClicked = PendingIntent.getBroadcast(mContext, ClimatePopUpConstant
            .StatusPopUpRequestCode.TEMP_SYNC, syncIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteViews.setOnClickPendingIntent(R.id.left_climate_popup_sync_view, onDriverSyncClicked);
        getmIntentList().add(syncIntent);
    }

    /**
     * @brief Method to provide the temp seckbar id.
     * @return Seekbar id.
     */
    @Override
    public int[] getSeekBarId() {
        return new int[]{R.id.left_climate_popup_seekbar};
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[] {R.id.left_climate_popup_sync_view, R.id.left_climate_popup_uparrow,
            R.id.left_climate_popup_downarrow};
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    private void setSyncStatus(int status) throws OutOfRangeException {
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteViews.setViewVisibility(R.id.left_climate_popup_sync_view, View.GONE);
        } else {
            if (status < HvacServiceInterfaceConstants.SyncStatus.OFF
                || status > HvacServiceInterfaceConstants.SyncStatus.ON) {
                throw new OutOfRangeException("Error on sync status : " + status);
            }

            int colorId;
            if (status == HvacServiceInterfaceConstants.SyncStatus.ON) {
                colorId = Utils.getResourceColor(mContext, UiResourceConstants.COLOR_SYNC_ACTIVE);
            } else {
                colorId = Utils.getResourceColor(mContext, UiResourceConstants.DISABLED);
            }
            mRemoteViews.setTextColor(R.id.left_climate_popup_sync_view, colorId);
        }
    }

    /**
     * @breif Method to update the Passenger temp details.
     */
    private void setUpDownArrow() {
        Integer upArrowDrawable = ClimatePopupUtil.getInstance().getTempUpArrow(mContext);
        Integer downArrowDrawable = ClimatePopupUtil.getInstance().getTempDownArrow(mContext);
        mRemoteViews.setImageViewResource(R.id.climate_popup_temp_up_arrow_view, upArrowDrawable);
        mRemoteViews.setImageViewResource(R.id.climate_popup_temp_down_arrow_view, downArrowDrawable);
    }

    /**
     * @breif Method to update the driver temp details.
     * @param progress Progress value.
     * @param climateStatus Current climate status
     */
    private void setDriverTemp(int progress, boolean climateStatus) throws OutOfRangeException {
        String tempString = ClimatePopupUtil.getInstance().getRelatedTemp(mContext, progress);
        if (ClimatePopupUtil.getInstance().getTempStateType() == HvacServiceInterfaceConstants.TemperatureType.AUTOMATIC
                && ClimatePopupUtil.getInstance().getValidDrvTemp() == HvacServiceInterfaceConstants.INVALID_VALUE) {
            tempString = UiResourceConstants.CF_TEXT_TEMP_DASH;
        } else {
            if (tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MAX)
                    || tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MIN)) {
                tempString = Utils.getStringResource(mContext, tempString);
            }
        }

        mRemoteViews.setTextViewText(R.id.left_climate_popup_temp_text, tempString);
        mRemoteViews.setProgressBar(R.id.left_climate_popup_seekbar,
                ClimatePopUpConstant.CLIMATE_TEMP_MAX_VALUE, progress, false);
        mRemoteViews.setBoolean(R.id.left_climate_popup_seekbar, "setEnabled", climateStatus);
    }

    /**
     * @breif Method to update the driver temp text visibility.
     */
    private void setTempTextVisible(boolean isVisible) {
        if (isVisible) {
            mRemoteViews.setViewVisibility(R.id.left_climate_popup_temp_text, View.VISIBLE);
        } else {
            mRemoteViews.setViewVisibility(R.id.left_climate_popup_temp_text, View.INVISIBLE);
        }
    }

    /**
     * @brief Method to get the temp progress update.
     */
    Bundle getDriverTempTextUpdate(int progress) throws OutOfRangeException {
        String tempString = ClimatePopupUtil.getInstance().getRelatedTemp(mContext, progress);
        if (tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MAX)
            || tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MIN)) {
            tempString = Utils.getStringResource(mContext, tempString);
        }
        Bundle strings = new Bundle();
        strings.putString(String.valueOf(R.id.left_climate_popup_temp_text), tempString);
        return strings;
    }

    /**
     * @brief Method to get the temp progress update.
     */
    Bundle getDriverTempProgressUpdate(int progress) throws OutOfRangeException {
        if (progress < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || progress > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SEVEN) {
            throw new OutOfRangeException("Temp range error : " + progress);
        }

        Bundle seekBar = new Bundle();
        seekBar.putInt(String.valueOf(R.id.left_climate_popup_seekbar), progress);
        return seekBar;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle getSyncStatusUpdate(int status) throws OutOfRangeException {
        if (status < HvacServiceInterfaceConstants.SyncStatus.OFF
            || status > HvacServiceInterfaceConstants.SyncStatus.ON) {
            throw new OutOfRangeException("Error on sync status : " + status);
        }
        int colorId;
        if (status == HvacServiceInterfaceConstants.SyncStatus.ON) {
            colorId = Utils.getResourceColor(mContext, UiResourceConstants.COLOR_SYNC_ACTIVE);
        } else {
            colorId = Utils.getResourceColor(mContext, UiResourceConstants.DISABLED);
        }
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.left_climate_popup_sync_view), colorId);
        return bundle;
    }

    /**
     * @brief Builder instance provider.
     */
    public static class Builder {

        /**
         * Instance for the context
         */
        private Context mContext;

        /**
         * Instance for the sync status.
         */
        private int mSyncStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver position
         */
        private int mDriverTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Boolean for Climate On/Off status
         */
        private boolean mClimateStatus = true;

        /**
         * Instance for popup type
         */
        private int mPopupType;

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
         * @param syncStatus set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setSyncStatus(int syncStatus) {
            this.mSyncStatus = syncStatus;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param climateStatus set sync value.
         * @return Class instance.
         */
        public Builder setClimateStatus(boolean climateStatus) {
            this.mClimateStatus = climateStatus;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param driverTemp set sync value.
         * @return Class instance.
         */
        public Builder setTemp(int driverTemp) {
            this.mDriverTemp = driverTemp;
            return this;
        }

        /**
         * @brief Method to set popupType
         * @param type : popup Type
         * @return Class instance
         */
        public Builder setPopupType(int type) {
            this.mPopupType = type;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DriverTempViewBuilder build() throws PopupBuilderException {
            return new DriverTempViewBuilder(this);
        }
    }

    /**
     * @breif Method to get the remote views.
     * @return Remote views.
     */
    RemoteViews getRemoteViews() {
        return mRemoteViews;
    }

}
