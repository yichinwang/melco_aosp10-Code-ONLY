package com.mitsubishielectric.ahu.efw.extnetservice;

import android.annotation.NonNull;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public final class VehiclePowerManagerListener extends IVehiclePowerServiceListener.Stub {

    @FunctionalInterface
    private interface IVpsNotifier {
        void accept(String className) throws RemoteException;
    }

    private static final Logger mLogger =
            new Logger(VehiclePowerManagerListener.class.getSimpleName());
    private final ExtNetworkService mContext;
    private final VehiclePowerServiceManager mVpsManager;

    VehiclePowerManagerListener(
            @NonNull ExtNetworkService context, @NonNull VehiclePowerServiceManager vpsManager) {
        mContext = context;
        mVpsManager = vpsManager;
    }

    @Override
    public void onAppStart() {
        mContext.start();
        notifyVps(mVpsManager::startComplete, "startComplete");
    }

    @Override
    public void onAppRestart() {
        mContext.restart();
        notifyVps(mVpsManager::restartCompleteEfw, "restartComplete");
    }

    @Override
    public void onAppResume() {
        mContext.resume();
        notifyVps(mVpsManager::resumeCompleteEfw, "resumeComplete");
    }

    @Override
    public void onAppStop() {
        mContext.stop();
        notifyVps(mVpsManager::stopCompleteEfw, "stopComplete");
    }

    private void notifyVps(@NonNull IVpsNotifier vpsMethod, String logAction) {
        try {
            vpsMethod.accept(ExtNetworkService.class.getCanonicalName());
            mLogger.d("VPS " + logAction + " notify is done");
        } catch (RemoteException e) {
            mLogger.e(logAction + ": can't notify VehiclePowerManager");
        }
    }
}
