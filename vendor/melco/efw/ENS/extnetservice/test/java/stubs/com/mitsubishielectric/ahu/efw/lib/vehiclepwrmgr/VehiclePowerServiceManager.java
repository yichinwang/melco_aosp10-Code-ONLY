package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.RemoteException;

public final class VehiclePowerServiceManager {
    private static IBinder sIBinder = null;
    private static VehiclePowerServiceManager sInstance = null;

    private VehiclePowerServiceManager() {}

    public static synchronized VehiclePowerServiceManager getInstance()
            throws IllegalStateException {
        return new VehiclePowerServiceManager();
    }

    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
    }

    public void subscribeFWService(IVehiclePowerServiceListener listener, String className)
            throws RemoteException {}

    public void unsubscribe(IVehiclePowerServiceListener listener, String className)
            throws RemoteException {}

    public void resumeCompleteEfw(String className) throws RemoteException {}

    public void restartCompleteEfw(String className) throws RemoteException {}

    public void stopCompleteEfw(String className) throws RemoteException {}

    public EVpsState getNotifiedEvent() throws RemoteException {
        return null;
    }

    public boolean isServiceStarted(String className) throws RemoteException {
        return false;
    }

    public void startComplete(String className) throws RemoteException {}

    public boolean allAppServicesStarted() throws RemoteException {
        return false;
    }

    public boolean allFwServicesStarted() throws RemoteException {
        return false;
    }

    public boolean earlyAppServicesStarted() throws RemoteException {
        return false;
    }
}
