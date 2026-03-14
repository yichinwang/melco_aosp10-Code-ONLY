/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public class HwBinder implements IHwBinder {
    @Override
    public void transact(int var1, HwParcel var2, HwParcel var3, int var4) throws RemoteException {}

    @Override
    public IHwInterface queryLocalInterface(String var1) {
        return null;
    }

    @Override
    public boolean linkToDeath(IHwBinder.DeathRecipient var1, long var2) {
        return false;
    }

    @Override
    public boolean unlinkToDeath(IHwBinder.DeathRecipient var1) {
        return false;
    }
}
