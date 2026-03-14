/**
 * @file DriverSeatViewBuilder.java
 * @brief This is class for the driver seat view only update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class to provide the popup view for driver seat.
 */
class DriverSeatViewBuilder extends ViewsConfiguration {

    /**
     * Instance of the Remote views.
     */
    private RemoteViews mRemoteView;

    /**
     * Instance of the context.
     */
    private Context mContext;
    /**
     * Instance of the steering wheel intent.
     */

    private Intent mSteeringWheelIntent;

    /**
     * Instance of the driver seat position.
     */
    private int mSeatPosition;

    /**
     * Instance of the driver seat position.
     */
    private int mDriverside;

    /**
     * @brief Default constructor.
     */
    private DriverSeatViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteView = createDriverTempView(mContext, builder.mDriverPosition);
        mDriverside = ClimatePopupUtil.getInstance().getTempDriverSide();

        setDriverVentedText(builder.mDrvVentedStatus);
        setDriverHeatedText(builder.mDrvHeatedStatus);

        setDriverVentedSeatLevel(builder.mDrvVentedStatus);
        setDriverHeatedSeatLevel(builder.mDrvHeatedStatus);
        mSeatPosition = ClimatePopupUtil.getInstance().getDriverSide();
        setHeatedWheelSeatVisibility(builder);

        addClickDriverSeatView();
        addClickHeatedWhealSeatView(builder.mHeatedWheelStatus);
    }

    /**
     * @param context Current context.
     * @return Remote views.
     * @breif Method to create the Remote view for the driver and passenger.
     */
    private RemoteViews createDriverTempView(Context context, int side) {
        RemoteViews mViews;
        if (side == ComfortSeatServiceConstants.DriverSide.LEFT_SIDE) {
            mViews = new RemoteViews(context.getPackageName(), R.layout.driver_seat_popup_view);
        } else {
            mViews = new RemoteViews(context.getPackageName(), R.layout.driver_seat_left_indicator_popup_view);
        }
        return mViews;
    }

    /**
     * @brief Method to add the climate seat pop up.
     */
    private void addClickDriverSeatView() {

        /*
         *driver vented clicked */
        Intent drvVntSeatIntent = createActionIntent(mContext);
        drvVntSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.DRV_VENTED_SEAT);
        PendingIntent drvVntSeatClicked = PendingIntent
            .getBroadcast(mContext.getApplicationContext(), ClimatePopUpConstant
                    .StatusPopUpRequestCode.DRV_VENTED_SEAT,
                drvVntSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.driver_vented_seat_control, drvVntSeatClicked);
        getmIntentList().add(drvVntSeatIntent);

        /*
         *driver heated clicked */
        Intent drvHeatedSeatIntent = createActionIntent(mContext);
        drvHeatedSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.DRV_HEATED_SEAT);
        PendingIntent drvHeatedSeatClicked = PendingIntent
            .getBroadcast(mContext, ClimatePopUpConstant.StatusPopUpRequestCode.DRV_HEATED_SEAT,
                drvHeatedSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.driver_heated_seat_control, drvHeatedSeatClicked);
        getmIntentList().add(drvHeatedSeatIntent);

    }

    /**
     * @brief Method to add the climate seat pop up.
     */
    private void addClickHeatedWhealSeatView(int status) {
        /*
         *steering wheel clicked */
        mSteeringWheelIntent = createActionIntent(mContext);
        mSteeringWheelIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL);
        mSteeringWheelIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
                status);
        PendingIntent heatedWheelClicked = PendingIntent
                .getBroadcast(mContext, ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL,
                        mSteeringWheelIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.heated_wheal_seat_control, heatedWheelClicked);
        getmIntentList().add(mSteeringWheelIntent);

    }

    /**
     * @breif Method to create remote requested info.
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.driver_vented_seat_control, R.id.driver_heated_seat_control,
            R.id.heated_wheal_seat_control};
    }

    /**
     * @breif Method to set the driver side on text.
     */
    private void setDriverVentedText(int status) {
        String onText;
        boolean seatStatus;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT);
            }
        }
        mRemoteView.setTextViewText(R.id.driver_vented_seat_name, onText);
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {

            seatStatus = false;
        } else {
            seatStatus = true;
        }
        mRemoteView.setBoolean(R.id.driver_vented_seat_name, "setEnabled", seatStatus);
    }

    /**
     * @breif Method to set the driver side on text.
     */
    private void setDriverHeatedText(int status) {
        String onText;
        boolean seatStatus;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT);
            }
        }
        mRemoteView.setTextViewText(R.id.driver_heated_seat_name, onText);
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStatus = false;
        } else {
            seatStatus = true;
        }
        mRemoteView.setBoolean(R.id.driver_heated_seat_name, "setEnabled", seatStatus);
    }

    /**
     * @breif Method to set the driver side on text.
     */
    private void setHeatedWhealText(int status) {
        String onText;
        boolean seatStatus;
        if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
            onText = " ";
        } else {
            onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_STEERING);
        }
        mRemoteView.setTextViewText(R.id.heated_wheal_name, onText);
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {

            seatStatus = false;
        } else {
            seatStatus = true;
        }
        mRemoteView.setBoolean(R.id.heated_wheal_name, "setEnabled", seatStatus);
    }

    /**
     * @brief Method to set the vented seat icon
     */
    private void setDriverVentedSeatLevel(int status) throws OutOfRangeException {
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteView.setViewVisibility(R.id.driver_vented_seat_control, View.GONE);
        } else {
            int bitmap = ClimatePopupUtil.getInstance().getDriverVentedId(mContext, status);
            mRemoteView.setImageViewResource(R.id.driver_vented_seat, bitmap);
            int indicatorBitmap = ClimatePopupUtil.getInstance().getDriverVentedIndicatorId(mContext, status);
            mRemoteView.setImageViewResource(R.id.level_indicator_drv_vent, indicatorBitmap);

        }
    }

    /**
     * @brief Method to set the heated seat icon
     */
    private void setDriverHeatedSeatLevel(int status) throws OutOfRangeException {
        TraceLog.entryLog();
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteView.setViewVisibility(R.id.driver_heated_seat_control, View.GONE);
        } else {
            int bitmap = ClimatePopupUtil.getInstance().getDriverHeatedId(mContext, status);
            mRemoteView.setImageViewResource(R.id.driver_heated_seat, bitmap);
            int indicatorBitmap = ClimatePopupUtil.getInstance().getDriverHeatedIndicatorId(mContext, status);
            mRemoteView.setImageViewResource(R.id.level_indicator_drv_heat, indicatorBitmap);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the heated wheel icon
     */
    private void setHeatedWheelLevel(int status) throws OutOfRangeException {
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat_control, View.GONE);
        } else {
            int bitmap = ClimatePopupUtil.getInstance().getHeatedWheelId(mContext, status);
            mRemoteView.setImageViewResource(R.id.heated_wheal_seat, bitmap);
            int indicatorBitmap = ClimatePopupUtil.getInstance().getHeatedWheelIndicatorId(mContext, status);
            mRemoteView.setImageViewResource(R.id.level_indicator_heated_wheel, indicatorBitmap);
        }
    }

    /**
     * @breif Method to set the the heated wheel visibility.
     * @param builder Passenger seat view builder.
     */
    private void setHeatedWheelSeatVisibility(Builder builder) throws PopupBuilderException {
        if (mSeatPosition == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat_control, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_name, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.level_indicator_heated_wheel, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat, View.VISIBLE);
            setHeatedWhealText(builder.mHeatedWheelStatus);
            setHeatedWheelLevel(builder.mHeatedWheelStatus);
        } else {
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat_control, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_name, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.level_indicator_heated_wheel, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat, View.INVISIBLE);
        }
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateDriverVentedSeatStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getDriverVentedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_vented_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance()
            .getDriverVentedIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.level_indicator_drv_vent), indicatorBitmap);
        return bundle;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateDriverVentedSeatColorStatus(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        boolean seatStatus;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStatus = false;
        } else {
            seatStatus = true;
        }
        bundle.putBoolean(String.valueOf(R.id.driver_vented_seat_name), seatStatus);
        return bundle;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateDriverVentedSeatTextStatus(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        String onText;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT);
            }
        }
        bundle.putString(String.valueOf(R.id.driver_vented_seat_name), onText);
        return bundle;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateDriverHeatedSeatStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getDriverHeatedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_heated_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance()
            .getDriverHeatedIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.level_indicator_drv_heat), indicatorBitmap);
        return bundle;
    }

    Bundle updateDriverHeatedSeatColorStatus(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        boolean seatStatus;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {

            seatStatus = false;
        } else {
            seatStatus = true;
        }
        bundle.putBoolean(String.valueOf(R.id.driver_heated_seat_name), seatStatus);
        return bundle;
    }

    Bundle updateDriverHeatedSeaTextStatus(int status) throws OutOfRangeException {
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "status " + status);
        Bundle bundle = new Bundle();
        String onText;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT);
            }
        }
        bundle.putString(String.valueOf(R.id.driver_heated_seat_name), onText);
        return bundle;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateHeatedWheelStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getHeatedWheelId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.heated_wheal_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance().getHeatedWheelIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.level_indicator_heated_wheel), indicatorBitmap);
        List<Intent> intentList = getmIntentList();
        intentList.remove(mSteeringWheelIntent);
        mSteeringWheelIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
                status);
        intentList.add(mSteeringWheelIntent);
        return bundle;
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateHeatedWheelTextColorStatus(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        boolean seatStatus;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStatus = false;
        } else {
            seatStatus = true;
        }
        bundle.putBoolean(String.valueOf(R.id.heated_wheal_name), seatStatus);
        return bundle;
    }


    /**
     * @breif Method to update the driver temp details.
     * @param status Progress value.
     */
    Bundle updateHeatedWheelTextStatus(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        String onText;
        if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
            onText = " ";
        } else {
            onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_STEERING);
        }
        bundle.putString(String.valueOf(R.id.heated_wheal_name), onText);
        return bundle;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance for the context
         */
        private Context mContext;

        /**
         * Instance for the driver index.
         */
        private int mDrvVentedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mDrvHeatedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mHeatedWheelLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mDrvVentedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mDrvHeatedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mHeatedWheelStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Driver position
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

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
         * @param level set sync value.
         * @return Class instance.
         */
        public Builder setVentedLevel(int level) {
            this.mDrvVentedLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param level set sync value.
         * @return Class instance.
         */
        public Builder setHeatedLevel(int level) {
            this.mDrvHeatedLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param heatedWheelLevel set sync value.
         * @return Class instance.
         */
        public Builder setHeatedWheelLevel(int heatedWheelLevel) {
            this.mHeatedWheelLevel = heatedWheelLevel;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setVentedStatus(int status) {
            this.mDrvVentedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setHeatedStatus(int status) {
            this.mDrvHeatedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setHeatedWheelStatus(int status) {
            this.mHeatedWheelStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param position Driver position
         * @return Class instance.
         */
        public Builder setDriverPosition(int position) {
            this.mDriverPosition = position;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DriverSeatViewBuilder build() throws PopupBuilderException {
            return new DriverSeatViewBuilder(this);
        }
    }

    /**
     * @brief Method to get Remote view.
     * @return Remote views.
     */
    public RemoteViews getRemoteView() {
        return mRemoteView;
    }
}