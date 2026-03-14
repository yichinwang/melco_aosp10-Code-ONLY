package android.os;

import java.io.FileDescriptor;

public class Binder implements IBinder {
    @Override
    public String getInterfaceDescriptor() throws RemoteException {
        return null;
    }

    @Override
    public boolean pingBinder() {
        return false;
    }

    @Override
    public boolean isBinderAlive() {
        return false;
    }

    @Override
    public IInterface queryLocalInterface(String s) {
        return null;
    }

    @Override
    public void dump(FileDescriptor fileDescriptor, String[] strings) throws RemoteException {}

    @Override
    public void dumpAsync(FileDescriptor fileDescriptor, String[] strings) throws RemoteException {}

    @Override
    public void shellCommand(
            FileDescriptor fileDescriptor,
            FileDescriptor fileDescriptor1,
            FileDescriptor fileDescriptor2,
            String[] strings,
            ShellCallback shellCallback,
            ResultReceiver resultReceiver)
            throws RemoteException {}

    @Override
    public boolean transact(int i, Parcel parcel, Parcel parcel1, int i1) throws RemoteException {
        return false;
    }

    @Override
    public void linkToDeath(DeathRecipient deathRecipient, int i) throws RemoteException {}

    @Override
    public boolean unlinkToDeath(DeathRecipient deathRecipient, int i) {
        return false;
    }

    public void attachInterface(IInterface iInterface, String string) {}
}
