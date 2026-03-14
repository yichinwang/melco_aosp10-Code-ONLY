/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class Binder implements IBinder {

    public static final int getCallingUid() {
        return 0;
    }

    public static final int getCallingPid() {
        return 0;
    }

    public void linkToDeath(DeathRecipient recipient, int flags)
        throws RemoteException {
        recipient.binderDied();
    }

    public boolean unlinkToDeath(DeathRecipient recipient, int flags) {
        return false;
    }
}