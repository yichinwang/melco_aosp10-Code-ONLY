/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.util.NoSuchElementException;
import android.os.RemoteException;

public interface IBinder {
    public interface DeathRecipient {
        public void binderDied();
    }

    default void linkToDeath(DeathRecipient callback, int flags) throws RemoteException {}
    default void unlinkToDeath(DeathRecipient callback, int flags) throws NoSuchElementException {}
}
