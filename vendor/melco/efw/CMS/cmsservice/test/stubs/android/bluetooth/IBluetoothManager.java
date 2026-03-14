package android.bluetooth;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IBluetoothManager extends IInterface {
    IBluetooth registerAdapter(IBluetoothManagerCallback var1) throws RemoteException;

    void unregisterAdapter(IBluetoothManagerCallback var1) throws RemoteException;

    void registerStateChangeCallback(IBluetoothStateChangeCallback var1) throws RemoteException;

    void unregisterStateChangeCallback(IBluetoothStateChangeCallback var1) throws RemoteException;

    boolean isEnabled() throws RemoteException;

    boolean enable(String var1) throws RemoteException;

    boolean enableNoAutoConnect(String var1) throws RemoteException;

    boolean disable(String var1, boolean var2) throws RemoteException;

    int getState() throws RemoteException;

    IBluetoothGatt getBluetoothGatt() throws RemoteException;

    boolean bindBluetoothProfileService(int var1, IBluetoothProfileServiceConnection var2)
            throws RemoteException;

    void unbindBluetoothProfileService(int var1, IBluetoothProfileServiceConnection var2)
            throws RemoteException;

    String getAddress() throws RemoteException;

    String getName() throws RemoteException;

    boolean onFactoryReset() throws RemoteException;

    boolean isBleScanAlwaysAvailable() throws RemoteException;

    int updateBleAppCount(IBinder var1, boolean var2, String var3) throws RemoteException;

    boolean isBleAppPresent() throws RemoteException;

    boolean isHearingAidProfileSupported() throws RemoteException;

    abstract class Stub extends Binder implements IBluetoothManager {
        static final int TRANSACTION_registerAdapter = 1;
        static final int TRANSACTION_unregisterAdapter = 2;
        static final int TRANSACTION_registerStateChangeCallback = 3;
        static final int TRANSACTION_unregisterStateChangeCallback = 4;
        static final int TRANSACTION_isEnabled = 5;
        static final int TRANSACTION_enable = 6;
        static final int TRANSACTION_enableNoAutoConnect = 7;
        static final int TRANSACTION_disable = 8;
        static final int TRANSACTION_getState = 9;
        static final int TRANSACTION_getBluetoothGatt = 10;
        static final int TRANSACTION_bindBluetoothProfileService = 11;
        static final int TRANSACTION_unbindBluetoothProfileService = 12;
        static final int TRANSACTION_getAddress = 13;
        static final int TRANSACTION_getName = 14;
        static final int TRANSACTION_factoryReset = 15;
        static final int TRANSACTION_isBleScanAlwaysAvailable = 16;
        static final int TRANSACTION_updateBleAppCount = 17;
        static final int TRANSACTION_isBleAppPresent = 18;
        private static final String DESCRIPTOR = "android.bluetooth.IBluetoothManager";

        public Stub() {
            this.attachInterface(this, "android.bluetooth.IBluetoothManager");
        }

        public static IBluetoothManager asInterface(IBinder obj) {
            if (obj instanceof IBluetoothManager) {
                return (IBluetoothManager) obj;
            } else {
                return new BluetoothManager();
            }
        }

        public IBinder asBinder() {
            return this;
        }
    }
}
