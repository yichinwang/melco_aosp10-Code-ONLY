/**
 * @file       EtServiceManager.java
 * @brief      EtServiceManager provides all functionality related to EtService
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief EtServiceManager provides all functionality related to EtService
 */
public class EtServiceManager implements IEtServiceManager, IEtFormatDataChangeNotify,
        StatusBarSupport.OnInitializedListener {

    /**
     * Member variable to hold the static instance of EtServiceManager.
     */
    private static EtServiceManager sEtServiceManager;


    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of EtFormatter.
     */
    private EtFormatter mEtFormatter;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final RemoteCallbackList<IEtServiceListener> mCallbacks = new
            RemoteCallbackList<>();

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to hold the value of external temperature
     */
    private int mExtTempValue = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;

    /**
     * Member variable to hold the unit of temperature
     */
    private int mExtTempUnit = EtServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the status of External Temperature Sensor
     */
    private int mExtTempSensorPresentStatus = EtServiceConstants.INVALID_INT_VALUE;

    /**
     * Member variable to hold the status of Temperature Display
     */
    private int mTempDisplayPresentStatus = EtServiceConstants.INVALID_INT_VALUE;

    /**
     * Instance of StatusBar
     */
    private  StatusBarSupport mStatusBarSupport;

    /**
     * Member variable to hold the status of External Temperature String value.
     */
    private  String mTempString;

    /**
     * Member variable to hold the status of External Temperature String view.
     */
    private RemoteViews mEtRemoteViews;


    /**
     * Member variable to hold the status of External Temperature String view hash.
     */
    private int mEtRemoteViewsHashcode;


    /**
     * Member variable to hold the status of External Temperature String view priority.
     */
    private int mEtPriority = EtServiceConstants.EXTERNAL_TEMPERATURE_PRIORITY;

    /**
     * Member variable to hold the screen Size.
     */
    private int mScreenSize;

    /**
     * Variable to store letter size
     */
    private final int mLetterSize = 20;

    /**
     * Variable to store letter size
     */
    private final int mNotificationId = 7867;

    /**
     * Member variable to hold the instance of Temp text update timer.
     */
    private Timer mTempTimer = new Timer(EtServiceConstants.TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTempTimer.stop();
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "TempString :"
                    + mTempString + "," + " Time : " + +System.currentTimeMillis());
            mLoggerInstance.info(VehicleServiceLogId.ET_STATUS_BAR_STRING, mTempString);
            if (mStatusBarSupport != null) {
                mStatusBarSupport.updateOutsideTemperature(mTempString);
            } else {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "mStatusBarSupport:Null");
            }
            exitLog();
        }
    };

    /**
     * Default constructor
     */
    private EtServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mEtFormatter = new EtFormatter();
        mEtFormatter.subscribeEtFormatListener(this);
        exitLog();
    }

    /**
     * @brief Method to get static instance of EtServiceManager.
     * @return EtServiceManager : Instance of EtServiceManager.
     */
    public static EtServiceManager getInstance() {
        entryLog();
        if (sEtServiceManager == null) {
            synchronized (EtServiceManager.class) {
                sEtServiceManager = new EtServiceManager();
            }
        }
        exitLog();
        return sEtServiceManager;
    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mContext = context;
            mEtFormatter.setContext(context);
            StatusBarSupport.init(mContext);
            StatusBarSupport.getInstance(this);
            mEtRemoteViews  = new RemoteViews(mContext.getPackageName(), R.layout.status_et_view);
            mScreenSize = ScreenResolution.getInstance(context.getApplicationContext()).getScreenSize();
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_SRV_MNGR_NULL_CONTEXT);
        }
        exitLog();
    }

    /**
     * @breif Status bar initialization.
     * @param statusBarSupport Instance object.
     */
    @Override
    public void onReady(StatusBarSupport statusBarSupport) {
        mStatusBarSupport = statusBarSupport;
        if (mStatusBarSupport != null) {
            mStatusBarSupport.updateOutsideTemperature(mTempString);
        }
    }

    /**
     * @brief  This interface provides value of the particular kind.
     * @param  kind : Kind constant of EtService.
     * @return int : Value of the kind.
     */
    @Override
    public int getStatus(int kind) {
        entryLog();
        int value = EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        if (kind == EtServiceInterfaceConstants.Kind.ET_UNIT) {
            value = mExtTempUnit;
        } else if (kind == EtServiceInterfaceConstants.Kind.ET_VALUE) {
            value = mExtTempValue;
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_ET_GET_STATUS_INVALID_KIND, kind);
        }
        exitLog();
        return value;
    }

    /**
     * @brief  This interface subscribes the listener of IEtServiceListener.
     * @param  listener : Instance of IEtServiceListener.
     */
    @Override
    public void subscribeEtServiceListener(IEtServiceListener listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.register(listener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_SUBSCRIBE_IETSERVICELISTENER_NULL);
        }
        exitLog();
    }

    /**
     * @brief  This interface unsubscribes the listener of IEtServiceListener.
     * @param  listener : Instance of IEtServiceListener.
     */
    @Override
    public void unsubscribeEtServiceListener(IEtServiceListener listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.unregister(listener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_UNSUBSCRIBE_IETSERVICELISTENER_NULL);
        }
        exitLog();
    }

    /**
     * @brief This method will be notified by EtFormatter when there is a change in External
     *        Temperature related data.
     * @param kind : Kind constant of EtService.
     * @param value : Value of the kind.
     */
    @Override
    public void notifyStatus(int kind, int value) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "EtService notify Kind " + kind
                + " value " + value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_STATUS_VALUE, value);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_STATUS_KIND, kind);

        if (kind == EtServiceInterfaceConstants.Kind.ET_UNIT) {
            mExtTempUnit = value;
        } else if (kind == EtServiceInterfaceConstants.Kind.ET_VALUE) {
            mExtTempValue = value;
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ET_MANAGER_UNHANDLED_NOTIFY_KIND,
                    kind);
        }

        updateStatusBar();
        synchronized (sLockObj) {
            int broadcastCount = mCallbacks.beginBroadcast();
            for (int index = 0; index < broadcastCount; index++) {
                try {
                    mCallbacks.getBroadcastItem(index).notifyStatus(kind, value);
                } catch (RemoteException e) {
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_ET_NOTIFY_STATUS,
                            e.getMessage());
                    TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                }
            }
            mCallbacks.finishBroadcast();
        }
        exitLog();
    }

    /**
     * @brief This method will be notified with vehicle config values by EtFormatter.
     * @param kind : Proxi kind.
     * @param value : Proxi value.
     */
    @Override
    public void notifyConfigValue(String kind, int value) {
        entryLog();
        if (kind.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR)) {
            mExtTempSensorPresentStatus = value;
            updateStatusBar();
        } else if (kind.equalsIgnoreCase(VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY)) {
            mTempDisplayPresentStatus = value;
            updateStatusBar();
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ET_MANAGER_UNHANDLED_NOTIFY_CONFIG_KIND,
                    kind);
        }

        exitLog();
    }

    /**
     * @brief This method will be notified by EtFormatter when there is a need to update a Temprature
     *        data in Status bar.
     * @param value : External temperature value and unit.
     */
    public void setStatusBarTempText(String value) {
        entryLog();
        if (mContext != null) {
            mTempString = value;
            if (!mTempTimer.isRunning()) {
                if (mStatusBarSupport != null) {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "TempString :"
                            + mTempString + "," + " Time : " + +System.currentTimeMillis());
                    mStatusBarSupport.updateOutsideTemperature(mTempString);
                } else {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "mStatusBarSupport:Null");
                }
                mTempTimer.start();
            }
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Temp value updated " + value);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ET_SET_TEMP_VALUE, value);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_SET_STATUSBAR_NULL_CONTEXT);
        }
        exitLog();
    }

    /**
     * @brief Method to get color bitmap
     * @param text : First letter of account name
     * @param colorText : color of text
     * @param backgroundcolor : backgroundcolor
     * @return Bitmap : bitmap of color based avatar
     */
    private Bitmap getColorBasedBitmap(String text, int colorText, int backgroundcolor) {
        float xTmpIncrement = 0;
        entryLog();
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setTextSize(mLetterSize);
        paint.setColor(colorText);
        Bitmap image = Bitmap.createBitmap(58, 58, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawColor(backgroundcolor);
        float measuredTextWidth = paint.measureText(text);
        double xOffset = (((double) canvas.getWidth() - measuredTextWidth) / 2);
        double yOffset = (((double) (canvas.getHeight()) / 2) - (((double)
                paint.descent()
                + (double) paint.ascent()) + ((double)
                5 / 2)));
        if (text.length() == 5) {
            xTmpIncrement += 1;
        } else if (text.length() == 4) {
            xTmpIncrement -= 1;
        }  else if (text.length() == 3) {
            //xTmpIncrement -= 2;
        } else if (text.contains(EtServiceConstants.DASHES)) {
            xTmpIncrement -= 1;
        } else {
            xTmpIncrement = 0;
        }
        canvas.drawText(text, (float) (Math.round((xOffset + xTmpIncrement) * 100.0) / 100.0),
                (float) (Math.round((yOffset - 12) * 100.0) / 100.0), paint);
        canvas.drawText(Utils.getStringResource(mContext,
                EtServiceConstants.ResourceConstant.EXT),
                (float) 12,
                (float) (Math.round((yOffset + 10) * 100.0) / 100.0), paint);
        return image;
    }

    /**
     * @brief This method updates External Temperature value to Status bar..
     */
    private void updateStatusBar() {
        entryLog();
        String temperature = null;
        if (mEtFormatter.getVehicleModel().equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString
                .G_CHEROKEE) || mUtil.isDT25() || mUtil.isPNetArchitecture()) {
            if (mTempDisplayPresentStatus != EtServiceConstants.ProxyStatus.ABSENT) {
                setStatusBarTempText(Integer.toString(mExtTempValue));
            } else {
                mLoggerInstance.debug(VehicleServiceLogId
                        .VEHICLE_SERVICE_INVALID_UPDATE_STATUSBAR_TEMP_NOT_PRESENT, mTempDisplayPresentStatus);
            }
        } else {
            if (mExtTempSensorPresentStatus == EtServiceConstants.ProxyStatus.PRESENT) {
                setStatusBarTempText(Integer.toString(mExtTempValue));
            } else {
                mLoggerInstance.debug(VehicleServiceLogId
                        .VEHICLE_SERVICE_INVALID_UPDATE_STATUSBAR_TEMP_NOT_PRESENT, mExtTempSensorPresentStatus);
            }
        }
        exitLog();
    }

    /**
     * @brief This method provides temperature unit.
     * @return String : Temperature unit value.
     */
    private String getTemperatureUnit() {
        entryLog();
        String unit = "";
        if (mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_CELSIUS) {
            unit = Utils.getStringResource(mContext, EtServiceConstants.ResourceConstant.UNIT_CELSIUS);
        } else if (mExtTempUnit == EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT) {
            unit = Utils.getStringResource(mContext, EtServiceConstants.ResourceConstant.UNIT_FAHRENHEIT);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "TEMP UNIT, VALUE :" + mExtTempUnit);
        }
        exitLog();
        return unit;
    }
}
