package android.os;

import java.io.FileDescriptor;

public interface IBinder {
    String getInterfaceDescriptor() throws RemoteException;

    boolean pingBinder();

    boolean isBinderAlive();

    IInterface queryLocalInterface(String s);

    void dump(FileDescriptor fileDescriptor, String[] strings) throws RemoteException;

    void dumpAsync(FileDescriptor fileDescriptor, String[] strings) throws RemoteException;

    void shellCommand(
            FileDescriptor fileDescriptor,
            FileDescriptor fileDescriptor1,
            FileDescriptor fileDescriptor2,
            String[] strings,
            ShellCallback shellCallback,
            ResultReceiver resultReceiver)
            throws RemoteException;

    boolean transact(int i, Parcel parcel, Parcel parcel1, int i1) throws RemoteException;

    void linkToDeath(DeathRecipient deathRecipient, int i) throws RemoteException;

    boolean unlinkToDeath(DeathRecipient deathRecipient, int i);
}
