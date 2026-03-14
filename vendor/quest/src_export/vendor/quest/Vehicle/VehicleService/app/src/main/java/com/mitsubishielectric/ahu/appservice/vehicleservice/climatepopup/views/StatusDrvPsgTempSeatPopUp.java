/**
 * @file      StatusDrvPsgTempSeatPopUp.java
 * @brief     This is class for the driver and passenger temp and seat view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the details of the Seat and temp view of passenger.
 */
public class StatusDrvPsgTempSeatPopUp extends PopupConfiguration implements IClimateTempUpdater,
        IClimateSyncStateUpdater, IComfortDriverHeatedUpdater, IComfortDriverVentedUpdater,
        IComfortDriverWheelUpdater, IComfortPsgHeatedUpdater, IComfortPsgVentedUpdater {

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
     * Instance of DriverTempViewBuilder
     */
    private PassengerTempViewBuilder mPassengerTempView;

    /**
     * Instance of DriverSeatViewBuilder
     */
    private DriverSeatViewBuilder mDriverSeatView;

    /**
     * Instance of PassengerSeatViewBuilder
     */
    private PassengerSeatViewBuilder mPassengerSeatView;

    /**
     * Instance of the list data.
     */
    private List<Intent> mList;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.*/
    private StatusDrvPsgTempSeatPopUp(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.DRIVER_PASSENGER_TEMP_SEAT,
                PopupId.STATUS_DRV_PSG_TEMP_AND_SEAT);

        mContext = builder.mContext;
        mList = new ArrayList<>();

        createDriverTempView(builder.mContext, builder.mDrvTemp, builder.mSyncStatus);
        createPassengerTempView(builder.mContext, builder.mPsgTemp, builder.mSyncStatus);

        createDriverSeatView(builder.mContext, builder.mHeatedLevel, builder.mVentedLevel,
                builder.mHeatedWheelLevel, builder.mDrvHeatedStatus, builder.mDrvVentedStatus,
                builder.mHeatedWheelStatus, builder.mDriverPosition);
        createPassengerSeatView(builder.mContext, builder.mHeatedLevel, builder.mVentedLevel,
                builder.mPsgrHeatedStatus, builder.mPsgrVentedStatus, builder.mDriverPosition,
                builder.mHeatedWheelLevel, builder.mHeatedWheelStatus);

        mRemoteView = createDriverPassengerTempView(builder.mContext, builder.mDriverPosition);

        addClickedOutSideEvent(mRemoteView, builder.mContext);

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
     * @brief Method to get the passenger temp view.
     * @param context Current context.
     * @param temp Temp value
     * @param syncStatus Temp status
     */
    private void createPassengerTempView(Context context, int temp,
                                         int syncStatus) throws PopupBuilderException {
        mPassengerTempView = PassengerTempViewBuilder.Builder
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
     * @param driverPosition Driver position
     */
    private void createDriverSeatView(Context context, int heatedLevel, int ventedLevel,
                                      int wheelLevel, int heated, int vented,
                                      int staring, int driverPosition) throws PopupBuilderException {
        mDriverSeatView = DriverSeatViewBuilder.Builder
                .newInstance(context)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedWheelLevel(wheelLevel)
                .setHeatedStatus(heated)
                .setVentedStatus(vented)
                .setHeatedWheelStatus(staring)
                .setDriverPosition(driverPosition)
                .build();
    }

    /**
     * @brief Method to get the passenger temp view.
     * @param context Current context.
     * @param heatedLevel Level value.
     * @param ventedLevel Level value.
     */
    private void createPassengerSeatView(Context context, int heatedLevel,
                                         int ventedLevel, int heated, int vented,
                                         int driverPosition,
                                         int psgrHeatedWheelLevel,
                                         int psgrHeatedWheelStatus) throws PopupBuilderException {
        mPassengerSeatView = PassengerSeatViewBuilder.Builder
                .newInstance(context)
                .setHeatedLevel(heatedLevel)
                .setVentedLevel(ventedLevel)
                .setHeatedStatus(heated)
                .setVentedStatus(vented)
                .setDriverPosition(driverPosition)
                .setHeatedWheelLevel(psgrHeatedWheelLevel)
                .setHeatedWheelStatus(psgrHeatedWheelStatus)
                .build();
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @param drvSeat Driver position.
     * @return Remote views.
     */
    private RemoteViews createDriverPassengerTempView(Context context, int drvSeat) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.climate_temp_seat_popup);

        if (drvSeat == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            views.addView(R.id.driver_temp_view, mDriverTempView.getRemoteViews());
            views.addView(R.id.driver_seat_view, mDriverSeatView.getRemoteView());
            views.addView(R.id.passenger_temp_view, mPassengerTempView.getRemoteViews());
            views.addView(R.id.passenger_seat_view, mPassengerSeatView.getRemoteView());

        } else {

            views.addView(R.id.driver_temp_view, mPassengerTempView.getRemoteViews());
            views.addView(R.id.driver_seat_view, mPassengerSeatView.getRemoteView());
            views.addView(R.id.passenger_temp_view, mDriverTempView.getRemoteViews());
            views.addView(R.id.passenger_seat_view, mDriverSeatView.getRemoteView());
        }

        return views;
    }

    /**
     * @breif Method to add the close pending intent for the clicking out side.
     * @param views Remote views.
     * @param context Current context.
     */
    private void addClickedOutSideEvent(RemoteViews views, Context context) {
        Intent closeIntent = mDriverTempView.createActionIntent(context);
        closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);

        PendingIntent closePendingIntent = PendingIntent
                .getBroadcast(context.getApplicationContext(), ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE,
                        closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.seat_temp_container, closePendingIntent);
        mList.add(closeIntent);

        /*
         * Left container*/
        Intent leftIntent = mDriverTempView.createActionIntent(context);
        leftIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED);
        PendingIntent leftContainerPendingIntent = PendingIntent
                .getBroadcast(context.getApplicationContext(),
                        ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED,
                        leftIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.left_container, leftContainerPendingIntent);
        mList.add(leftIntent);

        /*
         * Right container*/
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

    /**
     * @breif Method to create request data.
     */
    private ExtPopupReqInfo addDefaultReqInfo() {
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        addFunctionality(reqInfo);
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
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
        int[] psIds = mPassengerTempView.getButtonIds();
        int[] seatIds = mDriverSeatView.getButtonIds();
        int[] seatPsIds = mPassengerSeatView.getButtonIds();

        intList.add(R.id.seat_temp_container);

        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(ids));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(psIds));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatIds));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatPsIds));

        int[] buttons = ClimatePopupUtil.getInstance().convertIntegers(intList);
        reqInfo.setOperationEnabledParts(buttons);
        mButtonsIds = buttons;

        List<Integer> sickBarList = new ArrayList<>();
        sickBarList.addAll(ClimatePopupUtil.getInstance()
                .convertIdToList(mDriverTempView.getSeekBarId()));
        sickBarList.addAll(ClimatePopupUtil.getInstance()
                .convertIdToList(mPassengerTempView.getSeekBarId()));
        int[] seekBarIds = ClimatePopupUtil.getInstance().convertIntegers(sickBarList);
        reqInfo.setSeekBarInfo(seekBarIds);
        mSeekbarIds = seekBarIds;
        reqInfo.setOperationEnabled(true);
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
        isSupported = type == ClimatePopUpConstant.ValueType.DRIVER_TEMP_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED
                || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED
                || type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                || type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED;
        return isSupported;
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
            Bundle psg = mPassengerTempView.getSyncStatusUpdate(state);
            for (String key : psg.keySet()) {
                bundle.putInt(key, psg.getInt(key));
            }
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_SYNC_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated wheal seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateHeatedWheal(int level) {
        Bundle bundle;
        try {
            bundle = mDriverSeatView.updateHeatedWheelStatus(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            bundle = mPassengerSeatView.updatePsgVentedSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPassengerSeatView.updatePsgVentedTextSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPassengerSeatView.updatePsgVentedColorSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    @Override
    public Bundle updatePassengerHeatedSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPassengerSeatView.updatePsgHeatedSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedTextSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPassengerSeatView.updatePsgHeatedTextSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            bundle = null;
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedColorSeat(int level) {
        Bundle bundle;
        try {
            bundle = mPassengerSeatView.updatePsgHeatedColorSeatLevel(level);
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                bundle = mDriverTempView.getDriverTempTextUpdate(tempIndex);

            } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mPassengerTempView.getPassengerTextUpdate(tempIndex);
            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                bundle = mDriverTempView.getDriverTempProgressUpdate(tempIndex);

            } else if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mPassengerTempView.getPassengerTempProgressUpdate(tempIndex);

            } else {
                bundle = null;
            }
        } catch (OutOfRangeException e) {
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_TEMP_UPDATE_ERROR, e.getMessage());
            TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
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
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the context.
         */
        private int mSyncStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mDrvTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mPsgTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mVentedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mHeatedLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mHeatedWheelLevel = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Status.
         */
        private int mDrvVentedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Status.
         */
        private int mDrvHeatedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Status.
         */
        private int mHeatedWheelStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Status.
         */
        private int mPsgrVentedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mPsgrHeatedStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the Points.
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
            this.mDrvTemp = driverTemp;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param passengerTemp set sync value.
         * @return Class instance.
         */
        public Builder setPassengerTemp(int passengerTemp) {
            this.mPsgTemp = passengerTemp;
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
         * @param level set sync value.
         * @return Class instance.
         */
        public Builder setHeatedWheelLevel(int level) {
            this.mHeatedWheelLevel = level;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set Status value.
         * @return Class instance.
         */
        public Builder setDrvVentedStatus(int status) {
            this.mDrvVentedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set status value.
         * @return Class instance.
         */
        public Builder setDrvHeatedStatus(int status) {
            this.mDrvHeatedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set status value.
         * @return Class instance.
         */
        public Builder setHeatedWheelStatus(int status) {
            this.mHeatedWheelStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setPsgVentedStatus(int status) {
            this.mPsgrVentedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param status set sync value.
         * @return Class instance.
         */
        public Builder setPsgHeatedStatus(int status) {
            this.mPsgrHeatedStatus = status;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param driverPosition set sync value.
         * @return Class instance.
         */
        public Builder setDriverPosition(int driverPosition) {
            this.mDriverPosition = driverPosition;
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
        public StatusDrvPsgTempSeatPopUp build() throws PopupBuilderException {
            return new StatusDrvPsgTempSeatPopUp(this);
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
        mList.addAll(mDriverSeatView.getmIntentList());
        mList.addAll(mDriverTempView.getmIntentList());
        mList.addAll(mPassengerSeatView.getmIntentList());
        mList.addAll(mPassengerTempView.getmIntentList());
        return new ArrayList<>(mList);
    }

}