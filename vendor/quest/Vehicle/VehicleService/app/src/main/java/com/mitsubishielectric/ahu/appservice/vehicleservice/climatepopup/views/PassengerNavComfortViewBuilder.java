/**
 * @file      PassengerNavComfortViewBuilder.java
 * @brief     This is constant class for comfort related pop up and handling from it.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Method to get the popup details for comfort.
 */
public class PassengerNavComfortViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    private RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    private Context mContext;


    /**
     * Instance of the points
     */
    private Point mPoint;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Default constructor.
     */
    private PassengerNavComfortViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(mContext, builder.mDriverPosition);
        setType(builder.mType, builder.mLevel);
        addClickPassengerView(builder.mType);
        mPoint = createPoint(mContext, builder.mDriverPosition, builder.mType, builder.mAppStatus);
        handleDotLevel(builder.mLevel);
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverTempView(Context context, int side) {
        RemoteViews mViews;
        if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
            if (side == ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE) {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_left_heated_popup_cover);
            } else {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_right_heated_popup_cover);
            }
        } else {
            if (side == ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE) {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_left_heated_popup);
            } else {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_right_heated_popup);
            }
        }
        return mViews;
    }

    /**
     * @breif Method to set the type of the builder*/
    private void setType(int type, int status) throws OutOfRangeException {
        if (type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED) {
            if (ClimatePopupUtil.getInstance().getTempDriverSide()
                    == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT));
            } else {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT));
            }
            int maxLevel = ComfortSeatServiceManager.getInstance()
                    .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int bitmap = ClimatePopupUtil.getInstance().getPassengerHeatedId(mContext, status);
            int indicator = ClimatePopupUtil.getInstance().getPassengerHeatedIndicatorId(mContext, status);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat, bitmap);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat_indicator, indicator);
            mRemoteViews.setTextViewText(R.id.seat_level, setLevelText(status, maxLevel, type));
            if (isEightPointFourVariants()) {
                mRemoteViews.setTextColor(R.id.seat_level, Utils.getResourceColor(mContext,
                        UiResourceConstants.COLOR_DRV_PASS_NAV_POPUP_HEATED_COLOR));
            }
        } else if (type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED) {
            if (ClimatePopupUtil.getInstance().getTempDriverSide()
                    == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT));
            } else {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT));
            }
            int maxLevel = ComfortSeatServiceManager.getInstance()
                    .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
            int bitmap = ClimatePopupUtil.getInstance().getPassengerVentedId(mContext, status);
            int indicator = ClimatePopupUtil.getInstance().getPassengerVentedIndicatorId(mContext, status);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat, bitmap);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat_indicator, indicator);
            mRemoteViews.setTextViewText(R.id.seat_level, setLevelText(status, maxLevel, type));
            if (isEightPointFourVariants()) {
                mRemoteViews.setTextColor(R.id.seat_level, Utils.getResourceColor(mContext,
                        UiResourceConstants.COLOR_DRV_PASS_NAV_POPUP_VENTED_COLOR));
            }
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, "Type for popup not handled " + type);
        }

    }

    /**
     * @breif Method to check EightPointFourVariants
     */
    private boolean isEightPointFourVariants() {
        boolean mIsEightPointFour = false;
        if (ScreenConfig.getInstance().isEightPointFourInch()
                || ScreenConfig.getInstance().isTenPointOneInchL()) {
            mIsEightPointFour = true;
        }
        return mIsEightPointFour;
    }

    /**
     * @brief Method to add the climate seat pop up.
     */
    private void addClickPassengerView(int type) {
        if (type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED) {
            Intent psgHeatedSeatIntent = createActionIntent(mContext);
            psgHeatedSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.PSG_HEATED);
            PendingIntent onPassengerHeatedSeatClicked = PendingIntent.getBroadcast(mContext, ClimatePopUpConstant
                    .StatusPopUpRequestCode.PSG_HEATED, psgHeatedSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViews.setOnClickPendingIntent(R.id.driver_mode_seat_container, onPassengerHeatedSeatClicked);
            getmIntentList().add(psgHeatedSeatIntent);
        } else {
            Intent psgVntSeatIntent = createActionIntent(mContext);
            psgVntSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.PSG_VENTED);
            PendingIntent psgVntSeatClicked = PendingIntent.getBroadcast(mContext, ClimatePopUpConstant
                    .StatusPopUpRequestCode.PSG_VENTED, psgVntSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViews.setOnClickPendingIntent(R.id.driver_mode_seat_container, psgVntSeatClicked);
            getmIntentList().add(psgVntSeatIntent);
        }
    }

    /**
     * @breif Method to get the data string details.
     * @param status Current status status.
     * @param type Current value type
     * @return String data.
     */
    private String setLevelText(int status, int maxLevel, int type) throws OutOfRangeException {
        if (!checkValidMode(status, maxLevel)) {
            throw new OutOfRangeException("Error on the max option available :" + maxLevel);
        }
        String data;
        if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            data = getTagLevelThree(status);
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            data = getTagLevelTwo(status);
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            data = getTagLevelOne(status, type);
        } else {
            data = "";
        }
        return data;
    }

    /**
     * @brief Method to get the heated seat level three details.
     * @param status Current status value.
     * @return Status text.
     */
    private String getTagLevelThree(int status) {
        String data;
        if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            data = "Low";
        } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            data = "Mid";
        } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            data = "Hi";
        } else {
            data = "Off";
        }
        return data;
    }

    /**
     * @brief Method to get the heated seat level two details.
     * @param status Current status value.
     * @return Status text.
     */
    private String getTagLevelTwo(int status) {
        String data;
        if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            data = "Low";
        } else if (status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            data = "Hi";
        } else {
            data = "Off";
        }
        return data;
    }

    /**
     * @brief Method to get the heated seat level one details.
     * @param status Current status value.
     * @param type Current value type
     * @return Status text.
     */
    private String getTagLevelOne(int status, int type) {
        String data;
        if ((type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED
                && status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE)
                || (type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED
                && status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE)
                || (type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                && status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE)) {
            data = "On";
        } else {
            data = "Off";
        }
        return data;
    }

    /**
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *        Because the option available for the max available option is 3,this will work for the
     *        as usal.
     *        For level less then, The max mode is always we get as 3 and we have
     *        max image option is less then 3.
     * @param status current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     */
    private boolean checkValidMode(int status, int maxLevel) {
        boolean isValid;
        if (status < ClimatePopUpConstant.DEFAULT_LEVEL_POSITION
                || status > ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE) {
            isValid = false;
        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE
                || maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_ONE) {
            isValid = true;

        } else if (maxLevel == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO) {
            isValid = status != ComfortSeatInterfaceConstants.SeatLevel.LEVEL_TWO;

        } else {
            isValid = false;
        }
        return isValid;
    }

    /**
     * @breif Method to handle dot level
     * @param level int current level
     */
    private void handleDotLevel(int level) {
        if (level == 1) {
            mRemoteViews.setViewVisibility(R.id.indication_level_3, View.INVISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_2, View.INVISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_1, View.VISIBLE);
        } else if (level == 2) {
            mRemoteViews.setViewVisibility(R.id.indication_level_3, View.INVISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_2, View.VISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_1, View.VISIBLE);
        } else if (level == 3) {
            mRemoteViews.setViewVisibility(R.id.indication_level_3, View.VISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_2, View.VISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_1, View.VISIBLE);
        } else {
            mRemoteViews.setViewVisibility(R.id.indication_level_3, View.INVISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_2, View.INVISIBLE);
            mRemoteViews.setViewVisibility(R.id.indication_level_1, View.INVISIBLE);
        }
    }

    /**
     * @breif Method to create the points for the view
     *        according to the driver position.
     */
    private Point createPoint(Context context, int driverSide, int type, boolean appStatus) {
        Point point;
        if (driverSide == ComfortSeatServiceConstants.DriverSide.RIGHT_SIDE) {
            point = ClimatePopupUtil.getInstance()
                    .leftControlPopupPosition(context, type, appStatus);
        } else if (type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED && !appStatus) {
            point = ClimatePopupUtil.getInstance()
                    .leftControlPopupPosition(context, type, appStatus);
        } else {
            point = ClimatePopupUtil.getInstance()
                    .rightControlPopupPosition(context, type, appStatus);
        }
        return point;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgVentedSeatLevel(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getPassengerVentedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_mode_seat), bitmap);
        bundle.putInt(String.valueOf(R.id.driver_mode_seat_indicator), ClimatePopupUtil
                .getInstance().getPassengerVentedIndicatorId(mContext, status));
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     * @param type Type
     */
    Bundle updatePsgVentedSeatTextLevel(int status, int type) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance()
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        String levelStr = setLevelText(status, maxLevel, type);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.seat_level), levelStr);
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     */
    Bundle updatePsgHeatedSeatLevel(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getPassengerHeatedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_mode_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance()
                    .getPassengerHeatedIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.driver_mode_seat_indicator), indicatorBitmap);
        return bundle;
    }

    /**
     * @breif Method to update the passenger temp details.
     * @param status Progress value.
     * @param type Type
     */
    Bundle updatePsgHeatedSeatTextLevel(int status, int type) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance()
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.PASS);
        String levelStr = setLevelText(status, maxLevel, type);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.seat_level), levelStr);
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
         * Instance for the change index.
         */
        private int mType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance for the driver index.
         */
        private int mLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Driver position
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the climate app status.
         */
        private boolean mAppStatus = false;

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
        public Builder setLevel(int level) {
            this.mLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param type set sync value.
         * @return Class instance.
         */
        public Builder setType(int type) {
            this.mType = type;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param seatPosition set sync value.
         * @return Class instance.
         */
        public Builder setDrvPosition(int seatPosition) {
            this.mDriverPosition = seatPosition;
            return this;
        }

        /**
         * @breif Method to set the app status.
         * @param isFront Method is in front or not.
         * @return Class instance.
         */
        public Builder setAppState(boolean isFront) {
            this.mAppStatus = isFront;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public PassengerNavComfortViewBuilder build() throws PopupBuilderException {
            return new PassengerNavComfortViewBuilder(this);
        }
    }

    /**
     * @brief Method to get Remote view.
     * @return Remote views.
     */
    public RemoteViews getRemoteView() {
        return mRemoteViews;
    }

    /**
     * @breif Method to get the view position of the popup.
     * @return Points value.
     */
    Point getViewPosition() {
        return mPoint;
    }
}
