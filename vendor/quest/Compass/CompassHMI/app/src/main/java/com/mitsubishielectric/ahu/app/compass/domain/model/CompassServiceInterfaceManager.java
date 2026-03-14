/**
 * @file       CompassServiceInterfaceManager.java
 * @brief      CompassServiceInterfaceManager This class creates a connection with compass service
 *             class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.domain.model;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiConstant;
import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiLogIds;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceCallback;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief CompassServiceInterfaceManager class creates a connection with compass service class.
 */
public final class CompassServiceInterfaceManager extends ICompassServiceListener.Stub implements ServiceConnection {

    /**
     * Instance variable for CompassServiceInterfaceManager.
     */
    private static CompassServiceInterfaceManager sInstance;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;

    /**
     * Instance of CompassModel.
     */
    private CompassModel mCompassModel = null;

    private CompassDetailsItem mCompassDetailsItem = null;

    /**
     * Instance of ICompassServiceCallback.
     */
    private ICompassServiceCallback mCompassServiceCallback = null;

    /**
     * @brief To get the Instance of CompassServiceInterfaceManager.
     * @return Instance of CompassServiceInterfaceManager.
     */
    public static CompassServiceInterfaceManager getInstance() {

        if (sInstance == null) {
            sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
            sInstance = new CompassServiceInterfaceManager();
        }

        return sInstance;
    }

    /**
     * Method to Bind with compass service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        entryLog();
        Intent compassServiceIntent = new Intent();
        compassServiceIntent.setClassName(CompassHmiConstant.COMPASS_SERVICE_PACKAGE_NAME,
                CompassHmiConstant.COMPASS_SERVICE_PACKAGE_NAME
                        + CompassHmiConstant.COMPASS_SERVICE_CLASS_NAME);

        compassServiceIntent.putExtra(CompassHmiConstant.COMPASS_BINDER_TYPE,
                CompassHmiConstant.DEFAULT_BUNDLE_INT_VALUE);
        if (context.bindService(compassServiceIntent, this, Context
                .BIND_AUTO_CREATE)) {
            sLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_BIND_SERVICE_SUCCESS,
                    "Service binding successful");
        } else {
            sLogUtility.info(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_BIND_SERVICE_FAIL,
                    "Service binding failed");
        }

        exitLog();

    }

    /**
     * @brief Method to unbind service.
     * @param context : Context.
     */
    public void unbindService(Context context) {
        try {
            if (mCompassServiceCallback != null) {
                mCompassServiceCallback.unsubscribe(this);
            }
            mCompassServiceCallback = null;
            context.unbindService(this);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("unbind service", remoteException);
        } catch (NullPointerException nullPointerException) {
            TraceLog.exceptionLog("unbind service", nullPointerException);
        } catch (IllegalArgumentException illegalArgumentException) {
            TraceLog.exceptionLog("unbind service", illegalArgumentException);
        } finally {
            TraceLog.log(Log.WARN, "Crash check", "compass interface unbind finally");
            mCompassServiceCallback = null;
        }
    }

    /**
     * @brief Method to get Compass details.
     * @return  CompassDetailsItem : compass details.
     */
    public CompassDetailsItem getCompassDetails() {
        return mCompassDetailsItem;
    }

    /**
     * @brief Method to add Compass Model Listener
     * @param compassModel : CompassModel object
     */
    public void addMainModelNotifyListener(CompassModel compassModel) {
        this.mCompassModel = compassModel;
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        if (service != null) {
            mCompassServiceCallback = ICompassServiceCallback.Stub.asInterface(service);
            try {
                mCompassServiceCallback.subscribe(this);
                mCompassDetailsItem = mCompassServiceCallback.getCompassDetails();
                mCompassModel.onCompassServiceConnected();
            } catch (RemoteException remoteException) {
                sLogUtility.error(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_ON_SERVICE_CONNECTED_EXCEPTION,
                        "Service interface not found");
            }
        }

        exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();

        try {
            mCompassServiceCallback.unsubscribe(this);
            mCompassServiceCallback = null;
        } catch (RemoteException remoteException) {
            sLogUtility.warn(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_ON_SERVICE_DISCONNECTED_EXCEPTION,
                    "Service connection error");
        }

        exitLog();
    }

    /**
     * @brief Notify date change.
     * @param day : Current day.
     * @param date : Current date.
     */
    @Override
    public void notifyDate(String day, String date) {
        entryLog();
        log(Log.DEBUG, CompassHmiConstant.TAG, "day " + day + " date " + date);
        sLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_NOTIFY_DATE_DATA,
                "day " + day + " date " + date);
        mCompassModel.updateDate(day, date);

        exitLog();
    }

    /**
     * @brief Notify status change of direction.
     * @param direction : Current direction in which vehicle is moving.
     * @param degree : Current degree of direction.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     * @param lofcStatus : LOFC Status
     */
    @Override
    public void notifyStatus(String direction, int degree, double latitude, double longitude, boolean lofcStatus) {
        entryLog();

        if (lofcStatus) {
            log(Log.DEBUG, CompassHmiConstant.TAG, "direction " + direction + " degree "
                    + degree + " longitude " + longitude + " latitude " + latitude);
            sLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_MANAGER_NOTIFY_STATUS_DATA,
                    "direction " + direction + " degree " + degree + " longitude "
                            + longitude + " latitude " + latitude);
        }
        int degreeOfDirection = degree;
        mCompassModel.notifyStatus(direction, degreeOfDirection, latitude, longitude);

        exitLog();
    }
}
