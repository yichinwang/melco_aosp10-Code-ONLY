/**
 * @file      DriverNavComfortViewBuilder.java
 * @brief     This is class for climate blower mode view for the data update.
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
 * @breif Class to provide the left comfort heated icon.
 */
class DriverNavComfortViewBuilder extends ViewsConfiguration {

    /**
     * Constant for Message Type not handled
     */
    private static final String TYPE_NOT_HANDLED = "Type not handled ";

    /**
     * Instance of remote view.
     */
    private RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    private Context mContext;

    /**
     * Method to the Point.
     */
    private Point mPoint;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Default constructor.
     */
    private DriverNavComfortViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(mContext, builder.mDriverPosition, builder.mType, builder.mAppStatus);
        setType(builder.mType, builder.mLevel);
        addClickDriverSeatView(builder.mType);
        mPoint = createPoint(mContext, builder.mDriverPosition, builder.mType, builder.mAppStatus);
        handleDotLevel(builder.mLevel);
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @param side Current driver side.
     * @param type Current value type.
     * @param appStatus Current App status in foreground/background.
     * @return Remote views.
     */
    private RemoteViews createDriverTempView(Context context, int side, int type, boolean appStatus) {
        RemoteViews mViews;
        if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
            if (side == ComfortSeatServiceConstants.DriverSide.LEFT_SIDE
                || (type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED && !appStatus)) {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_left_heated_popup_cover);
            } else {
                mViews = new RemoteViews(context.getPackageName(), R.layout.comfort_right_heated_popup_cover);
            }
        } else {
            if (side == ComfortSeatServiceConstants.DriverSide.LEFT_SIDE
                || (type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED && !appStatus)) {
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
        if (type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED) {
            if (ClimatePopupUtil.getInstance().getTempDriverSide()
                    == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_DRIVER_HEATED_SEAT));
            } else {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_PASSENGER_HEATED_SEAT));
            }
            if (isEightPointFourVariants()) {
                mRemoteViews.setTextColor(R.id.seat_level, Utils.getResourceColor(mContext,
                        UiResourceConstants.COLOR_DRV_PASS_NAV_POPUP_HEATED_COLOR));
            }
            int maxLevel = ComfortSeatServiceManager.getInstance()
                .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int bitmap = ClimatePopupUtil.getInstance().getDriverHeatedId(mContext, status);
            int indicator = ClimatePopupUtil.getInstance().getDriverHeatedIndicatorId(mContext, status);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat, bitmap);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat_indicator, indicator);
            mRemoteViews.setTextViewText(R.id.seat_level, setLevelText(status, maxLevel, type));

        } else if (type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED) {
            if (ClimatePopupUtil.getInstance().getTempDriverSide()
                    == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_DRIVER_VENTED_SEAT));
            } else {
                mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                        UiResourceConstants.CF_TEXT_PASSENGER_VENTED_SEAT));
            }
            if (isEightPointFourVariants()) {
                mRemoteViews.setTextColor(R.id.seat_level, Utils.getResourceColor(mContext,
                        UiResourceConstants.COLOR_DRV_PASS_NAV_POPUP_VENTED_COLOR));
            }
            int maxLevel = ComfortSeatServiceManager.getInstance()
                .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
            int bitmap = ClimatePopupUtil.getInstance().getDriverVentedId(mContext, status);
            int indicator = ClimatePopupUtil.getInstance().getDriverVentedIndicatorId(mContext, status);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat, bitmap);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat_indicator, indicator);
            mRemoteViews.setTextViewText(R.id.seat_level, setLevelText(status, maxLevel, type));

        } else if (type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED) {
            mRemoteViews.setTextViewText(R.id.seat_option, Utils.getStringResource(mContext,
                    UiResourceConstants.CF_TEXT_HEATED_STEERING));
            if (isEightPointFourVariants()) {
                mRemoteViews.setTextColor(R.id.seat_level, Utils.getResourceColor(mContext,
                        UiResourceConstants.COLOR_DRV_PASS_NAV_POPUP_HEATED_COLOR));
            }
            int maxLevel = ComfortSeatServiceManager.getInstance().getHeatedSteeringWheelLevel();
            int bitmap = ClimatePopupUtil.getInstance().getHeatedWheelId(mContext, status);
            int indicator = ClimatePopupUtil.getInstance().getHeatedWheelIndicatorId(mContext, status);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat, bitmap);
            mRemoteViews.setImageViewResource(R.id.driver_mode_seat_indicator, indicator);
            mRemoteViews.setTextViewText(R.id.seat_level, setLevelText(status, maxLevel, type));

        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, TYPE_NOT_HANDLED + type);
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
    private void addClickDriverSeatView(int type) {
        if (type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED) {
            Intent drvHeatedSeatIntent = createActionIntent(mContext);
            drvHeatedSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.DRV_HEATED_SEAT);
            PendingIntent drvHeatedSeatClicked = PendingIntent
                .getBroadcast(mContext, ClimatePopUpConstant.StatusPopUpRequestCode.DRV_HEATED_SEAT,
                    drvHeatedSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViews.setOnClickPendingIntent(R.id.driver_mode_seat_container, drvHeatedSeatClicked);
            getmIntentList().add(drvHeatedSeatIntent);
        } else if (type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED) {
            Intent drvVntSeatIntent = createActionIntent(mContext);
            drvVntSeatIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.DRV_VENTED_SEAT);
            PendingIntent drvVntSeatClicked = PendingIntent
                .getBroadcast(mContext.getApplicationContext(), ClimatePopUpConstant
                        .StatusPopUpRequestCode.DRV_VENTED_SEAT,
                    drvVntSeatIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViews.setOnClickPendingIntent(R.id.driver_mode_seat_container, drvVntSeatClicked);
            getmIntentList().add(drvVntSeatIntent);
        } else {
            Intent steeringWheelIntent = createActionIntent(mContext);
            steeringWheelIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL);
            PendingIntent heatedWheelClicked = PendingIntent
                .getBroadcast(mContext, ClimatePopUpConstant.StatusPopUpRequestCode.HEATED_WHEEL,
                    steeringWheelIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mRemoteViews.setOnClickPendingIntent(R.id.driver_mode_seat_container, heatedWheelClicked);
            getmIntentList().add(steeringWheelIntent);
        }
    }


    /**
     * @param status Current status status.
     * @return String data.
     * @breif Method to get the data string details.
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
     * @param status Current status value.
     * @return Status text.
     * @brief Method to get the heated seat level three details.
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
     * @param status Current status value.
     * @return Status text.
     * @brief Method to get the heated seat level two details.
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
     * @param status Current status value.
     * @param type type
     * @return Status text.
     * @brief Method to get the heated seat level one details.
     */
    private String getTagLevelOne(int status, int type) {
        String data;
        if ((type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
            && status == ComfortSeatInterfaceConstants.SeatLevel.LEVEL_THREE)
            || (type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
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
     * @param status   current status.
     * @param maxLevel Current max level for the button.
     * @return Seat image mode.
     * @brief Method to map the high level option when there is max available option is lss then 3.
     *     Because the option available for the max available option is 3,this will work for the
     *     as usal.
     *     For level less then, The max mode is always we get as 3 and we have
     *     max image option is less then 3.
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
     * @param level int current level
     * @breif Method to handle dot level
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
     *     according to the driver position.
     */
    private Point createPoint(Context context, int driverSide, int type, boolean appStatus) {
        Point point;
        if (driverSide == ComfortSeatServiceConstants.DriverSide.LEFT_SIDE) {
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
     * @param status Progress value.
     * @breif Method to update the driver temp details.
     */
    Bundle updateDriverVentedSeatStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getDriverVentedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_mode_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance()
            .getDriverVentedIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.driver_mode_seat_indicator), indicatorBitmap);
        return bundle;
    }

    /**
     * @param status Progress value.
     * @param type   Type
     * @breif Method to update the driver temp details.
     */
    Bundle updateDriverVentedSeatTextStatus(int status, int type) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance()
            .getVentedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        String levelStr = setLevelText(status, maxLevel, type);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.seat_level), levelStr);
        return bundle;
    }

    /**
     * @param status Progress value.
     * @breif Method to update the driver temp details.
     */
    Bundle updateDriverHeatedSeatStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getDriverHeatedId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_mode_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance()
            .getDriverHeatedIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.driver_mode_seat_indicator), indicatorBitmap);
        return bundle;
    }

    /**
     * @param status Progress value.
     * @param type : type
     * @breif Method to update the driver temp details.
     */
    Bundle updateDriverHeatedSeatTextStatus(int status, int type) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance()
            .getHeatedSeatLevel(ComfortSeatInterfaceConstants.SeatPosition.DRIVER);
        String levelStr = setLevelText(status, maxLevel, type);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.seat_level), levelStr);
        return bundle;
    }

    /**
     * @param status Progress value.
     * @breif Method to update the driver temp details.
     */
    Bundle updateHeatedWheelStatus(int status) throws OutOfRangeException {
        int bitmap = ClimatePopupUtil.getInstance().getHeatedWheelId(mContext, status);
        Bundle bundle = new Bundle();
        bundle.putInt(String.valueOf(R.id.driver_mode_seat), bitmap);
        int indicatorBitmap = ClimatePopupUtil.getInstance().getHeatedWheelIndicatorId(mContext, status);
        bundle.putInt(String.valueOf(R.id.driver_mode_seat_indicator), indicatorBitmap);
        return bundle;
    }

    /**
     * @param status Progress value.
     * @breif Method to update the driver temp details.
     */
    Bundle updateHeatedWheelTextStatus(int status, int type) throws OutOfRangeException {
        int maxLevel = ComfortSeatServiceManager.getInstance()
            .getHeatedSteeringWheelLevel();
        String levelStr = setLevelText(status, maxLevel, type);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.seat_level), levelStr);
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
         * Default constructor
         */
        private Builder(Context context) {
            this.mContext = context;
        }

        /**
         * @return Class instance.
         * @brief Method to provide the default instance.
         */
        public static Builder newInstance(Context context) {
            return new Builder(context);
        }

        /**
         * @param level set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setLevel(int level) {
            this.mLevel = level;
            return this;
        }

        /**
         * @param type set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setType(int type) {
            this.mType = type;
            return this;
        }

        /**
         * @param seatPosition set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setDrvPosition(int seatPosition) {
            this.mDriverPosition = seatPosition;
            return this;
        }

        /**
         * @param isFront Method is in front or not.
         * @return Class instance.
         * @breif Method to set the app status.
         */
        public Builder setAppState(boolean isFront) {
            this.mAppStatus = isFront;
            return this;
        }

        /**
         * @return Class instance.
         * @brief Method to build the instance of the required class.
         */
        public DriverNavComfortViewBuilder build() throws PopupBuilderException {
            return new DriverNavComfortViewBuilder(this);
        }
    }

    /**
     * @return Remote views.
     * @brief Method to get Remote view.
     */
    public RemoteViews getRemoteView() {
        return mRemoteViews;
    }

    /**
     * @return Points value.
     * @breif Method to get the view position of the popup.
     */
    Point getViewPosition() {
        return mPoint;
    }
}
