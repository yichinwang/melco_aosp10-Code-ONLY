package com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr;

import android.os.IBinder;
import android.os.RemoteException;

public class VehiclePowerServiceManager {
    //    private final IVehiclePowerService mService;
    private static IBinder sIBinder = null;
    private static VehiclePowerServiceManager sInstance = null;

    public VehiclePowerServiceManager() {
        //        if (sIBinder != null) {
        //            this.mService = IVehiclePowerService.Stub.asInterface(sIBinder);
        //            if (this.mService == null) {
        //                throw new IllegalStateException("Failed to find VehiclePowerService");
        //            }
        //        } else {
        //            throw new IllegalStateException("IBinder not set");
        //        }
    }

    public static synchronized VehiclePowerServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new VehiclePowerServiceManager();
        }

        return sInstance;
    }

    public static synchronized void setInstance(VehiclePowerServiceManager instance) {
        sInstance = instance;
    }

    public static synchronized void resetInstance() {
        sInstance = null;
    }

    public static void setBinder(IBinder var0) {
        sIBinder = var0;
    }

    public void subscribeApp(IVehiclePowerServiceListener var1, String var2)
            throws RemoteException {}

    public void subscribeFWService(IVehiclePowerServiceListener var1, String var2)
            throws RemoteException {}

    public void unsubscribe(IVehiclePowerServiceListener var1, String var2)
            throws RemoteException {}

    public void stopCompleteApp(String var1) throws RemoteException {}

    public void stopCompleteEfw(String var1) throws RemoteException {}

    public EVpsState getNotifiedEvent() throws RemoteException {
        return null;
    }

    public boolean isServiceStarted(String var1) throws RemoteException {
        return true;
    }

    public void startComplete(String var1) throws RemoteException {}

    public boolean isAllAppServicesStarted() throws RemoteException {
        return true;
    }

    public boolean isAllEfwServicesStarted() throws RemoteException {
        return true;
    }

    public boolean normalAppServicesStarted() throws RemoteException {
        return true;
    }

    public int printMarker(String var1) throws RemoteException {
        return 0;
    }

    public void readyToDisplayFullHmi() throws RemoteException {}

    public void resumeCompleteEfw(String var1) throws RemoteException {}

    public void restartCompleteEfw(String var1) throws RemoteException {}

    public void resumeCompleteApp(String var1) throws RemoteException {}

    public void restartCompleteApp(String var1) throws RemoteException {}

    public EServiceState getServiceState(String var1) throws RemoteException {
        return EServiceState.STARTED;
    }

    public boolean isNormalEfwServicesStartComplete() throws RemoteException {
        return true;
    }

    public boolean isNormalAppServicesStartComplete() throws RemoteException {
        return true;
    }

    public boolean isLateEfwServicesStartComplete() throws RemoteException {
        return true;
    }

    public boolean isLateAppServicesStartComplete() throws RemoteException {
        return true;
    }
}
