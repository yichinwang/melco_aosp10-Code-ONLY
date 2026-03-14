/**
 * @file        IActivityManager.java
 * Class used to stub the IActivityManager for testing.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package android.app;

import android.os.RemoteException;

import java.util.List;

/**
 * Class used to stub the IActivityManager for testing.
 */
public interface IActivityManager {
    /**
     * Callback used to register task stack listener.
     * @param taskStackListener : stack listener.
     * @throws RemoteException : remote exception.
     */
    void registerTaskStackListener(TaskStackListener taskStackListener) throws RemoteException;

    /**
     * Callback used to register process observer listener.
     * @param processObserver : process observer.
     * @throws RemoteException : remote exception.
     */
    void registerProcessObserver(IProcessObserver processObserver) throws RemoteException;

    /**
     * returns a list of stack info.
     * @return : list of stack info.
     * @throws RemoteException : exception.
     */
    List<ActivityManager.StackInfo> getAllStackInfos() throws RemoteException;
}
