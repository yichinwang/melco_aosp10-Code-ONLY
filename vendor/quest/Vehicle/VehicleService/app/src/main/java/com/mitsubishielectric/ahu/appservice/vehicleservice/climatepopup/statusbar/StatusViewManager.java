/**
 * @file StatusViewManager.java
 * @brief StatusViewManager class provides all functionality related
 *     to status bar manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.statusbar;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to manage the Status bar update.
 */
class StatusViewManager {

    /**
     * Instance of the context.
     */
    private Context mContext;

    /**
     * @breif Default constructor.
     */
    StatusViewManager() {
    }

    /**
     * @brief Method to set the current context.
     * @param context Current context instance value.
     */
    void setContext(Context context) {
        mContext = context;
    }

    /**
     * @brief Method to get the temp off remote view.
     * @param zone Temp zone
     * @return Remote views data.
     */
    RemoteViews createTempOffRemoteView(int zone) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            String tempString = UiResourceConstants.CF_TEXT_TEMP_DASH;
            int actionId;
            int requestCode;
            int driverSide = ClimatePopupUtil.getInstance().getTempDriverSide();
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_TEMP;
                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_view);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_right_view);
                }
            } else {
                actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_TEMP;
                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_right_view);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_view);
                }
            }

            views.setTextViewText(R.id.btn_temp, tempString);
            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_temp_layout, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }

    /**
     * @brief Method to get the left side remote view instance.
     * @param zone Temp zone
     * @return Remote views data.
     */
    RemoteViews createTempRemoteView(int zone, int tempIndex) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            String tempString = ClimatePopupUtil.getInstance().getRelatedTemp(mContext, tempIndex);
            if (tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MAX)
                || tempString.equalsIgnoreCase(UiResourceConstants.CF_TEXT_TEMP_MIN)) {
                tempString = Utils.getStringResource(mContext, tempString);
            } else {
                tempString = tempString + ClimatePopUpConstant.DEGREE_SYMBOL;
            }


            int actionId;
            int requestCode;
            int driverSide = ClimatePopupUtil.getInstance().getTempDriverSide();
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_TEMP;
                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_view);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_right_view);
                }

            } else {
                actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_TEMP;
                if (driverSide == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_right_view);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_view);
                }
            }


            views.setTextViewText(R.id.btn_temp, tempString);
            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_temp_layout, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }


    /**
     * @brief Method to get the left side remote view instance.
     * @param zone Temp zone
     * @return Remote views data.
     */
    RemoteViews createManualTempRemoteView(int zone, int tempIndex) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            views = new RemoteViews(mContext.getPackageName(), R.layout.status_temp_manual_container);
            views.setViewPadding(R.id.manual_temp_bar, 0, getManualProgressPending(mContext, tempIndex),
                0, 0);
            int actionId;
            int requestCode;
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_TEMP;
            } else {
                actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_TEMP;
            }

            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.manual_temp, onClickPendingIntent);
        }
        TraceLog.exitLog();
        return views;
    }

    /**
     * @brief Method to get the left side remote view instance.
     * @param zone Temp zone
     * @return Remote views data.
     */
    RemoteViews createHeatedRemoteView(int zone, int status) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            int actionId;
            int requestCode;
            Bitmap bitmap;
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_COMFORT;
                bitmap = ClimatePopupUtil.getInstance()
                    .getDriverHeatedBitmap(mContext, status);
            } else {
                actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_COMFORT;
                bitmap = ClimatePopupUtil.getInstance()
                    .getPassengerHeatedBitmapStatusBar(mContext, status);
            }

            views = new RemoteViews(mContext.getPackageName(), R.layout.status_comfort_view);
            views.setImageViewBitmap(R.id.btn_comfort_img, bitmap);

            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_comfort, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }

    /**
     * @brief Method to get the left side remote view instance.
     * @param zone Temp zone
     * @return Remote views data.
     */
    RemoteViews createVentedRemoteView(int zone, int status) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            int actionId;
            int requestCode;
            Bitmap bitmap;
            if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_COMFORT;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_COMFORT;
                bitmap = ClimatePopupUtil.getInstance()
                    .getDriverVentedBitmap(mContext, status);
            } else {
                actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_COMFORT;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_COMFORT;
                bitmap = ClimatePopupUtil.getInstance()
                    .getPassengerVentedStatusBarBitmap(mContext, status);
            }

            views = new RemoteViews(mContext.getPackageName(), R.layout.status_comfort_view);
            views.setImageViewBitmap(R.id.btn_comfort_img, bitmap);

            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
                requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_comfort, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }


    /**
     * @brief Method to get the left side remote view instance.
     * @return Remote views data.
     */
    RemoteViews createHeatedStaringRemoteView(int status) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        if (mContext == null) {
            views = null;
        } else {
            Bitmap bitmap = ClimatePopupUtil.getInstance()
                .getHeatedWheelBitmap(mContext, status);
            views = new RemoteViews(mContext.getPackageName(), R.layout.status_comfort_wheel_view);
            views.setImageViewBitmap(R.id.btn_comfort_img, bitmap);
            int actionId = ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT;
            int requestCode = ClimatePopUpConstant.StatusBarRequestCode.STARING_COMFORT;
            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent
                .getBroadcast(mContext.getApplicationContext(), requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_comfort_wheel, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }

    /**
     * @brief Method to get the empty remote view instance.
     * @return  Remote views data.
     */
    RemoteViews createEmptyRemoteView(int zone, int featureId) throws OutOfRangeException {
        TraceLog.entryLog();
        RemoteViews views;
        int actionId = -1;
        int requestCode = -1;
        if (mContext == null) {
            views = null;
        } else {
            views = new RemoteViews(mContext.getPackageName(), R.layout.status_comfort_empty_view);
            if (featureId == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.HEATED_STEERING_WHEEL) {
                actionId = ClimatePopUpConstant.StatusBarActionType.STARING_COMFORT;
                requestCode = ClimatePopUpConstant.StatusBarRequestCode.STARING_COMFORT;
            } else if (featureId == ComfortSeatInterfaceConstants.ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT) {
                if (zone == HvacServiceInterfaceConstants.TempZone.DRIVER) {
                    actionId = ClimatePopUpConstant.StatusBarActionType.DRIVER_TEMP;
                    requestCode = ClimatePopUpConstant.StatusBarRequestCode.DRIVER_TEMP;
                } else {
                    actionId = ClimatePopUpConstant.StatusBarActionType.PASSENGER_TEMP;
                    requestCode = ClimatePopUpConstant.StatusBarRequestCode.PASSENGER_TEMP;
                }
            }
            Intent intent = new Intent(mContext.getApplicationContext(), StatusBarViewReceiver.class);
            intent.setAction(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_ACTION);
            intent.putExtra(ClimatePopUpConstant.StatusIntentDetails.CLIMATE_STATUS_DATA, actionId);

            PendingIntent onClickPendingIntent = PendingIntent
                    .getBroadcast(mContext.getApplicationContext(), requestCode, intent,
                            PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.btn_empty_comfort, onClickPendingIntent);
        }

        TraceLog.exitLog();
        return views;
    }

    /**
     * @brief Method to update the progress pending value
     * @return Calculated progress pending.
     */
    private int getManualProgressPending(Context context, int tempIndex) throws OutOfRangeException {
        if (tempIndex < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || tempIndex > ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SEVEN) {
            throw new OutOfRangeException("Temp range error : " + tempIndex);
        }
        int maxPadding = context.getResources()
            .getInteger(R.integer.status_manual_max_padding);
        int paddingPx;
        if (tempIndex == ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX) {
            paddingPx = ClimatePopUpConstant.TemperatureRange.RANGE_ZERO;
        } else if (tempIndex == ClimatePopUpConstant.TemperatureRange.RANGE_ZERO) {
            paddingPx = maxPadding;
        } else {
            double unit = (float) maxPadding / ClimatePopUpConstant.TemperatureRange.RANGE_TWENTY_SIX;
            paddingPx = (int) Math.round(maxPadding - (tempIndex * unit));
        }
        return paddingPx;
    }
}
