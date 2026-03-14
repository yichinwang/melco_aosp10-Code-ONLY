package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.RemoteException;

public class VehicleConfigReaderImpl extends IVehicleConfigServiceReader.Stub {

    @Override
    public int getByte(String s, VCByte vcByte) throws RemoteException {
        return 0;
    }

    @Override
    public int getByteArray(String s, byte[] bytes) throws RemoteException {
        return 0;
    }

    @Override
    public int getInt(String s, VCInt vcInt) throws RemoteException {
        return 0;
    }

    @Override
    public int getString(String s, VCString vcString) throws RemoteException {
        return 0;
    }

    @Override
    public int getValueSizeInBytes(String s, VCInt vcInt) throws RemoteException {
        return 0;
    }
}
