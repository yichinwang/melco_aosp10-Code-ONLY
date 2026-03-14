package com.mitsubishielectric.ahu.appservice.ota.common.services;


import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.ArrayList;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_PACKAGE;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_MEDIA_SIRIUSXM;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION;

public class FeatureSet {

    // Taken from featuresetservice/Constants.java
    enum GeographicalRegion {
        NA,
        C_AMERICA,
        N_AMERICA,
        S_AMERICA,
        CARIBBEAN,
        EUROPE,
        AFRICA,
        MIDDLE_EAST,
        INDIA,
        C_ASIA,
        SE_ASIA,
        CHINA,
        JAPAN,
        KOREA,
        OCEANIA,
        ANTARTICA,
    }

    private IFeatureSetService mFeatureSetService = null;
    private static FeatureSet instance;
    private static ArrayList<FeatureSetListener> mObservers = new ArrayList<>();
    private static boolean isConnected = false;
    private ServiceConnection mFeatureSetConnector = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder service) {
            mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
            isConnected = true;
            MelcoPL.setIsRegionChina(getInstance().isRegionChina());
            notifyObservers(true);
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            mFeatureSetService = null;
            isConnected = false;
            notifyObservers(false);
        }
    };

    /**
     * Method to notify all listeners about connection or disconnection to service
     * @param isConnected true if connected, false if disconnected
     */
    private static void notifyObservers(boolean isConnected) {
        for (FeatureSetListener f: mObservers) {
            if (isConnected) {
                f.onServiceConnected();
            } else {
                f.onServiceDisconnected();
            }
        }
    }

    /**
     * Method to return the status of server availability
     * @return <code>true</code> if service is connected and ready for work
     *         <code>false</code> if service is disconnected
     */
    public static boolean isServiceAvailable() {
        return isConnected;
    }

    public static synchronized FeatureSet getInstance() {
        if (instance == null) {
            instance = new FeatureSet();
        }
        return instance;
    }

    /**
     * Method to return the status of server availability
     * @param observer observer notifier to notify
     */
    public synchronized void addObserver(FeatureSetListener observer) {
        mObservers.add(observer);
        if (isServiceAvailable()) {
            observer.onServiceConnected();
        }
    }

    /**
     * Method to connect to FeatureSetService
     * @param context context to be able to bind to FeatureSetService
     * @return <code>true</code> if service connected
     *         <code>false</code> if connection failed
     */
    public boolean init(Context context) {
        if (!isConnected) {
            boolean result = false;
            Intent intent = new Intent(FEATURE_SET_SERVICE_PACKAGE);
            intent.setClassName(FEATURE_SET_SERVICE_PACKAGE, FEATURE_SET_SERVICE_CLASS_NAME);
            result = context.bindService(intent, mFeatureSetConnector, Context.BIND_AUTO_CREATE);
            return result;
        } else {
            return true;
        }
    }

    /**
     * Method to return the current geographical region
     * @return <code>GeographicalRegion</code> enum of GeographicalRegion
     */
    public GeographicalRegion getGeographicalRegion() {
        if (!isConnected) {
            return null;
        }
        try {
            int result = mFeatureSetService.getIntFeature(FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());
            CommonLog.d(LibOtaCommonLog.LogID.FeatureSetReturnValue, Integer.toString(result));
            return GeographicalRegion.values()[result];
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.FeatureSetInternalError);
        }
        return null;
    }

    /**
     * Method to return is SXM chip is present on HU
     * @return <code>boolean</code> true if present, false if not
     */
    public boolean isSXMPresent() {
        if (!isConnected) {
            return false;
        }
        try {
            boolean res = mFeatureSetService.isAvailable(FEATURE_MEDIA_SIRIUSXM.getFeatureId());
            CommonLog.d(LibOtaCommonLog.LogID.FeatureSetReturnValue, Boolean.toString(res));
            return res;
        } catch (RemoteException e) {
            CommonLog.w(LibOtaCommonLog.LogID.FeatureSetInternalError);
        }
        return false;
    }

    /**
     * Method to return if the current region is China
     * @return <code>true</code> if China
     *         <code>false</code> if RoW
     */
    public boolean isRegionChina() {
        return getGeographicalRegion() == GeographicalRegion.CHINA;
    }
}
