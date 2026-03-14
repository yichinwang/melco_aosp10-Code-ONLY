/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.utils;

import android.app.Application;
import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public final class VehiclePowerServiceManagerHelper {

    private static final String LOG_TAG = VehiclePowerServiceManagerHelper.class.getSimpleName();
    private static final String VPS_LOG = VehiclePowerServiceManagerHelper.class.getCanonicalName();

    private final Set<VehiclePowerServiceListener> mSubscribers = new CopyOnWriteArraySet<>();
    private PlatformServicesManager.ServiceStateChangedCallback mVPMCallback;
    private PlatformServicesManager mPlatformServicesManager;
    private Handler mBackgroundHandler;
    private HandlerThread mHandlerThread;

    private VehiclePowerServiceState mLastVPMState = VehiclePowerServiceState.VPM_UNDEFINED;
    private RemoteVPSListener mRemoteVPSListener;

    private VehiclePowerServiceManagerHelper() {
    }

    public static VehiclePowerServiceManagerHelper getInstance() {
        return VehiclePowerServiceManagerHelper.LazyHolder.INSTANCE;
    }

    //No need to tear down this object, subsequent call to init() method will not
    //acquire any additional resources
    //Lifecycle is tight to the process life span
    public void init(Context context) {
        if (!(context instanceof Application)) {
            GLog.w(LOG_TAG, "not a context of application was provided");
        }
        if (mPlatformServicesManager == null) {
            mPlatformServicesManager = new PlatformServicesManager(context);
        }
        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread(LOG_TAG + "_HandlerThread");
            mHandlerThread.start();
        }
        if (mBackgroundHandler == null) {
            mBackgroundHandler = new Handler(mHandlerThread.getLooper());
        }
    }

    private void notifyVehiclePowerServiceStateListener() {
        mSubscribers.forEach(s -> s.notifyVPMState(mLastVPMState));
    }

    public void subscribeVehiclePowerService(VehiclePowerServiceListener vehiclePowerServiceListener) {
        mBackgroundHandler.post(() -> {
            if (vehiclePowerServiceListener == null) {
                return;
            }
            if (mSubscribers.size() == 0) {
                mPlatformServicesManager.subscribeVPMService(mVPMCallback = getVPMCallback());
            }
            mSubscribers.add(vehiclePowerServiceListener);
            GLog.d(LOG_TAG, "new subscriber added: " + vehiclePowerServiceListener.getClass().getSimpleName());
            vehiclePowerServiceListener.notifyVPMState(mLastVPMState);
        });
    }

    public void unsubscribeVehiclePowerService(VehiclePowerServiceListener vehiclePowerServiceListener) {
        mBackgroundHandler.post(() -> {
            mSubscribers.remove(vehiclePowerServiceListener);
            GLog.d(LOG_TAG, "subscriber removed: " + vehiclePowerServiceListener.getClass().getSimpleName());
            if (mSubscribers.size() == 0 && mVPMCallback != null) {
                mPlatformServicesManager.unsubscribe(mVPMCallback);
                if (mRemoteVPSListener != null) {
                    try {
                        VehiclePowerServiceManager.getInstance().unsubscribe(mRemoteVPSListener, VPS_LOG);
                        mRemoteVPSListener = null;
                        mLastVPMState = VehiclePowerServiceState.VPM_UNDEFINED;
                    } catch (RemoteException e) {
                        GLog.w(LOG_TAG, "unsubscribe from VPM failed");
                    }
                }
            };
        });
    }

    private PlatformServicesManager.ServiceStateChangedCallback getVPMCallback() {
        return binder -> {
            if (binder == null) {
                return;
            }
            try {
                VehiclePowerServiceManager.setBinder(binder);
                mRemoteVPSListener = new RemoteVPSListener(VehiclePowerServiceManagerHelper.this);
                VehiclePowerServiceManager.getInstance().subscribeApp(mRemoteVPSListener, VPS_LOG);
            } catch (RemoteException e) {
                GLog.w(LOG_TAG, "Request to VPM failed");
            }
        };
    }

    private static class RemoteVPSListener extends IVehiclePowerServiceListener.Stub {

        private WeakReference<VehiclePowerServiceManagerHelper> mVehiclePowerServiceManagerHelper;

        public RemoteVPSListener(VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper) {
            GLog.d(LOG_TAG, "RemoteVPSListener: " + vehiclePowerServiceManagerHelper);
            mVehiclePowerServiceManagerHelper = new WeakReference<>(vehiclePowerServiceManagerHelper);
        }

        @Override
        public void onAppStart() throws RemoteException {
            GLog.d(LOG_TAG, "onAppStart()");
            VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper
                    = mVehiclePowerServiceManagerHelper.get();
            if (vehiclePowerServiceManagerHelper != null) {
                vehiclePowerServiceManagerHelper.setState(VehiclePowerServiceState.VPM_ON_APP_START);
            } else {
                GLog.w(LOG_TAG, "weak reference is null" );
            }
        }

        @Override
        public void onAppRestart() throws RemoteException {
            GLog.d(LOG_TAG, "onAppRestart()");
            VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper
                    = mVehiclePowerServiceManagerHelper.get();
            if (vehiclePowerServiceManagerHelper != null) {
                vehiclePowerServiceManagerHelper.setState(VehiclePowerServiceState.VPM_ON_APP_RESTART);
            } else {
                GLog.w(LOG_TAG, "weak reference is null" );
            }
        }

        @Override
        public void onAppStop() throws RemoteException {
            GLog.d(LOG_TAG, "onAppStop()");
            VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper
                    = mVehiclePowerServiceManagerHelper.get();
            if (vehiclePowerServiceManagerHelper != null) {
                vehiclePowerServiceManagerHelper.setState(VehiclePowerServiceState.VPM_ON_APP_STOP);
            } else {
                GLog.w(LOG_TAG, "weak reference is null" );
            }
        }

        @Override
        public void onAppResume() throws RemoteException {
            GLog.d(LOG_TAG, "onAppResume()");
            VehiclePowerServiceManagerHelper vehiclePowerServiceManagerHelper
                    = mVehiclePowerServiceManagerHelper.get();
            if (vehiclePowerServiceManagerHelper != null) {
                vehiclePowerServiceManagerHelper.setState(VehiclePowerServiceState.VPM_ON_APP_RESUME);
            } else {
                GLog.w(LOG_TAG, "weak reference is null" );
            }
        }
    }

    private void setState(VehiclePowerServiceState vpsState) {
        GLog.d(LOG_TAG, "setState " + vpsState);
        mBackgroundHandler.post(() -> {
                    mLastVPMState = vpsState;
                    notifyVehiclePowerServiceStateListener();
                    notifyVehiclePowerServiceManager();
                }
        );
    }

    private void notifyVehiclePowerServiceManager() {
        try {
            switch (mLastVPMState) {
                case VPM_ON_APP_STOP:
                    VehiclePowerServiceManager.getInstance().stopCompleteApp(VPS_LOG);
                    break;
                case VPM_ON_APP_START:
                    VehiclePowerServiceManager.getInstance().startComplete(VPS_LOG);
                    break;
                case VPM_ON_APP_RESTART:
                    VehiclePowerServiceManager.getInstance().restartCompleteApp(VPS_LOG);
                    break;
                case VPM_ON_APP_RESUME:
                    VehiclePowerServiceManager.getInstance().resumeCompleteApp(VPS_LOG);
                    break;
            }
        } catch (RemoteException ignored) {
            GLog.w(LOG_TAG, "setState stopProcessingComplete failed");
        }
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final VehiclePowerServiceManagerHelper INSTANCE = new VehiclePowerServiceManagerHelper();
    }

    public enum VehiclePowerServiceState {
        VPM_ON_APP_STOP,
        VPM_ON_APP_START,
        VPM_ON_APP_RESUME,
        VPM_ON_APP_RESTART,
        VPM_UNDEFINED
    }

    public interface VehiclePowerServiceListener {
        void notifyVPMState(VehiclePowerServiceState state);
    }
}
