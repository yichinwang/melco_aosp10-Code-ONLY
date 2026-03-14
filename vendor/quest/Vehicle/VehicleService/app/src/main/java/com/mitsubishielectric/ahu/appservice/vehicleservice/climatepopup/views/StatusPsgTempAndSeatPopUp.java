/**
 * @file      StatusPsgTempAndSeatPopUp.java
 * @brief     This is class for the passenger temp and seat view popup.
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverWheelUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacSubfunction;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class provide the details of passenger data details.
 */
public class StatusPsgTempAndSeatPopUp extends PopupConfiguration implements IClimateTempUpdater,
        IComfortPsgHeatedUpdater, IComfortPsgVentedUpdater, IClimateSyncStateUpdater, IComfortDriverWheelUpdater {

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
     * Instance of the intent list.
     */
    private ArrayList<Intent> mList;

    /**
     * Instance of the passenger temp view.
     */
    private PassengerTempViewBuilder mPsgTempView;

    /**
     * Instance for the vented .
     */
    private PassengerSeatViewBuilder mPsgSeatView;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.*/
    private StatusPsgTempAndSeatPopUp(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.PASSENGER_TEMP_SEAT,
                PopupId.STATUS_PSG_TEMP_AND_SEAT);

        mContext = builder.mContext;
        mList = new ArrayList<>();
        createPsgTempView(builder.mContext, builder.mPsgTemp, builder.mSyncStatus);
        createPsgSeatView(builder.mContext, builder.mHeatedLevel, builder.mVentedLevel,
                builder.mHeatedStatus, builder.mVentedStatus,
                builder.mHeatedWheelLevel, builder.mHeatedWheelStatus);

        mRemoteView = createPassengerTempSeatView(builder.mContext, builder.mDrvPosition);

        addClickedOutSideEvent(mRemoteView, builder.mContext, builder.mDrvPosition);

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
    private void createPsgTempView(Context context, int temp,
                                   int syncStatus) throws PopupBuilderException {

        mPsgTempView = PassengerTempViewBuilder.Builder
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
     */
    private void createPsgSeatView(Context context, int heatedLevel, int ventedLevel,
                                   int heatedStatus, int ventedStatus, int heatedWheelLevel,
                                   int heatedWheelStatus) throws PopupBuilderException {
        mPsgSeatView = PassengerSeatViewBuilder
                .Builder.newInstance(context)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedStatus(heatedStatus)
                .setVentedStatus(ventedStatus)
                .setHeatedWheelLevel(heatedWheelLevel)
                .setHeatedWheelStatus(heatedWheelStatus)
                .build();
    }

    /**
     * @breif Method to check the passenger temp availability.
     * @return Available or not.
     */
    private boolean checkPsgTempAvailability() {
        TraceLog.entryLog();
        boolean isAvailable = false;
        for (HvacSubfunction details : HvacServiceManager.getInstance().getHvacSubfunction()) {
            if (details.getFunctionType() == HvacServiceInterfaceConstants
                    .FeatureKind.PASS_TEMP_CTRL) {
                isAvailable = details.getAvailabilityStatus();
                break;
            }
        }
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @param context Current context.
     * @return Remote views.
     * @breif Method to create the Remote view for the driver and passenger.
     */
    private RemoteViews createPassengerTempSeatView(Context context, int position) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.climate_driver_temp_seat_popup);
        if (position == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            views.setViewVisibility(R.id.left_container, View.GONE);
            views.addView(R.id.driver_temp_right_view, mPsgTempView.getRemoteViews());
            if (!checkPsgTempAvailability()) {
                views.setViewVisibility(R.id.driver_temp_right_view, View.GONE);
            } else {
                views.setViewVisibility(R.id.driver_temp_right_view, View.VISIBLE);
            }
            views.addView(R.id.driver_seat_right_view, mPsgSeatView.getRemoteView());
            views.setViewVisibility(R.id.right_container, View.VISIBLE);
        } else {
            views.setViewVisibility(R.id.right_container, View.GONE);
            views.addView(R.id.driver_temp_view, mPsgTempView.getRemoteViews());
            if (!checkPsgTempAvailability()) {
                views.setViewVisibility(R.id.driver_temp_view, View.GONE);
            } else {
                views.setViewVisibility(R.id.driver_temp_view, View.VISIBLE);
            }
            views.addView(R.id.driver_seat_view, mPsgSeatView.getRemoteView());
            views.setViewVisibility(R.id.left_container, View.VISIBLE);
        }
        return views;
    }

    /**
     * @breif Method to add the close pending intent for the clicking out side.
     * @param views Remote views.
     * @param context Current context.
     * @param position Current passenger seat position Left or Right.
     */
    private void addClickedOutSideEvent(RemoteViews views, Context context, int position) {
        Intent closeIntent = mPsgTempView.createActionIntent(context);
        closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);

        PendingIntent closePendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.drv_temp_seat_view, closePendingIntent);
        mList.add(closeIntent);
        if (position == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            Intent rightIntent = mPsgTempView.createActionIntent(context);
            rightIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED);
            PendingIntent rightContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED,
                            rightIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.right_container, rightContainerPendingIntent);
            mList.add(rightIntent);
        } else {
            Intent leftIntent = mPsgTempView.createActionIntent(context);
            leftIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED);
            PendingIntent leftContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED,
                            leftIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.left_container, leftContainerPendingIntent);
            mList.add(leftIntent);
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
        int[] ids = mPsgTempView.getButtonIds();
        int[] seatIds = mPsgSeatView.getButtonIds();

        /*
         * Adding close on touch out side*/
        intList.add(R.id.drv_temp_seat_view);

        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(ids));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatIds));
        int[] buttons = ClimatePopupUtil.getInstance()
                .convertIntegers(intList);
        reqInfo.setOperationEnabledParts(buttons);
        mButtonsIds = buttons;

        int[] seekBarIds = mPsgTempView.getSeekBarId();
        reqInfo.setSeekBarInfo(seekBarIds);
        mSeekbarIds = seekBarIds;
        reqInfo.setOperationEnabled(true);
        reqInfo.setCanceledOnTouchOutside(true);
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
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    private void updatePosition(Point point) {
        mReqInfo.setDisplayPosition(point, true);
    }

    /**
     * @breif Method to check the supported type changed to this pop up.
     * @param type Value change type.
     * @return Support or not.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        boolean isSupported;
        if (ClimatePopupUtil.getInstance().getTempDriverSide() == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            if (type == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED
                    || type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                    || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED) {
                isSupported = true;
            } else {
                isSupported = false;
            }
        } else {
            if (type == ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED
                    || type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED
                    || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                    || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED) {
                isSupported = true;
            } else {
                isSupported = false;
            }
        }
        return isSupported;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    @Override
    public ExtPopupReqInfo getReqInfo() {
        return mReqInfo;
    }

    @Override
    public List<Intent> getIntentList() {
        mList.addAll(mPsgSeatView.getmIntentList());
        mList.addAll(mPsgTempView.getmIntentList());
        return new ArrayList<>(mList);
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updatePassengerHeatedSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgHeatedSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgHeatedTextSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgHeatedColorSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updatePassengerVentedSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgVentedSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgVentedTextSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPsgSeatView.updatePsgVentedColorSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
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
            bundle = mPsgSeatView.updateHeatedWheelStatus(level);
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
            bundle = mPsgSeatView.updateHeatedWheelTextStatus(level);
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
            bundle = mPsgSeatView.updateHeatedWheelTextColorStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param state status level.
     */
    @Override
    public Bundle updateSyncState(int state) {
        Bundle bundle;
        try {
            bundle = mPsgTempView.getSyncStatusUpdate(state);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_SYNC_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param tempIndex status level.
     */
    @Override
    public Bundle updateClimateTempText(int zone, int tempIndex) {
        Bundle bundle;
        try {
            if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER
                    || zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                bundle = mPsgTempView.getPassengerTextUpdate(tempIndex);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            bundle = null;
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
        }
        return bundle;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param tempIndex status level.
     */
    @Override
    public Bundle updateClimateTempProgress(int zone, int tempIndex) {
        Bundle bundle;
        try {
            if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER
                    || zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                bundle = mPsgTempView.getPassengerTempProgressUpdate(tempIndex);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            bundle = null;
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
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
        private int mPsgTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver vent level.
         */
        private int mVentedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver heated level.
         */
        private int mHeatedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver vent status.
         */
        private int mVentedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver heated status.
         */
        private int mHeatedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the driver position status.
         */
        private int mDrvPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the heated wheel level.
         */
        private int mHeatedWheelLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the heated wheel status.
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
         * @param psgTemp set sync value.
         * @return Class instance.
         */
        public Builder setPassengerTemp(int psgTemp) {
            this.mPsgTemp = psgTemp;
            return this;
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
         * @param drvPosition set sync value.
         * @return Class instance.
         */
        public Builder setDriverPosition(int drvPosition) {
            this.mDrvPosition = drvPosition;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set status.
         * @return Class instance.
         */
        public Builder setHeatedWheelStatus(int status) {
            this.mHeatedWheelStatus = status;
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
        public StatusPsgTempAndSeatPopUp build() throws PopupBuilderException {
            return new StatusPsgTempAndSeatPopUp(this);
        }
    }

    /**
     * @breif Method to get the remote view details.
     * @return Remote view.
     */
    public RemoteViews getRemoteView() {
        return mRemoteView;
    }
}
