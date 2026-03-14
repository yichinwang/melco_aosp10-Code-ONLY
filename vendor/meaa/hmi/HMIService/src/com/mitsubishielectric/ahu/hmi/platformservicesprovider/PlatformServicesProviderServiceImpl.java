/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.platformservicesprovider;

import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.mitsubishielectric.ahu.hmi.platformservicesprovider.PlatformServicesProviderService.ServiceType;

/**
 * Created by artur.menchenko@globallogic.com on 5/29/19.
 */
public class PlatformServicesProviderServiceImpl extends IPlatformServicesProviderInterface.Stub {
    private static final String LOG = PlatformServicesProviderServiceImpl.class.getSimpleName();

    private final Map<ServiceType, IBinder> mBinders = new ConcurrentHashMap<>();
    private final Map<ServiceType, RemoteCallbackList<IOnServiceStateChangedListener>> mListeners =
            new HashMap<>();

    PlatformServicesProviderServiceImpl() {
        super();
        mListeners.put(ServiceType.ISM, new RemoteCallbackList<>());
        mListeners.put(ServiceType.ESM, new RemoteCallbackList<>());
        mListeners.put(ServiceType.VPM, new RemoteCallbackList<>());
        mListeners.put(ServiceType.DDC, new RemoteCallbackList<>());
        mListeners.put(ServiceType.FFS, new RemoteCallbackList<>());
        mListeners.put(ServiceType.Popup, new RemoteCallbackList<>());
        mListeners.put(ServiceType.PersonalAccount, new RemoteCallbackList<>());
        mListeners.put(ServiceType.VehicleConfig, new RemoteCallbackList<>());
        mListeners.put(ServiceType.SystemSettings, new RemoteCallbackList<>());
        mListeners.put(ServiceType.ExternalInputKey, new RemoteCallbackList<>());
        mListeners.put(ServiceType.AudioManager, new RemoteCallbackList<>());
        mListeners.put(ServiceType.DeviceManager, new RemoteCallbackList<>());
        mListeners.put(ServiceType.CpuCom, new RemoteCallbackList<>());
        mListeners.put(ServiceType.TbmErrorsService, new RemoteCallbackList<>());
        mListeners.put(ServiceType.LidDataProvider, new RemoteCallbackList<>());
    }

    void setBinder(IBinder binder, ServiceType serviceType) {
        if (binder != null) {
            mBinders.put(serviceType, binder);
        } else {
            mBinders.remove(serviceType);
        }
        notifyListeners(serviceType);
    }

    @Override
    public void subscribeESMService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.ESM).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.ESM));
    }

    @Override
    public void subscribeSystemSettingsService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.SystemSettings).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.SystemSettings));
    }

    @Override
    public void subscribeISMService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.ISM).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.ISM));
    }

    @Override
    public void subscribeVPMService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.VPM).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.VPM));
    }

    @Override
    public void subscribeDriverDistractionControlService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.DDC).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.DDC));
    }

    @Override
    public void subscribeFeatureSetService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.FFS).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.FFS));
    }

    @Override
    public void subscribePopupService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.Popup).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.Popup));
    }

    @Override
    public void subscribeVehicleConfigService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.VehicleConfig).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.VehicleConfig));
    }

    @Override
    public void subscribePersonalAccountService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.PersonalAccount).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.PersonalAccount));
    }

    @Override
    public void subscribeExternalInputKeyService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.ExternalInputKey).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.ExternalInputKey));
    }

    @Override
    public void subscribeAudioManager(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.AudioManager).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.AudioManager));
    }

    @Override
    public void subscribeDeviceManager(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.DeviceManager).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.DeviceManager));
    }

    @Override
    public void subscribeCpuComService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.CpuCom).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.CpuCom));
    }

    @Override
    public void subscribeTbmErrorsService(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.TbmErrorsService).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.TbmErrorsService));
    }

    @Override
    public void subscribeLidDataProvider(IOnServiceStateChangedListener callback)
            throws RemoteException {
        mListeners.get(ServiceType.LidDataProvider).register(callback);
        callback.onServiceStateChanged(mBinders.get(ServiceType.LidDataProvider));
    }

    @Override
    public void unsubscribe(IOnServiceStateChangedListener callback) {
        for (ServiceType t : ServiceType.values()) {
            mListeners.get(t).unregister(callback);
        }
    }

    private void notifyListeners(ServiceType serviceType) {
        synchronized (mListeners) {
            RemoteCallbackList list = mListeners.get(serviceType);
            int count = list.beginBroadcast();
            while (count > 0) {
                count--;
                final IOnServiceStateChangedListener l =
                        (IOnServiceStateChangedListener) list.getBroadcastItem(count);
                if (l != null) {
                    try {
                        l.onServiceStateChanged(mBinders.get(serviceType));
                    } catch (RemoteException ignored) {
                        GLog.d(LOG, "notifyListeners failed for " + l +
                                "; for service " + serviceType);
                    }
                }
            }
            list.finishBroadcast();
        }
    }
}
