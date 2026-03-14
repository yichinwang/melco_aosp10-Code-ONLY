/**
 * @file      StatusPsgTempPopUp.java
 * @brief     This is class for the passenger temp view popup.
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
 * @brief Class to provide the data details of the temp details.
 */
public class StatusPsgTempPopUp extends PopupConfiguration implements IClimateTempUpdater,
        IClimateSyncStateUpdater {

    /**
     * Instance of DriverTempViewBuilder
     */
    private PassengerTempViewBuilder mPassengerTempView;

    /**
     * Instance of the Remote views.
     */
    private RemoteViews mRemoteView;

    /**
     * Instance of the Request info.
     */
    private int[] mButtonsIds;

    /**
     * Instance of the Request info.
     */
    private int[] mSeekbarIds;

    /**
     * Intent for the intent list.
     */
    private List<Intent> mList;

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance for context.
     */
    private Context mContext;

    /**
     * @brief Default constructor.*/
    private StatusPsgTempPopUp(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.PASSENGER_TEMP,
                PopupId.STATUS_PSG_TEMP);
        mContext = builder.mContext;
        mList = new ArrayList<>();
        createPassengerTempView(builder.mContext, builder.mPassengerTemp,
                builder.mSyncStatus, PopupType.PASSENGER_TEMP);

        mRemoteView = createDriverPassengerTempView(builder.mContext, builder.mDriverPosition);

        addClickedOutSideEvent(mRemoteView, builder.mContext, builder.mDriverPosition);

        mReqInfo = addDefaultReqInfo();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }
    }


    /**
     * @brief Method to get the passenger temp view.
     * @param context Current context.
     * @param temp Temp value
     * @param syncStatus Temp status
     * @param popupType PopupType
     */
    private void createPassengerTempView(Context context, int temp,
                                         int syncStatus, int popupType) throws PopupBuilderException {
        mPassengerTempView = PassengerTempViewBuilder.Builder
                .newInstance(context)
                .setTemp(temp)
                .setSyncStatus(syncStatus)
                .setPopupType(popupType)
                .build();
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverPassengerTempView(Context context, int driverSide) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.climate_drv_psg_temp_popup);
        if (driverSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            views.setViewVisibility(R.id.rl_left_first_wl_bg, View.GONE);
            views.addView(R.id.right_container, mPassengerTempView.getRemoteViews());
            views.setViewVisibility(R.id.rl_right_first_wl_bg, View.VISIBLE);
        } else {
            views.setViewVisibility(R.id.rl_right_first_wl_bg, View.GONE);
            views.addView(R.id.left_container, mPassengerTempView.getRemoteViews());
            views.setViewVisibility(R.id.rl_left_first_wl_bg, View.VISIBLE);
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
        Intent closeIntent = mPassengerTempView.createActionIntent(context);
        closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);
        PendingIntent closePendingIntent = PendingIntent.getBroadcast(context
                        .getApplicationContext(), ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE,
                closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.drv_psg_temp_view, closePendingIntent);
        mList.add(closeIntent);
        if (position == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
            Intent rightIntent = mPassengerTempView.createActionIntent(context);
            rightIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED);
            PendingIntent rightContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.RIGHT_CONTAINER_CLICKED,
                            rightIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.rl_right_first_wl_bg, rightContainerPendingIntent);
            mList.add(rightIntent);
        } else {
            Intent leftIntent = mPassengerTempView.createActionIntent(context);
            leftIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED);
            PendingIntent leftContainerPendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(),
                            ClimatePopUpConstant.StatusPopUpRequestCode.LEFT_CONTAINER_CLICKED,
                            leftIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.rl_left_first_wl_bg, leftContainerPendingIntent);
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
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    private void updatePosition(Point point) {
        mReqInfo.setDisplayPosition(point, true);
    }

    /**
     * @breif Method to create remote requested info.
     */
    private void addFunctionality(ExtPopupReqInfo reqInfo) {
        List<Integer> intList = new ArrayList<>();
        intList.add(R.id.drv_psg_temp_view);

        int[] psIds = mPassengerTempView.getButtonIds();
        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(psIds));

        int[] buttonIds = ClimatePopupUtil.getInstance().convertIntegers(intList);
        reqInfo.setOperationEnabledParts(buttonIds);
        mButtonsIds  = buttonIds;

        int[] seekBarIds = mPassengerTempView.getSeekBarId();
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
     * @breif Method to check the supported type changed to this pop up.
     * @param type Value change type.
     * @return Support or not.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        boolean isSupported;
        if (type == ClimatePopUpConstant.ValueType.PASSENGER_TEMP_CHANGED
                || type == ClimatePopUpConstant.ValueType.SYNC_CHANGED) {
            isSupported = true;
        } else {
            isSupported = false;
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

    /**
     * @breif Method to get the intent list.
     * @return Action intent list.
     */
    @Override
    public List<Intent> getIntentList() {
        mList.addAll(mPassengerTempView.getmIntentList());
        return new ArrayList<>(mList);
    }

    /**
     * @breif Method to get the remote view details.
     * @return Remote view.
     */
    public RemoteViews getRemoteView() {
        return mRemoteView;
    }

    /**
     * @brief Method to update the sync state.
     * @param state driver or passenger.
     */
    @Override
    public Bundle updateSyncState(int state) {
        Bundle bundle;
        try {
            bundle = mPassengerTempView.getSyncStatusUpdate(state);
        } catch (OutOfRangeException e) {
            bundle = null;
            LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_CLIMATE_SYNC_UPDATE_ERROR,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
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
            if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mPassengerTempView.getPassengerTextUpdate(tempIndex);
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
     * @brief Method to update the blower speed.
     * @param zone driver or passenger.
     * @param tempIndex index value of value.
     */
    @Override
    public Bundle updateClimateTempProgress(int zone, int tempIndex) {
        Bundle bundle;
        try {
            if (zone == HvacServiceInterfaceConstants.TempZone.PASSENGER) {
                bundle = mPassengerTempView.getPassengerTempProgressUpdate(tempIndex);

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
         * Instance fo the context.
         */
        private Context mContext;

        /**
         * Passenger temp index
         */
        private int mPassengerTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Sync status
         */
        private int mSyncStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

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
        public StatusPsgTempPopUp build() throws PopupBuilderException {
            return new StatusPsgTempPopUp(this);
        }
    }
}
