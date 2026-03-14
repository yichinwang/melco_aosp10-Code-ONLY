package android.bluetooth;

import android.os.Binder;

public interface IBluetooth {
    BluetoothClass getBluetoothClass();

    abstract class Stub extends Binder implements IBluetooth {

        public static boolean setDefaultImpl(IBluetooth impl) {
            if (IBluetooth.Stub.Proxy.sDefaultImpl == null && impl != null) {
                IBluetooth.Stub.Proxy.sDefaultImpl = impl;
                return true;
            } else {
                return false;
            }
        }

        public static IBluetooth getDefaultImpl() {
            return IBluetooth.Stub.Proxy.sDefaultImpl;
        }

        private static class Proxy implements IBluetooth {
            public static IBluetooth sDefaultImpl;

            @Override
            public BluetoothClass getBluetoothClass() {
                return sDefaultImpl.getBluetoothClass();
            }
        }

        public static class Default implements IBluetooth {
            private BluetoothClass mBluetoothClass = new BluetoothClass(0);

            @Override
            public BluetoothClass getBluetoothClass() {
                return mBluetoothClass;
            }
        }
    }
}
