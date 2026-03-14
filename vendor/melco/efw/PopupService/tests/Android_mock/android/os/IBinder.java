/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public interface IBinder {

    public interface DeathRecipient {
        public void binderDied();

        default void binderDied(IBinder who) {
            binderDied();
        }
    }

    public void linkToDeath(DeathRecipient recipient, int flags)
        throws RemoteException;

    public boolean unlinkToDeath(DeathRecipient recipient, int flags);
}