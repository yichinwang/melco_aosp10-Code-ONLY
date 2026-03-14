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
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortDriverWheelUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgHeatedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.IComfortPsgVentedUpdater;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @breif Class to provide the details of the Seat and temp view of passenger.
 */
public class StatusDrvPsgTempSeatOffPopUp extends PopupConfiguration implements
        IComfortDriverHeatedUpdater, IComfortDriverVentedUpdater,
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
     * Instance for context.
     */
    private Context mContext;

    /**
     * Instance of the lsit.
     */
    private List<Intent> mList;

    /**
     * Instance of the ComfortSeatServiceManager.
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();

    /**
     * @brief Default constructor.*/
    private StatusDrvPsgTempSeatOffPopUp(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.STATUS_POPUP, PopupType.DRIVER_PASSENGER_TEMP_SEAT_OFF,
                ClimatePopUpConstant.PopupId.STATUS_DRV_TEMP_SEAT_OFF);
        mContext = builder.mContext;
        mList = new ArrayList<>();
        if (mComfortSeatServiceManager.getTempDriverSide()
                == ComfortSeatInterfaceConstants.SeatZone.RIGHT) {
            if (builder.mZone == ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP) {
                builder.mZone = ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP;
            } else if (builder.mZone == ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP) {
                builder.mZone = ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP;
            } else {
                TraceLog.log(ClimatePopUpConstant.TAG, "StatusDrvPsgTempSeatOffPopUp builder.mZone else");
            }
        }

        if (builder.mSyncStatus == HvacServiceInterfaceConstants.SyncStatus.ON) {
            if (builder.mPsgTempAvail) {
                createDriverTempView(builder.mContext, builder.mDriverTemp, builder.mSyncStatus);
                createDriverSeatView(builder.mContext, builder.mDrvHeatedLevel, builder.mDrvVentedLevel,
                        builder.mHeatedWheelLevel, builder.mDrvHeatedStatus,
                        builder.mDrvVentedStatus, builder.mHeatedWheelStatus,
                        builder.mDriverPosition);

                createPassengerTempView(builder.mContext, builder.mPassengerTemp, builder.mSyncStatus);
                createPassengerSeatView(builder.mContext, builder.mPsgrHeatedLevel, builder.mPsgrVentedLevel,
                        builder.mPsgrHeatedStatus, builder.mPsgrVentedStatus, builder.mDriverPosition,
                        builder.mHeatedWheelLevel, builder.mHeatedWheelStatus);

            } else {
                createDriverTempView(builder.mContext, builder.mDriverTemp, builder.mSyncStatus);
                createDriverSeatView(builder.mContext, builder.mDrvHeatedLevel, builder.mDrvVentedLevel,
                        builder.mHeatedWheelLevel, builder.mDrvHeatedStatus,
                        builder.mDrvVentedStatus, builder.mHeatedWheelStatus,
                        builder.mDriverPosition);
            }
        } else if (builder.mZone == ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP
                || builder.mZone == ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT
                || builder.mZone == ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT) {
            createDriverTempView(builder.mContext, builder.mDriverTemp, builder.mSyncStatus);
            createDriverSeatView(builder.mContext, builder.mDrvHeatedLevel, builder.mDrvVentedLevel,
                    builder.mHeatedWheelLevel, builder.mDrvHeatedStatus,
                    builder.mDrvVentedStatus, builder.mHeatedWheelStatus,
                    builder.mDriverPosition);

        } else if (builder.mZone == ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP
                || builder.mZone == ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT) {
            if (builder.mPsgTempAvail) {
                createPassengerTempView(builder.mContext, builder.mPassengerTemp, builder.mSyncStatus);
            }
            createPassengerSeatView(builder.mContext, builder.mPsgrHeatedLevel, builder.mPsgrVentedLevel,
                    builder.mPsgrHeatedStatus, builder.mPsgrVentedStatus, builder.mDriverPosition,
                    builder.mHeatedWheelLevel, builder.mHeatedWheelStatus);

        } else {
            //Invalid popup details
        }


        mRemoteView = createDriverPassengerOffTempView(builder.mContext, builder.mDriverPosition,
                builder.mSyncStatus, builder.mZone, builder.mPsgTempAvail);

        addAllEvent(mRemoteView, builder.mContext);

        setDriverOnText();
        setPassengerOnText();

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
                .setClimateStatus(false)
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
                .setClimateStatus(false)
                .build();
    }

    /**
     * @brief Method to get the driver temp view.
     * @param context Current context.
     * @param mDrvHeatedLevel Current Heated seat level.
     * @param mDrvVentedLevel Current vented seat level.
     * @param mHeatedWheelLevel Current wheel status.
     * @param drvHeatedStatus status value.
     * @param drvVentedStatus status value.
     * @param heatedSteeringWheelStatus status value.
     */
    private void createDriverSeatView(Context context, int mDrvHeatedLevel, int mDrvVentedLevel,
                                      int mHeatedWheelLevel, int drvHeatedStatus, int drvVentedStatus,
                                      int heatedSteeringWheelStatus, int driverPosition) throws PopupBuilderException {
        mDriverSeatView = DriverSeatViewBuilder.Builder
                .newInstance(context)
                .setHeatedLevel(mDrvHeatedLevel)
                .setVentedLevel(mDrvVentedLevel)
                .setHeatedWheelLevel(mHeatedWheelLevel)
                .setHeatedStatus(drvHeatedStatus)
                .setVentedStatus(drvVentedStatus)
                .setHeatedWheelStatus(heatedSteeringWheelStatus)
                .setDriverPosition(driverPosition)
                .build();
    }

    /**
     * @brief Method to get the passenger temp view.
     * @param context Current context.
     * @param mPsgrHeatedLevel Current heated seat status.
     * @param mPsgrVentedLevel Current vented seat status.
     * @param psgrHeatedStatus status value.
     * @param psgrVentedStatus status value.
     * @param psgrHeatedWheelLevel status value.
     * @param psgrHeatedWheelStatus status value.
     */
    private void createPassengerSeatView(Context context, int mPsgrHeatedLevel, int mPsgrVentedLevel,
                                         int psgrHeatedStatus,
                                         int psgrVentedStatus,
                                         int driverPosition,
                                         int psgrHeatedWheelLevel,
                                         int psgrHeatedWheelStatus) throws PopupBuilderException {
        mPassengerSeatView = PassengerSeatViewBuilder.Builder
                .newInstance(context)
                .setHeatedLevel(mPsgrHeatedLevel)
                .setVentedLevel(mPsgrVentedLevel)
                .setHeatedStatus(psgrHeatedStatus)
                .setVentedStatus(psgrVentedStatus)
                .setDriverPosition(driverPosition)
                .setHeatedWheelLevel(psgrHeatedWheelLevel)
                .setHeatedWheelStatus(psgrHeatedWheelStatus)
                .build();
    }

    /**
     * @breif Method to create the Remote view for the driver and passenger.
     * @param context Current context.
     * @param drvSide driver position.
     * @return Remote views.
     */
    private RemoteViews createDriverPassengerOffTempView(Context context, int drvSide, int sync,
                                                         int zone, boolean psgTempAvail) {
        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.climate_temp_seat_off_popup);
        int size = ScreenResolution.getInstance(context.getApplicationContext()).getScreenSize();
        if (sync == HvacServiceInterfaceConstants.SyncStatus.ON) {
            if (psgTempAvail) {
                if (drvSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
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
            } else {
                if (drvSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
                    views.addView(R.id.driver_temp_view, mDriverTempView.getRemoteViews());
                    views.addView(R.id.driver_seat_view, mDriverSeatView.getRemoteView());
                    if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        views.setViewVisibility(R.id.right_parent_container, View.INVISIBLE);
                    } else {
                        views.setViewVisibility(R.id.right_container, View.INVISIBLE);
                    }
                } else {
                    views.addView(R.id.passenger_temp_view, mDriverTempView.getRemoteViews());
                    views.addView(R.id.passenger_seat_view, mDriverSeatView.getRemoteView());
                    if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        views.setViewVisibility(R.id.left_parent_container, View.INVISIBLE);
                    } else {
                        views.setViewVisibility(R.id.left_container, View.INVISIBLE);
                    }
                }
            }
        } else if (zone == ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP
                || zone == ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT
                || zone == ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT) {
            if (drvSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
                views.addView(R.id.driver_temp_view, mDriverTempView.getRemoteViews());
                views.addView(R.id.driver_seat_view, mDriverSeatView.getRemoteView());
                if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    views.setViewVisibility(R.id.right_parent_container, View.INVISIBLE);
                } else {
                    views.setViewVisibility(R.id.right_container, View.INVISIBLE);
                }
            } else {
                views.addView(R.id.passenger_temp_view, mDriverTempView.getRemoteViews());
                views.addView(R.id.passenger_seat_view, mDriverSeatView.getRemoteView());
                if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    views.setViewVisibility(R.id.left_parent_container, View.INVISIBLE);
                } else {
                    views.setViewVisibility(R.id.left_container, View.INVISIBLE);
                }
            }

        } else if (zone == ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP
                || zone == ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT) {
            if (drvSide == ClimatePopUpConstant.DEFAULT_DRIVER_POSITION) {
                if (psgTempAvail) {
                    views.addView(R.id.passenger_temp_view, mPassengerTempView.getRemoteViews());
                } else {
                    views.setViewVisibility(R.id.passenger_temp_view, View.GONE);
                    views.setViewVisibility(R.id.right_temp_view_bg, View.GONE);
                }
                views.addView(R.id.passenger_seat_view, mPassengerSeatView.getRemoteView());
                if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    views.setViewVisibility(R.id.left_parent_container, View.INVISIBLE);
                } else {
                    views.setViewVisibility(R.id.left_container, View.INVISIBLE);
                }

            } else {
                if (psgTempAvail) {
                    views.addView(R.id.driver_temp_view, mPassengerTempView.getRemoteViews());
                } else {
                    views.setViewVisibility(R.id.driver_temp_view, View.GONE);
                    views.setViewVisibility(R.id.left_temp_view_bg, View.GONE);
                }
                views.addView(R.id.driver_seat_view, mPassengerSeatView.getRemoteView());
                if (size == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || size == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    views.setViewVisibility(R.id.right_parent_container, View.INVISIBLE);
                } else {
                    views.setViewVisibility(R.id.right_container, View.INVISIBLE);
                }
            }
        } else {
            TraceLog.log(ClimatePopUpConstant.TAG, "Case not checked");
        }

        return views;
    }

    /**
     * @breif Method to add the close pending intent for the clicking out side.
     * @param views Remote views.
     * @param context Current context.
     */
    private void addAllEvent(RemoteViews views, Context context) {

        if (mDriverTempView != null) {
            Intent closeIntent = mDriverTempView.createActionIntent(context);
            closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);

            PendingIntent closePendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(), ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE,
                            closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.climate_off_view_container, closePendingIntent);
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


            Intent leftOnIntent = mDriverTempView.createActionIntent(context);
            leftOnIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON);
            PendingIntent leftOnPendingIntent = PendingIntent
                    .getBroadcast(context, ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON,
                            leftOnIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.left_climate_popup_on_text, leftOnPendingIntent);
            mList.add(leftOnIntent);

            Intent rightOnIntent = mDriverTempView.createActionIntent(context);
            rightOnIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON);
            PendingIntent rightOnPendingIntent = PendingIntent
                    .getBroadcast(context, ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON,
                            rightOnIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.right_climate_popup_on_text, rightOnPendingIntent);
            mList.add(rightOnIntent);
        }
        if (mPassengerTempView != null) {
            Intent closeIntent = mPassengerTempView.createActionIntent(context);
            closeIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE);

            PendingIntent closePendingIntent = PendingIntent
                    .getBroadcast(context.getApplicationContext(), ClimatePopUpConstant.StatusPopUpRequestCode.CLOSE,
                            closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.climate_off_view_container, closePendingIntent);
            mList.add(closeIntent);

            Intent leftOnIntent = mPassengerTempView.createActionIntent(context);
            leftOnIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON);
            PendingIntent leftOnPendingIntent = PendingIntent
                    .getBroadcast(context, ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON,
                            leftOnIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.left_climate_popup_on_text, leftOnPendingIntent);
            mList.add(leftOnIntent);

            Intent rightOnIntent = mPassengerTempView.createActionIntent(context);
            rightOnIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                    ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON);
            PendingIntent rightOnPendingIntent = PendingIntent
                    .getBroadcast(context, ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_POWER_ON,
                            rightOnIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.right_climate_popup_on_text, rightOnPendingIntent);
            mList.add(rightOnIntent);
        }
    }

    /**
     * @breif Method to set the driver side on text.
     */
    private void setDriverOnText() {
        String onText = Utils.getStringResource(mContext, UiResourceConstants.CF_CLIMATE_POPUP_ON_TEXT);
        mRemoteView.setTextViewText(R.id.left_climate_popup_on_text, onText);
    }

    /**
     * @breif Method to set the passenger side on text.
     */
    private void setPassengerOnText() {
        String onText = Utils.getStringResource(mContext, UiResourceConstants.CF_CLIMATE_POPUP_ON_TEXT);
        mRemoteView.setTextViewText(R.id.right_climate_popup_on_text, onText);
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
        int[] seatIds = null;
        int[] seatPsIds = null;
        List<Integer> intList = new ArrayList<>();
        if (mDriverSeatView != null) {
            seatIds = mDriverSeatView.getButtonIds();
        }
        if (mPassengerSeatView != null) {
            seatPsIds = mPassengerSeatView.getButtonIds();
        }

        int[] ids = new int[]{R.id.climate_off_view_container, R.id.left_climate_popup_on_text,
            R.id.right_climate_popup_on_text};

        intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(ids));
        if (seatIds != null) {
            intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatIds));
        }

        if (seatPsIds != null) {
            intList.addAll(ClimatePopupUtil.getInstance().convertIdToList(seatPsIds));
        }

        int[] buttons = ClimatePopupUtil.getInstance().convertIntegers(intList);
        reqInfo.setOperationEnabledParts(buttons);
        reqInfo.setOperationEnabled(true);
        reqInfo.setCanceledOnTouchOutside(true);
        mButtonsIds = buttons;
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
    public boolean isSupportedValueType(int type) {
        boolean isSupported;
        isSupported = type == ClimatePopUpConstant.ValueType.DRIVER_HEATED_CHANGED
                || type == ClimatePopUpConstant.ValueType.DRIVER_VENTED_CHANGED
                || type == ClimatePopUpConstant.ValueType.HEATED_WHEEL_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_HEATED_CHANGED
                || type == ClimatePopUpConstant.ValueType.PASSENGER_VENTED_CHANGED;
        return isSupported;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverVentedSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverVentedSeatStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverVentedTextSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverVentedSeatTextStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverVentedColorSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverVentedSeatColorStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_VENTED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateDriverHeatedSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverHeatedSeatStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                bundle = null;
            }
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverHeatedTextSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverHeatedSeaTextStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                bundle = null;
            }
        }
        return bundle;
    }

    @Override
    public Bundle updateDriverHeatedColorSeat(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateDriverHeatedSeatColorStatus(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                bundle = null;
            }
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated wheal seat level.
     * @param level status level.
     */
    @Override
    public Bundle updateHeatedWheal(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateHeatedWheelStatus(level);
            } catch (OutOfRangeException e) {
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
                bundle = null;
            }
        }

        return bundle;
    }

    @Override
    public Bundle updateHeatedTextWheal(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateHeatedWheelTextStatus(level);
            } catch (OutOfRangeException e) {
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
                bundle = null;
            }
        }
        return bundle;
    }

    @Override
    public Bundle updateHeatedColorWheal(int level) {
        Bundle bundle = null;
        if (mDriverSeatView != null) {
            try {
                bundle = mDriverSeatView.updateHeatedWheelTextColorStatus(level);
            } catch (OutOfRangeException e) {
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_HEATED_WHEEL_UPDATE_ERROR, e.getMessage());
                bundle = null;
            }
        }
        return bundle;
    }

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    @Override
    public Bundle updatePassengerVentedSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgVentedSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                        e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedTextSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgVentedTextSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                        e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerVentedColorSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgVentedColorSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_VENTED_UPDATE_ERROR,
                        e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    @Override
    public Bundle updatePassengerHeatedSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgHeatedSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedTextSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgHeatedTextSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
        }
        return bundle;
    }

    @Override
    public Bundle updatePassengerHeatedColorSeat(int level) {
        Bundle bundle = null;
        if (mPassengerSeatView != null) {
            try {
                bundle = mPassengerSeatView.updatePsgHeatedColorSeatLevel(level);
            } catch (OutOfRangeException e) {
                LOG_UTILITY.warn(ClimatePopUpConstant.LOG_CLIMATE_COMFORT_PSG_HEATED_UPDATE_ERROR, e.getMessage());
                TraceLog.exceptionLog(ClimatePopUpConstant.TAG, e);
            }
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
        private int mSyncStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mDriverTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mPassengerTemp = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the context.
         */
        private int mDrvVentedLevel = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mDrvHeatedLevel = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mHeatedWheelLevel = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mPsgrVentedLevel = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mPsgrHeatedLevel = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mDrvVentedStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mDrvHeatedStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mHeatedWheelStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mPsgrVentedStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;

        /**
         * Instance of the context.
         */
        private int mPsgrHeatedStatus = HvacServiceInterfaceConstants.SyncStatus.OFF;


        /**
         * Instance of the context.
         */
        private int mDriverPosition = ClimatePopUpConstant.DEFAULT_DRIVER_POSITION;

        /**
         * Instance of the context.
         */
        private Point mPoint = null;

        /**
         * set Driver or Passenger zone
         */
        private int mZone;

        /**
         * set passenger temp availability
         */
        private boolean mPsgTempAvail;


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
         * @brief Method to set the command.
         * @param driverPosition set sync value.
         * @return Class instance.
         */
        public Builder setDriverPosition(int driverPosition) {
            this.mDriverPosition = driverPosition;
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
         * @breif Method to set the points details.
         * @param heatedLevel heated wheel level.
         * @return Current instance.
         */
        public Builder setHeatedLevel(int heatedLevel) {
            this.mHeatedWheelLevel = heatedLevel;
            return this;
        }


        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public StatusDrvPsgTempSeatOffPopUp build() throws PopupBuilderException {
            return new StatusDrvPsgTempSeatOffPopUp(this);
        }

        /**
         * @breif Method to set the driver heated status details.
         * @param drvHeatedLevel driver heated status
         * @return Current instance.
         */
        public Builder setDriverHeatedLevel(int drvHeatedLevel) {
            this.mDrvHeatedLevel = drvHeatedLevel;
            return this;
        }

        /**
         * @breif Method to set the driver vented status details.
         * @param drvVentedLevel driver vented status
         * @return Current instance.
         */
        public Builder setDriverVentedLevel(int drvVentedLevel) {
            this.mDrvVentedLevel = drvVentedLevel;
            return this;
        }

        /**
         * @breif Method to set the Passenger heated seat level details.
         * @param psgHeatedLevel passenger heated status
         * @return Current instance.
         */
        public Builder setPassengerHeatedLevel(int psgHeatedLevel) {
            this.mPsgrHeatedLevel = psgHeatedLevel;
            return this;
        }

        /**
         * @breif Method to set the Passenger vented seat level details.
         * @param psgVentedLevel passenger vented status
         * @return Current instance.
         */
        public Builder setPassengerVentedLevel(int psgVentedLevel) {
            this.mPsgrVentedLevel = psgVentedLevel;
            return this;
        }

        /**
         * @breif Method to set the Passenger vented seat level details.
         * @param heatedSteeringWheelLevel passenger vented status
         * @return Current instance.
         */
        public Builder setHeatedSteeringWheelLevel(int heatedSteeringWheelLevel) {
            this.mHeatedWheelLevel = heatedSteeringWheelLevel;
            return this;
        }

        /**
         * @breif Method to set the driver heated status details.
         * @param drvHeatedStatus driver heated status
         * @return Current instance.
         */
        public Builder setDriverHeatedStatus(int drvHeatedStatus) {
            this.mDrvHeatedStatus = drvHeatedStatus;
            return this;
        }

        /**
         * @breif Method to set the driver vented status details.
         * @param drvVentedStatus driver vented status
         * @return Current instance.
         */
        public Builder setDriverVentedStatus(int drvVentedStatus) {
            this.mDrvVentedStatus = drvVentedStatus;
            return this;
        }

        /**
         * @breif Method to set the Passenger heated seat level details.
         * @param psgHeatedSeat passenger heated status
         * @return Current instance.
         */
        public Builder setPassengerHeatedStatus(int psgHeatedSeat) {
            this.mPsgrHeatedStatus = psgHeatedSeat;
            return this;
        }

        /**
         * @breif Method to set the Passenger vented seat level details.
         * @param psgVentedSeat passenger vented status
         * @return Current instance.
         */
        public Builder setPassengerVentedStatus(int psgVentedSeat) {
            this.mPsgrVentedStatus = psgVentedSeat;
            return this;
        }

        /**
         * @breif Method to set the Passenger vented seat level details.
         * @param heatedSteeringWheelStatus passenger vented status
         * @return Current instance.
         */
        public Builder setHeatedSteeringWheelStatus(int heatedSteeringWheelStatus) {
            this.mHeatedWheelStatus = heatedSteeringWheelStatus;
            return this;
        }

        /**
         * @breif Method to set the zone.
         * @param zone Driver or Passenger zone
         * @return
         */
        public Builder setZone(int zone) {
            this.mZone = zone;
            return this;
        }

        /**
         * @breif Method to set the sync status.
         * @param sync Drv and Psg sync status
         * @return
         */
        public Builder setSync(int sync) {
            this.mSyncStatus = sync;
            return this;
        }

        /**
         * @breif Method to set passenger temp availability
         * @param psgTempAvail Psg temperature avail
         * @return
         */
        public Builder setPsgTempAvail(boolean psgTempAvail) {
            this.mPsgTempAvail = psgTempAvail;
            return this;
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
     * @breif Method to get the intent list.
     * @return Action intent list.
     */
    @Override
    public List<Intent> getIntentList() {
        return new ArrayList<>(mList);
    }
}