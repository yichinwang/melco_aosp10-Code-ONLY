/**
 * @file      StatusDrvPsgTempSyncedPopUp.java
 * @brief     This is class for the driver and passenger temp view for the data update.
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
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Method to update the driver and passenger temp view.
 */
public class StatusDrvPsgTempSyncedPopUp extends PopupConfiguration implements IClimateTempUpdater,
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
     * Instance of DriverTempViewBuilder
     */
    private PassengerTempViewBuilder mPassengerTempView;

    /**
     * Intent for the intent list.
     */
    private List<Intent> mList;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.*/
    private StatusDrvPsgTempSyncedPopUp(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.DRIVER_PASSENGER_SYNCED_TEMP,
                PopupId.STATUS_DRV_PSG_TEMP_SYNCED);

        mContext = builder.mContext;
        mList = new ArrayList<>();
        createDriverTempView(builder.mContext, builder.mDriverTemp, builder.mSyncStatus);
        createPassengerTempView(builder.mContext, builder.mPassengerTemp, builder.mSyncStatus);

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
    private void createPassengerTempView(Context context, int temp, int syncStatus)
            throws PopupBuilderException {
        mPassengerTempView = PassengerTempViewBuilder.Builder
                .newInstance(context)
                .setTemp(temp)
                .setSyncStatus(syncStatus)
                .build();
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverPassengerTempView(Context context, int driverSide) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.climate_drv_psg_temp_popup);

        if (driverSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            views.addView(R.id.left_container, mDriverTempView.getRemoteViews());
            views.addView(R.id.right_container, mPassengerTempView.getRemoteViews());
        } else {
            views.addView(R.id.left_container, mPassengerTempView.getRemoteViews());
            views.addView(R.id.right_container, mDriverTempView.getRemoteViews());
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
        views.setOnClickPendingIntent(R.id.drv_psg_temp_view, closePendingIntent);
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
        views.setOnClickPendingIntent(R.id.rl_left_first_wl_bg, leftContainerPendingIntent);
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
        views.setOnClickPendingIntent(R.id.rl_right_first_wl_bg, rightContainerPendingIntent);
        mList.add(rightIntent);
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
        int[] psIds = mPassengerTempView.getButtonIds();

        intList.add(R.id.drv_psg_temp_view);

        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(ids));
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(psIds));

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
                || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED;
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
         * Instance fo the context.
         */
        private Context mContext;

        /**
         * Sync status
         */
        private int mSyncStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Driver temp index
         */
        private int mDriverTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Passenger temp index
         */
        private int mPassengerTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Position
         */
        private Point mPoint = null;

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
            this.mDriverTemp = driverTemp;
            return this;
        }

        /**
         * @brief Method to set the command.
         * @param passengerTemp set sync value.
         * @return Class instance.
         */
        public Builder setPassengerTemp(int passengerTemp) {
            this.mPassengerTemp = passengerTemp;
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
        public StatusDrvPsgTempSyncedPopUp build() throws PopupBuilderException {
            return new StatusDrvPsgTempSyncedPopUp(this);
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
        mList.addAll(mPassengerTempView.getmIntentList());
        return new ArrayList<>(mList);
    }
}