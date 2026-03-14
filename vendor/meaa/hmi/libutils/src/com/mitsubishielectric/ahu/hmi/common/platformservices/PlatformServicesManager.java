/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.platformservices;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Pair;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.platformservicesprovider.IOnServiceStateChangedListener;
import com.mitsubishielectric.ahu.hmi.platformservicesprovider.IPlatformServicesProviderInterface;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by artur.menchenko@globallogic.com on 6/18/19.
 */
public final class PlatformServicesManager {
    private static final String LOG_TAG = PlatformServicesManager.class.getSimpleName();

    private static final String HMI_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.hmi";
    private static final String HMI_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.hmi.platformservicesprovider.PlatformServicesProviderService";

    private IPlatformServicesProviderInterface mPlatformServicesProviderInterface;

    private final Map<ServiceStateChangedCallback,
            Pair<ServiceType, IOnServiceStateChangedListener.Stub>> mActiveSubscriptions =
            new ConcurrentHashMap<>();
    private final Map<ServiceStateChangedCallback, ServiceType> mPendingSubscriptions =
            new ConcurrentHashMap<>();
    private final WeakReference<Context> mContext;

    private final Object mLock = new Object();

    private enum ServiceType {
        ISM, ESM, VPM, DDC, FFS, Popup, PersonalAccount, VehicleConfig, SystemSettings,
        ExternalInputKey, AudioManager, DeviceManager, CpuCom, TbmErrorsService, LidDataProvider
    }

    private ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            synchronized (mLock) {
                GLog.d(LOG_TAG, "onServiceConnected()");
                if (iBinder == null) {
                    GLog.w(LOG_TAG, "binder is null!");
                    return;
                }
                setPlatformServicesProviderInterface(IPlatformServicesProviderInterface.Stub.
                        asInterface(iBinder));
                subscribePending();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            GLog.d(LOG_TAG, "onServiceDisconnected()");
            onDisconnected();
            setPlatformServicesProviderInterface(null);
        }

        @Override
        public void onBindingDied(ComponentName name) {
            GLog.d(LOG_TAG, "onBindingDied()");
            onDisconnected();
            setPlatformServicesProviderInterface(null);
        }
    };

    private boolean isServiceConnected() {
        return mPlatformServicesProviderInterface != null;
    }

    public PlatformServicesManager(Context context) {
        mContext = new WeakReference<>(context);
    }

    private void onDisconnected() {
        GLog.d(LOG_TAG, "onDisconnected()");
        //move all active subscriptions to pending list.
        GLog.d(LOG_TAG, "Moving subscriptions to pending");

        mActiveSubscriptions.keySet().forEach((callback) -> {
            Pair<ServiceType, IOnServiceStateChangedListener.Stub> p =
                    mActiveSubscriptions.get(callback);
            mPendingSubscriptions.put(callback, p.first);
            GLog.v(LOG_TAG, callback.toString() + " " + p.first.toString());
        });

        mActiveSubscriptions.clear();
    }

    public void subscribeVehicleConfigService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.VehicleConfig);
    }

    public void subscribeESMService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.ESM);
    }

    public void subscribeSystemSettingsService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.SystemSettings);
    }

    public void subscribeISMService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.ISM);
    }

    public void subscribeVPMService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.VPM);
    }

    public void subscribePopupService(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.Popup);
    }

    public void subscribePersonalAccountService(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.PersonalAccount);
    }

    public void subscribeDriverDistractionControlService(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.DDC);
    }

    public void subscribeFeatureSetService(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.FFS);
    }

    public void subscribeExternalInputKeyService(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.ExternalInputKey);
    }

    public void subscribeAudioManager(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.AudioManager);
    }

    public void subscribeDeviceManager(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.DeviceManager);
    }

    public void subscribeCpuComService(
            final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.CpuCom);
    }

    public void subscribeTbmErrorsService(
            final ServiceStateChangedCallback callback) {
        GLog.d(LOG_TAG, "subscribeTbmErrorsService(); callback = " + callback);
        subscribeInternal(callback, ServiceType.TbmErrorsService);
    }

    public void subscribeLidDataProvider(final ServiceStateChangedCallback callback) {
        subscribeInternal(callback, ServiceType.LidDataProvider);
    }

    public void unsubscribe(final ServiceStateChangedCallback callback) {
        if (callback == null) {
            return;
        }
        GLog.v(LOG_TAG, "unsubscribe() " + callback.toString());
        Pair<ServiceType, IOnServiceStateChangedListener.Stub> p =
                mActiveSubscriptions.get(callback);
        if (p != null) {
            try {
                mPlatformServicesProviderInterface.unsubscribe(p.second);
            } catch (RemoteException ignored) {
            }
            mActiveSubscriptions.remove(callback);
        } else {
            mPendingSubscriptions.remove(callback);
        }
        if (mActiveSubscriptions.size() == 0 && mPendingSubscriptions.size() == 0) {
            //Last subscriber gone, lets disconnect the remote service
            unbindService();
        }
    }

    private void subscribePending() {
        GLog.v(LOG_TAG, "subscribePending()");
        mPendingSubscriptions.entrySet().forEach(entry -> {
                    subscribeInternal(entry.getKey(), entry.getValue());
                    GLog.v(LOG_TAG, entry.getKey().toString() + " "
                            + entry.getValue().toString());
                }
        );
        mPendingSubscriptions.clear();

    }

    private void subscribeInternal(final ServiceStateChangedCallback callback,
                                   ServiceType serviceType) {
        synchronized (mLock) {
            if (callback == null || serviceType == null) {
                return;
            }
            GLog.v(LOG_TAG, "subscribeInternal()" + callback.toString() +
                    " " + serviceType.toString());
            if (mActiveSubscriptions.size() == 0 && mPendingSubscriptions.size() == 0) {
                //First subscriber, lets connect remote service
                bindService();
            }
            if (!isServiceConnected()) {
                GLog.d(LOG_TAG, "not isServiceConnected()");
                mPendingSubscriptions.put(callback, serviceType);
                return;
            }
            if (mActiveSubscriptions.containsKey(callback)) {
                GLog.w(LOG_TAG, "Callback already registered " + callback);
                return;
            }
            final IOnServiceStateChangedListener.Stub remoteCallback = new RemoteServiceStateChangedListener(callback);
            mActiveSubscriptions.put(callback, new Pair<>(serviceType, remoteCallback));
            try {
                switch (serviceType) {
                    case ISM:
                        mPlatformServicesProviderInterface.subscribeISMService(remoteCallback);
                        return;
                    case VPM:
                        mPlatformServicesProviderInterface.subscribeVPMService(remoteCallback);
                        return;
                    case ESM:
                        mPlatformServicesProviderInterface.subscribeESMService(remoteCallback);
                        return;
                    case DDC:
                        mPlatformServicesProviderInterface.
                                subscribeDriverDistractionControlService(remoteCallback);
                        return;
                    case FFS:
                        mPlatformServicesProviderInterface.subscribeFeatureSetService(remoteCallback);
                        return;
                    case Popup:
                        mPlatformServicesProviderInterface.subscribePopupService(remoteCallback);
                        return;
                    case PersonalAccount:
                        mPlatformServicesProviderInterface
                                .subscribePersonalAccountService(remoteCallback);
                        return;
                    case VehicleConfig:
                        mPlatformServicesProviderInterface
                                .subscribeVehicleConfigService(remoteCallback);
                        return;
                    case SystemSettings:
                        mPlatformServicesProviderInterface
                                .subscribeSystemSettingsService(remoteCallback);
                        return;
                    case ExternalInputKey:
                        mPlatformServicesProviderInterface
                                .subscribeExternalInputKeyService(remoteCallback);
                        return;
                    case AudioManager:
                        mPlatformServicesProviderInterface
                                .subscribeAudioManager(remoteCallback);
                        return;
                    case DeviceManager:
                        mPlatformServicesProviderInterface
                                .subscribeDeviceManager(remoteCallback);
                        return;
                    case CpuCom:
                        mPlatformServicesProviderInterface
                                .subscribeCpuComService(remoteCallback);
                        return;
                    case TbmErrorsService:
                        GLog.d(LOG_TAG, "subscribeInternal(); subscribeTbmErrorsService");
                        mPlatformServicesProviderInterface
                                .subscribeTbmErrorsService(remoteCallback);
                        return;
                    case LidDataProvider:
                        mPlatformServicesProviderInterface.subscribeLidDataProvider(remoteCallback);
                        return;
                    default:
                        //no-op
                }
            } catch (RemoteException ignored) {
            }
        }
    }

    private void bindService() {
        GLog.w(LOG_TAG, "bindService()");
        Context context = mContext.get();
        if (context == null) {
            GLog.w(LOG_TAG, "bindService() skip context invalid");
            return;
        }
        Intent i = new Intent();
        i.setClassName(HMI_SERVICE_PACKAGE, HMI_SERVICE_CLASS_NAME);

        boolean isBindSuccessful = context.bindService(i, mServiceConnection, Context.BIND_AUTO_CREATE);
        if (!isBindSuccessful) {
            GLog.w(LOG_TAG, "bindService() failed");
        }
    }

    private void unbindService() {
        GLog.w(LOG_TAG, "unbindService()");
        Context context = mContext.get();
        if (context == null) {
            GLog.w(LOG_TAG, "unbindService() skip context == null");
            return;
        }
        try {
            setPlatformServicesProviderInterface(null);
            context.unbindService(mServiceConnection);
        } catch (IllegalArgumentException e) {
            GLog.d(LOG_TAG, "unbindService() failed", e);
        }
    }

    private void setPlatformServicesProviderInterface
            (IPlatformServicesProviderInterface platformServicesProviderInterface) {
        GLog.d(LOG_TAG, "setPlatformServicesProviderInterface: "
                + platformServicesProviderInterface);
        mPlatformServicesProviderInterface = platformServicesProviderInterface;
    }

    private class RemoteServiceStateChangedListener extends IOnServiceStateChangedListener.Stub {
        private WeakReference<ServiceStateChangedCallback> mRef;

        private RemoteServiceStateChangedListener(ServiceStateChangedCallback callback) {
            mRef = new WeakReference<>(callback);
        }

        @Override
        public void onServiceStateChanged(IBinder binder) {
            final ServiceStateChangedCallback callback = mRef.get();
            if (callback == null) {
                GLog.w(LOG_TAG, "Callback was killed by GC");
                return;
            }

            if (!mActiveSubscriptions.containsKey(callback)) {
                GLog.w(LOG_TAG, "Callback already invalidated");
                return;
            }
            new Handler(Looper.getMainLooper()).post(
                    () -> callback.onServiceStateChanged(binder));
        }
    }

    public interface ServiceStateChangedCallback {
        void onServiceStateChanged(IBinder binder);
    }
}
