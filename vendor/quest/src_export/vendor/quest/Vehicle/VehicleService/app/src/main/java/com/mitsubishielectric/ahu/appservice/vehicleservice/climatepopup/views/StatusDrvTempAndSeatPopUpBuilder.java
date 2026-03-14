/**
 * @file      DriverSeatViewBuilder.java
 * @brief     This is class for the driver seat view popup for the data update.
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

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateSyncStateUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IClimateTempUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverWheelUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the details.
 */
public class StatusDrvTempAndSeatPopUpBuilder extends PopupConfiguration implements IClimateTempUpdater,
        IComfortDriverHeatedUpdater, IComfortDriverVentedUpdater, IComfortDriverWheelUpdater,
        IClimateSyncStateUpdater {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of the Request info.
     */
    private int[] mButtonsIds;

    /**
     * Instance of the Request info.
     */
    private int[] mSeekbarIds;

    /**
     * Instance of the Remote views.
     */
    private RemoteViews mRemoteView;

    /**
     * Instance of DriverTempViewBuilder
     */
    private DriverTempViewBuilder mDriverTempView;

    /**
     * Instance of DriverSeatViewBuilder
     */
    private DriverSeatViewBuilder mDriverSeatView;

    /**
     * Instance of the intent list.
     */
    private ArrayList<Intent> mList;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.*/
    private StatusDrvTempAndSeatPopUpBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.DRIVER_TEMP_SEAT,
                PopupId.STATUS_DRV_TEMP_AND_SEAT);
        mContext = builder.mContext;
        mList = new ArrayList<>();
        createDriverTempView(builder.mContext, builder.mTemp, builder.mSyncStatus);
        createDriverSeatView(builder.mContext, builder.mHeatedLevel, builder.mVentedLevel,
                builder.mHeatedWheelLevel, builder.mHeatedStatus,
                builder.mVentedStatus, builder.mHeatedWheelStatus, builder.mPosition);
        mRemoteView = createDriverTempSeatView(builder.mContext, builder.mPosition);
        addClickedOutSideEvent(mRemoteView, builder.mContext, builder.mPosition);

        mReqInfo = addDefaultReqInfo();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
    }

    /**
     * @brief Method to get the driver temp view.
     * @param context Current context.
     * @param temp Temp value
     * @param syncStatus Temp status
     */
    private void createDriverTempView(Context context, int temp,
                                      int syncStatus) throws PopupBuilderException {

        mDriverTempView = DriverTempViewBuilder.Builder
                .newInstance(context)
                .setTemp(temp)
                .setSyncStatus(syncStatus)
                .build();
    }

    /**
     * @brief Method to get the driver temp view.
     * @param context Current context.
     * @param heatedLevel Level value.
     * @param ventedLevel Level value.
     * @param wheelLevel Level value.
     * @param heatedStatus Heated status of driver.
     * @param ventedStatus Vented status of driver.
     * @param staringStatus Heated Staring status.
     */
    private void createDriverSeatView(Context context, int heatedLevel, int ventedLevel,
                                      int wheelLevel, int heatedStatus, int ventedStatus,
                                      int staringStatus, int driverPosition) throws PopupBuilderException {
        mDriverSeatView = DriverSeatViewBuilder
                .Builder.newInstance(context)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedWheelLevel(wheelLevel)
                .setHeatedStatus(heatedStatus)
                .setVentedStatus(ventedStatus)
                .setHeatedWheelStatus(staringStatus)
                .setDriverPosition(driverPosition)
                .build();
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverTempSeatView(Context context, int position) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.climate_driver_temp_seat_popup);

        if (position == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            views.setViewVisibility(R.id.right_container, View.GONE);
            views.addView(R.id.driver_temp_view, mDriverTempView.getRemoteViews());
            views.addView(R.id.driver_seat_view, mDriverSeatView.getRemoteView());
            views.setViewVisibility(R.id.left_container, View.VISIBLE);
        } else {
            views.setViewVisibility(R.id.left_container, View.GONE);
            views.addView(R.id.driver_temp_right_view, mDriverTempView.getRemoteViews());
            views.addView(R.id.driver_seat_right_view, mDriverSeatView.getRemoteView());
            views.setViewVisibility(R.id.right_container, View.VISIBLE);
        }
        return views;
    }

    /**
     * @breif Method to add the close pending intent for the clicking out side.
     * @param views Remote views.
     * @param context Current context.
     * @param position Current driver position Left or Right.
     */
    private void addClickedOutSideEvent(RemoteViews views, Context context, int position) {
        Intent closeIntent = mDriverTempView.createActionIntent(context);
        closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);

        PendingIntent closePendingIntent = PendingIntent
                .getBroadcast(context.getApplicationContext(), ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE,
                        closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.drv_temp_seat_view, closePendingIntent);
        mList.add(closeIntent);
        if (position == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            Intent leftIntent = mDriverTempView.createActionIntent(context);
            leftIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED);
            PendingIntent leftContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED,
                            leftIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.left_container, leftContainerPendingIntent);
            mList.add(leftIntent);
        } else {
            Intent rightIntent = mDriverTempView.createActionIntent(context);
            rightIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED);
            PendingIntent rightContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED,
                            rightIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.right_container, rightContainerPendingIntent);
            mList.add(rightIntent);
        }
    }

    /**
     * @breif Method to create request data.
     */
    private ExtPopupReqInfo addDefaultReqInfo() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        addFunctionality(reqInfo);
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(STATUS_BRA_DEFAULT_DISPLAY_TIME)
                .setContent(mRemoteView)
                .setDisplayPosition(getDisplayPosition(), true)
                .setUserOperation(true);

        return reqInfo;
    }

    /**
     * @breif Method to create remote requested info.
     */
    private void addFunctionality(ExtPopupReqInfo reqInfo) {
        List<Integer> intList = new ArrayList<>();

        int[] ids = mDriverTempView.getButtonIds();
        int[] seatIds = mDriverSeatView.getButtonIds();

        intList.add(R.id.drv_temp_seat_view);

        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(ids));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatIds));

        int[] buttons = ClimatePopupUtil.getInstance().convertIntegers(intList);
        reqInfo.setOperationEnabledParts(buttons);
        mButtonsIds = buttons;

        int[] seekBarIds = mDriverTempView.getSeekBarId();
        reqInfo.setSeekBarInfo(seekBarIds);
        mSeekbarIds = seekBarIds;
        reqInfo.setOperationEnabled(true);
        reqInfo.setCanceledOnTouchOutside(true);
    }

    /**
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    private void updatePosition(Point point) {
        mReqInfo.setDisplayPosition(point, true);
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverVentedSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverVentedSeatStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverVentedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverVentedSeatTextStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverVentedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverVentedSeatColorStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverHeatedSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverHeatedSeatStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverHeatedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverHeatedSeaTextStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverHeatedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateDriverHeatedSeatColorStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated wheal level.
     * @param level status level.
     */
    @Override
    public Bundle updateHeatedWheal(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateHeatedWheelStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateHeatedTextWheal(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateHeatedWheelTextStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updateHeatedColorWheal(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateHeatedWheelTextColorStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the blower speed.
     * @param zone driver or passenger.
     * @param tempIndex index value of value.
     */
    @Override
    public Bundle updateClimateTempText(int zone, int tempIndex) {
        Bundle bundle;
        try {
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER
                    || zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mDriverTempView.getDriverTempTextUpdate(tempIndex);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }

        return bundle;
    }

    /**
     * @brief Method to update the blower speed.
     * @param zone driver or passenger.
     * @param tempIndex index value of value.
     */
    @Override
    public Bundle updateClimateTempProgress(int zone, int tempIndex) {
        Bundle bundle;
        try {
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER
                    || zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mDriverTempView.getDriverTempProgressUpdate(tempIndex);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the sync state.
     * @param state driver or passenger.
     */
    @Override
    public Bundle updateSyncState(int state) {
        Bundle bundle;
        try {
            bundle = mDriverTempView.getSyncStatusUpdate(state);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_SYNC_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpHeight() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_status_popup_height);
    }

    /**
     * @brief Method to get the position.
     * @return Position.
     */
    @Override
    public int getPopUpWidth() {
        return (int) mContext.getResources()
                .getDimension(R.dimen.climate_status_popup_width);
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {

        /**
         * Instance of context.
         */
        private Context mContext;

        /**
         * Instance of the Sysc status.
         */
        private int mSyncStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver temp status.
         */
        private int mTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver vent status.
         */
        private int mVentedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver heated status.
         */
        private int mHeatedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the wheel status.
         */
        private int mHeatedWheelLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver position status.
         */
        private int mPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the heated status.
         */
        private int mHeatedStatus = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the vented status.
         */
        private int mVentedStatus = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the staring status.
         */
        private int mHeatedWheelStatus = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the Position status.
         */
        private Point mPoint = null;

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
         */
        public Builder setSyncStatus(int syncStatus) {
            this.mSyncStatus = syncStatus;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param driverTemp set sync value.
         * @return Class instance.
         */
        public Builder setDriverTemp(int driverTemp) {
            this.mTemp = driverTemp;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param ventedLevel set sync value.
         * @return Class instance.
         */
        public Builder setVentedLevel(int ventedLevel) {
            this.mVentedLevel = ventedLevel;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param heatedLevel set sync value.
         * @return Class instance.
         */
        public Builder setHeatedLevel(int heatedLevel) {
            this.mHeatedLevel = heatedLevel;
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
         * @param status set status value.
         * @return Class instance.
         */
        public Builder setHeatedStatus(int status) {
            this.mHeatedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set status value.
         * @return Class instance.
         */
        public Builder setVentedStatus(int status) {
            this.mVentedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set status.
         * @return Class instance.
         */
        public Builder setStaringStatus(int status) {
            this.mHeatedWheelStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param driverPosition set sync value.
         * @return Class instance.
         */
        public Builder setDriverPosition(int driverPosition) {
            this.mPosition = driverPosition;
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
        public StatusDrvTempAndSeatPopUpBuilder build() throws PopupBuilderException {
            return new StatusDrvTempAndSeatPopUpBuilder(this);
        }
    }

    /**
     * @breif Method to get the remote view details.
     * @return Remote view.
     */
    public RemoteViews getRemoteView() {
        return mRemoteView;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    public ExtPopupReqInfo getReqInfo() {
        return mReqInfo;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    @Override
    public int[] getButtonsInfo() {
        return mButtonsIds.clone();
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    @Override
    public int[] getSeekbarInfo() {
        return mSeekbarIds.clone();
    }

    /**
     * @breif Method to get the intent list.
     * @return Action intent list.
     */
    @Override
    public List<Intent> getIntentList() {
        mList.addAll(mDriverTempView.getmIntentList());
        mList.addAll(mDriverSeatView.getmIntentList());
        return new ArrayList<>(mList);
    }

    /**
     * @breif Method to check the supported type changed to this pop up.
     * @param type Value change type.
     * @return Support or not.
     */
    public boolean isSupportedValueType(int type) {
        boolean isSupported;

        if (ClimatePopupUtil.getInstance().getTempDriverSide() == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            isSupported = type == ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED
                    || type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                    || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED;
        } else {
            isSupported = type == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED
                    || type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                    || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED;
        }
        return isSupported;
    }
}