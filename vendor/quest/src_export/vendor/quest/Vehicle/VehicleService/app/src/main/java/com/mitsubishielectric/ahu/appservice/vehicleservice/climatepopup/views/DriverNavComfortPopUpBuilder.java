/**
 * @file DriverNavComfortPopUpBuilder.java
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverWheelUpdater;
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
public class DriverNavComfortPopUpBuilder extends PopupConfiguration
        implements IComfortDriverHeatedUpdater, IComfortDriverVentedUpdater,
        IComfortDriverWheelUpdater, ISeatLevelTextUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * Instance for context.
     */
    private int mType;

    /**
     * Instance of the lsit.
     */
    private ArrayList<Intent> mList;

    /**
     * Instance of the viw builder.
     */
    private DriverNavComfortViewBuilder mViewBuilder;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @brief Default constructor.*/
    private DriverNavComfortPopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, ClimatePopUpConstant.PopupDisplayType.STATUS_POPUP,
                ClimatePopUpConstant.PopupType.DRIVER_TEMP_SEAT, ClimatePopUpConstant
                        .PopupId.DRV_NAV_COMFORT);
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
     * @breif Method to create the view details.
     * @param driverSide Current driver side.
     * @param type Type of the view.
     * @param level Int level.
     * @throws PopupBuilderException Pop exception.
     */
    private void createComfortPopupView(int driverSide, int type,
                                        int level, boolean isAppFront) throws PopupBuilderException {
        mViewBuilder = DriverNavComfortViewBuilder.Builder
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
     * @brief Method to update the display points.
     * @param point Current popup view position.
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
     * @breif Method to get the remote view details.
     * @return Remote view.
     */
    public RemoteViews getRemoteView() {
        return mViewBuilder.getRemoteView();
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverVentedSeat(int level) {
        Bundle bundle;
        if (isSupportedValueType(ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED)) {
            try {
                bundle = mViewBuilder.updateDriverVentedSeatStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
                bundle = null;
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        } else {
            bundle = null;
        }

        return bundle;
    }

    @Override
    public Bundle updateDriverVentedTextSeat(int level) {
        return null;
    }

    @Override
    public Bundle updateDriverVentedColorSeat(int level) {
        return null;
    }

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverHeatedSeat(int level) {
        Bundle bundle;
        if (isSupportedValueType(ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED)) {
            try {
                bundle = mViewBuilder.updateDriverHeatedSeatStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
                bundle = null;
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        } else {
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverHeatedTextSeat(int level) {
        return null;
    }

    @Override
    public Bundle updateDriverHeatedColorSeat(int level) {
        return null;
    }

    /**
     * @brief Method to update the heated wheal seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateHeatedWheal(int level) {
        Bundle bundle;
        if (isSupportedValueType(ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED)) {
            try {
                bundle = mViewBuilder.updateHeatedWheelStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
                bundle = null;
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        } else {
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateHeatedTextWheal(int level) {
        return null;
    }

    @Override
    public Bundle updateHeatedColorWheal(int level) {
        return null;
    }

    /**
     * @breif Method to update the level text status.
     * @param level status level.
     * @return Current level.
     */
    @Override
    public Bundle updateSeatLevelText(int level) {
        Bundle bundle;
        try {
            if (isSupportedValueType(ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED)) {
                bundle = mViewBuilder.updateDriverVentedSeatTextStatus(level,
                    ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED);
            } else if (isSupportedValueType(ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED)) {
                bundle = mViewBuilder.updateDriverHeatedSeatTextStatus(level,
                    ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED);
            } else if (isSupportedValueType(ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED)) {
                bundle = mViewBuilder.updateHeatedWheelTextStatus(level,
                    ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED);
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
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public Point getDisplayPosition() {
        return mViewBuilder.getViewPosition();
    }

    /**
     * @brief Method to get the position.
     * @return Position.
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
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpWidth() {
        int popupWidth;
        if (mUtil.isPNetArchitecture() && ScreenConfig.getInstance().isEightPointFourInch()) {
            popupWidth = (int) mContext.getResources()
                    .getDimension(R.dimen.seats_popup_width);
        } else {
            popupWidth =  (int) mContext.getResources()
                    .getDimension(R.dimen.comfort_left_seat_popup_width);
        }
        return popupWidth;
    }

    /**
     * @brief Builder instance provider. */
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
         * @param type set sync value.
         * @return Class instance.
         */
        public Builder setChangeType(int type) {
            this.mType = type;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param level set sync value.
         * @return Class instance.
         */
        public Builder setLevelStatus(int level) {
            this.mLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param seatPosition set sync value.
         * @return Class instance.
         */
        public Builder setDriverPosition(int seatPosition) {
            this.mDriverPosition = seatPosition;
            return this;
        }

        /**
         * @breif Method to set the app status.
         * @param isFront Method is in front or not.
         * @return Class instance.
         */
        public Builder setAppState(boolean isFront) {
            this.mClimateAppStatus = isFront;
            return this;
        }

        /**
         * @breif Method to set the points details.
         * @param point Current points.
         * @return Current instance.
         */
        public Builder setPosition(Point point) {
            this.mPoint = point;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public DriverNavComfortPopUpBuilder build() throws PopupBuilderException {
            return new DriverNavComfortPopUpBuilder(this);
        }
    }
}
