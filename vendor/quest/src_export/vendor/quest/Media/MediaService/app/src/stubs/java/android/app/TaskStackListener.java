/**
 * @file        TaskStackListener.java
 * Class used to stub the TaskStackListener for testing.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package android.app;

import android.os.RemoteException;


/**
 * @brief   Implementation for TaskStackListener.java class.
 *          Class used to stub the TaskStackListener for testing.
 */
public interface TaskStackListener {

    /**
     * callback for stack change listener.
     * @throws RemoteException : remote exception.
     */
    void onTaskStackChanged() throws RemoteException;
}
