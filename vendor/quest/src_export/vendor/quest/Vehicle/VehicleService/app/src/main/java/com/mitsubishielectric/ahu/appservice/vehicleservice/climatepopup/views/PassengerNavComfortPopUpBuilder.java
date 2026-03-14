/**
 * @file PassengerNavComfortPopUpBuilder.java
 * @brief This is constant class for comfort related pop up and handling from it.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ISeatLevelTextUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Method to get the popup details for comfort.
 */
public class PassengerNavComfortPopUpBuilder extends PopupConfiguration implements IComfortPsgHeatedUpdater,
    IComfortPsgVentedUpdater, ISeatLevelTextUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * Instance of the lsit.
     */
    private ArrayList<Intent> mList;

    /**
     * Instance of the viw builder.
     */
    private PassengerNavComfortViewBuilder mViewBuilder;

    /**
     * Instance of the viw type.
     */
    private int mType;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Default constructor.
     */
    private PassengerNavComfortPopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, ClimatePopUpConstant.PopupDisplayType.STATUS_POPUP,
                ClimatePopUpConstant.PopupType.DRIVER_TEMP_SEAT,
                ClimatePopUpConstant.PopupId.PSG_NAV_COMFORT);
        mList = new ArrayList<>();
        mContext = builder.mContext;
        mType = builder.mType;
        createComfortPopupView(builder.mDriverPosition, builder.mType,
            builder.mLevel, builder.mClimateAppStatus);
        mReqInfo = addDefaultReqInfo();

        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
    }

    /**
     * @param driverSide Current driver side.
     * @param type       Type of the view.
     * @param level      Int level.
     * @throws PopupBuilderException Pop exception.
     * @breif Method to create the view details.
     */
    private void createComfortPopupView(int driverSide, int type,
                                        int level, boolean isAppFront) throws PopupBuilderException {
        mViewBuilder = PassengerNavComfortViewBuilder.Builder
            .newInstance(mContext)
            .setDrvPosition(driverSide)
            .setType(type)
            .setAppState(isAppFront)
            .setLevel(level).build();
    }

    /**
     * @breif Method to create request data.
     */
    private ExtPopupReqInfo addDefaultReqInfo() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
            .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
            .setContent(mViewBuilder.getRemoteView())
            .setDisplayPosition(mViewBuilder.getViewPosition(), true)
            .setUserOperation(true);
        return reqInfo;
    }

    /**
     * @param point Current popup view position.
     * @brief Method to update the display points.
     */
    private void updatePosition(Point point) {
        mReqInfo.setDisplayPosition(point, true);
    }

    /**
     * @brief Method to update the display points.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        return type == mType;
    }

    /**
     * @brief Method to update the display points.
     */
    @Override
    public ExtPopupReqInfo getReqInfo() {
        return mReqInfo;
    }

    /**
     * @brief Method to update the display points.
     */
    @Override
    public List<Intent> getIntentList() {
        mList.addAll(mViewBuilder.getmIntentList());
        return (List<Intent>) mList.clone();
    }

    /**
     * @return Remote view.
     * @breif Method to get the remote view details.
     */
    public RemoteViews getRemoteView() {
        return mViewBuilder.getRemoteView();
    }

    /**
     * @param level status level.
     * @brief Method to update the vented seat level.
     */
    @Override
    public Bundle updatePassengerHeatedSeat(int level) {
        Bundle bundle;
        if (isSupportedValueType(ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED)) {
            try {
                bundle = mViewBuilder.updatePsgHeatedSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR,
                    e.getMessage());
                bundle = null;
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        } else {
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedTextSeat(int level) {
        return null;
    }

    @Override
    public Bundle updatePassengerHeatedColorSeat(int level) {
        return null;
    }

    /**
     * @param level status level.
     * @brief Method to update the vented seat level.
     */
    @Override
    public Bundle updatePassengerVentedSeat(int level) {
        Bundle bundle;
        if (isSupportedValueType(ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED)) {
            try {
                bundle = mViewBuilder.updatePsgVentedSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
                bundle = null;
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        } else {
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedTextSeat(int level) {
        return null;
    }

    @Override
    public Bundle updatePassengerVentedColorSeat(int level) {
        return null;
    }

    /**
     * @param level status level.
     * @return Current level.
     * @breif Method to update the level text status.
     */
    @Override
    public Bundle updateSeatLevelText(int level) {
        Bundle bundle;
        try {
            if (isSupportedValueType(ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED)) {
                bundle = mViewBuilder.updatePsgHeatedSeatTextLevel(level,
                    ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED);
            } else if (isSupportedValueType(ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED)) {
                bundle = mViewBuilder.updatePsgVentedSeatTextLevel(level,
                    ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            bundle = null;
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
        }
        return bundle;
    }

    /**
     * @return Position.
     * @brief Method to get the position.
     */
    @Override
    public Point getDisplayPosition() {
        return mViewBuilder.getViewPosition();
    }

    /**
     * @return Position.
     * @brief Method to get the position.
     */
    @Override
    public int getPopUpHeight() {
        int popupHeight;
        if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
            popupHeight = (int) mContext.getResources()
                    .getDimension(R.dimen.seats_popup_height);
        } else {
            popupHeight = (int) mContext.getResources()
                    .getDimension(R.dimen.comfort_left_seat_popup_height);
        }
        return popupHeight;
    }

    /**
     * @return Position.
     * @brief Method to get the position.
     */
    @Override
    public int getPopUpWidth() {
        int popupWidth;
        if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
            popupWidth =  (int) mContext.getResources()
                    .getDimension(R.dimen.seats_popup_width);
        } else {
            popupWidth = (int) mContext.getResources()
                    .getDimension(R.dimen.comfort_left_seat_popup_width);
        }
        return popupWidth;
    }

    /**
     * @brief Builder instance provider.
     */
    public static class Builder {

        /**
         * Instance fo the context.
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
         * Position
         */
        private Point mPoint = null;

        /**
         * Driver position
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the climate app status.
         */
        private boolean mClimateAppStatus = false;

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
         * @param type set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setChangeType(int type) {
            this.mType = type;
            return this;
        }

        /**
         * @param level set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setLevelStatus(int level) {
            this.mLevel = level;
            return this;
        }

        /**
         * @param seatPosition set sync value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setDriverPosition(int seatPosition) {
            this.mDriverPosition = seatPosition;
            return this;
        }

        /**
         * @param isFront Method is in front or not.
         * @return Class instance.
         * @breif Method to set the app status.
         */
        public Builder setAppState(boolean isFront) {
            this.mClimateAppStatus = isFront;
            return this;
        }

        /**
         * @param point Current points.
         * @return Current instance.
         * @breif Method to set the points details.
         */
        public Builder setPosition(Point point) {
            this.mPoint = point;
            return this;
        }

        /**
         * @return Class instance.
         * @brief Method to build the instance of the required class.
         */
        public PassengerNavComfortPopUpBuilder build() throws PopupBuilderException {
            return new PassengerNavComfortPopUpBuilder(this);
        }
    }
}
