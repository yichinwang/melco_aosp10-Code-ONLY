/**
 * @file PassengerSeatViewBuilder.java
 * @brief This is class for the passenger seat view only.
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the driver details driver temp.
 */
class PassengerSeatViewBuilder extends ViewsConfiguration {

    /**
     * Instance of the Remote views.
     */
    private RemoteViews mRemoteView;

    /**
     * Instance of the context.
     */
    private Context mContext;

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
    private PassengerSeatViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteView = createDriverTempView(mContext, builder.mDriverPosition);
        mDriverside = ClimatePopupUtil.getInstance().getTempDriverSide();
        setPassengerHeatedText(builder.mHeatedStatus);
        setPassengerVentedText(builder.mVentedStatus);

        setHeatedSeatLevel(builder.mHeatedStatus);
        setVentedSeatLevel(builder.mVentedStatus);

        mSeatPosition = ClimatePopupUtil.getInstance().getDriverSide();
        setHeatedWheelSeatVisibility(builder);
        addClickDriverSeatView();
    }

    /**
     * @param context Current context.
     * @return Remote views.
     * @breif Method to create the Remote view for the driver and passenger.
     */
    private RemoteViews createDriverTempView(Context context, int side) {
        RemoteViews mViews;
        if (side == ComfortSeatServiceConstants.DriverSide.LEFT_SIDE) {
            mViews = new RemoteViews(context.getPackageName(), R.layout.passenger_seat_left_indicator_popup_view);
        } else {
            mViews = new RemoteViews(context.getPackageName(), R.layout.passenger_seat_popup_view);
        }
        return mViews;
    }

    /**
     * @brief Method to add the climate seat pop up.
     */
    private void addClickDriverSeatView() {

        /*
         * Passenger vented clicked.*/
        Intent psgVntSeatIntent = createActionIntent(mContext);
        psgVntSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.PSG_VENTED);
        PendingIntent psgVntSeatClicked = PendingIntent.getBroadcast(mContext, ClimatePopUpConstant
            .StatusPopUpRequestCode.PSG_VENTED, psgVntSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.passenger_vented_seat_control, psgVntSeatClicked);
        getmIntentList().add(psgVntSeatIntent);

        /*
         * Passenger heated clicked.*/
        Intent psgHeatedSeatIntent = createActionIntent(mContext);
        psgHeatedSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.PSG_HEATED);
        PendingIntent onPassengerHeatedSeatClicked = PendingIntent.getBroadcast(mContext, ClimatePopUpConstant
            .StatusPopUpRequestCode.PSG_HEATED, psgHeatedSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.passenger_heated_seat_control, onPassengerHeatedSeatClicked);
        getmIntentList().add(psgHeatedSeatIntent);

        /*
         *steering wheel clicked */
        Intent steeringWheelIntent = createActionIntent(mContext);
        steeringWheelIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL);
        PendingIntent heatedWheelClicked = PendingIntent
            .getBroadcast(mContext, ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL,
                steeringWheelIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mRemoteView.setOnClickPendingIntent(R.id.heated_wheal_seat_control, heatedWheelClicked);
        getmIntentList().add(steeringWheelIntent);

    }

    /**
     * @breif Method to create remote requested info.
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.passenger_vented_seat_control,
            R.id.passenger_heated_seat_control, R.id.heated_wheal_seat_control};
    }

    /**
     * @breif Method to set the passenger side on text.
     */
    private void setPassengerVentedText(int level) {
        String onText;
        boolean seatStatus;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT);
            }
        }
        mRemoteView.setTextViewText(R.id.passenger_vented_seat_name, onText);
        if (level <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || level == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {

            seatStatus = false;
        } else {
            seatStatus = true;
        }
        mRemoteView.setBoolean(R.id.passenger_vented_seat_name, "setEnabled", seatStatus);
    }

    /**
     * @breif Method to set the passenger side on text.
     */
    private void setPassengerHeatedText(int level) {
        String onText;
        boolean seatStatus;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT);
            }
        }
        mRemoteView.setTextViewText(R.id.passenger_heated_seat_name, onText);
        if (level <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || level == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStatus = false;
        } else {
            seatStatus = true;
        }
        mRemoteView.setBoolean(R.id.passenger_heated_seat_name, "setEnabled", seatStatus);
    }

    /**
     * @breif Method to update the driver temp details.
     * @param status status value.
     */
    private void setVentedSeatLevel(int status) throws OutOfRangeException {
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteView.setViewVisibility(R.id.passenger_vented_seat_control, View.GONE);
        } else {
            int bitmap = ClimatePopupUtil.getInstance().getPassengerVentedId(mContext, status);
            mRemoteView.setImageViewResource(R.id.passenger_vented_seat, bitmap);
            int indicatorBitmap = ClimatePopupUtil.getInstance().getPassengerVentedIndicatorId(mContext, status);
            mRemoteView.setImageViewResource(R.id.level_indicator_psg_vent, indicatorBitmap);
        }
    }

    /**
     * @breif Method to update the driver temp details.
     */
    private void setHeatedSeatLevel(int status) throws OutOfRangeException {
        TraceLog.entryLog();
        if (status == ClimatePopUpConstant.CLIMATE_FEATURE_NOT_AVAILABLE) {
            mRemoteView.setViewVisibility(R.id.passenger_heated_seat_control, View.GONE);
        } else {
            int bitmap = ClimatePopupUtil.getInstance().getPassengerHeatedId(mContext, status);
            mRemoteView.setImageViewResource(R.id.passenger_heated_seat, bitmap);
            int indicatorBitmap = ClimatePopupUtil.getInstance().getPassengerHeatedIndicatorId(mContext, status);
            mRemoteView.setImageViewResource(R.id.level_indicator_psg_heat, indicatorBitmap);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set the the heated wheel visibility.
     * @param builder Passenger seat view builder.
     */
    private void setHeatedWheelSeatVisibility(Builder builder) throws PopupBuilderException {

        if (mSeatPosition == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat_control, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_name, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.level_indicator_heated_wheel, View.INVISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat, View.INVISIBLE);
        } else {
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat_control, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_name, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.level_indicator_heated_wheel, View.VISIBLE);
            mRemoteView.setViewVisibility(R.id.heated_wheal_seat, View.VISIBLE);
            setHeatedWheelText(builder.mHeatedWheelStatus);
            setHeatedWheelLevel(builder.mHeatedWheelStatus);
        }
    }

    /**
     * @breif Method to set the heated wheel text.
     */
    private void setHeatedWheelText(int status) {
        String onText;
        if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
            onText = " ";
        } else {
            onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_STEERING);
        }
        mRemoteView.setTextViewText(R.id.heated_wheal_name, onText);
        int colorId;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {

            colorId = Utils.getResourceColor(mContext, UiResourceConstants.DISABLED);
        } else {
            colorId = Utils.getResourceColor(mContext, UiResourceConstants.COLOR_DEFAULT);
        }
        mRemoteView.setTextColor(R.id.heated_wheal_name, colorId);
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
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgVentedSeatLevel(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getPassengerVentedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.passenger_vented_seat), bitmap);
        bundle.putInt(String.valueOf(R.id.level_indicator_psg_vent), ClimatePopupUtil
            .getInstance().getPassengerVentedIndicatorId(mContext, status));
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgVentedTextSeatLevel(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        String onText;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_VENTED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT);
            }
        }
        bundle.putString(String.valueOf(R.id.passenger_vented_seat_name), onText);
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgVentedColorSeatLevel(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        boolean seatStaus;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStaus = false;
        } else {
            seatStaus = true;
        }
        bundle.putBoolean(String.valueOf(R.id.passenger_vented_seat_name), seatStaus);
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgHeatedSeatLevel(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getPassengerHeatedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.passenger_heated_seat), bitmap);
        bundle.putInt(String.valueOf(R.id.level_indicator_psg_heat), ClimatePopupUtil
            .getInstance().getPassengerHeatedIndicatorId(mContext, status));
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgHeatedTextSeatLevel(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        String onText;
        if (mDriverside == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT);
            }
        } else {
            if (ClimatePopupUtil.getInstance().isWlScreen(mContext)) {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_HEATED_SEAT);
            } else {
                onText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT);
            }
        }
        bundle.putString(String.valueOf(R.id.passenger_heated_seat_name), onText);
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgHeatedColorSeatLevel(int status) throws OutOfRangeException {
        Bundle bundle = new Bundle();
        boolean seatStaus;
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            seatStaus = false;
        } else {
            seatStaus = true;
        }
        bundle.putBoolean(String.valueOf(R.id.passenger_heated_seat_name), seatStaus);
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
         * Instance fo the context.
         */
        private Context mContext;

        /**
         * Instance fo the context.
         */
        private int mVentedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance fo the context.
         */
        private int mHeatedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance fo the status.
         */
        private int mVentedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance fo the status.
         */
        private int mHeatedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Driver position
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance for the driver index.
         */
        private int mHeatedWheelLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the heated wheel index.
         */
        private int mHeatedWheelStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
            this.mVentedLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param level set sync value.
         * @return Class instance.
         */
        public Builder setHeatedLevel(int level) {
            this.mHeatedLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setVentedStatus(int status) {
            this.mVentedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setHeatedStatus(int status) {
            this.mHeatedStatus = status;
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
        public Builder setHeatedWheelStatus(int status) {
            this.mHeatedWheelStatus = status;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public PassengerSeatViewBuilder build() throws PopupBuilderException {
            return new PassengerSeatViewBuilder(this);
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
