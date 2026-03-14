/**
 * @file        IProcessObserver.java
 * Class used to stub the IProcessObserver for testing.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package android.app;

import android.os.RemoteException;

/**
 * Class used to stub the IProcessObserver for testing.
 */
public interface IProcessObserver {

    /**
     * Class used to stub the IProcessObserver.stub for testing..
     */
    interface Stub extends IProcessObserver {

        /**
         * Callback used to handle foreground activity change event.
         * @param pid : process id.
         * @param uid : user id.
         * @param foregroundActivities : foreground.
         */
        void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities);

        /**
         * Callback used to identify process died callback.
         * @param pid : pid.
         * @param uid : uid.
         * @throws RemoteException : remote exception.
         */
        void onProcessDied(int pid, int uid) throws RemoteException;

        /**
         * Callback used to handle foreground service change callback.
         * @param pid : pid.
         * @param uid : uid.
         * @param serviceTypes : service type.
         */
        void onForegroundServicesChanged(int pid, int uid, int serviceTypes);
    }
}
