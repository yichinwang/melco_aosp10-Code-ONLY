package com.mitsubishielectric.ahu.efw.cms.representation.android;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothManager;
import android.bluetooth.IBluetooth;
import android.bluetooth.IBluetoothManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;

import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;

public class BluetoothManagerRepr implements IRepresentation<BluetoothManager> {

    CmsContextIntegration mAppContext;
    BluetoothManager mBluetoothManager = spy(new BluetoothManager());
    public BluetoothManagerRepr(CmsContextIntegration appContext) {
        super();
        mAppContext = appContext;
    }

    public void setIBluetooth(IBluetooth iBluetooth) throws RemoteException {
        Mockito.doReturn(iBluetooth).when(mBluetoothManager).registerAdapter(any());
    }

    public void throwOnRegisterAdapter(RemoteException remoteException) throws RemoteException {
        Mockito.doThrow(remoteException).when(mBluetoothManager).registerAdapter(any());
    }

    public BluetoothManager getMock() {
        return mBluetoothManager;
    }

    @Override
    public BluetoothManager initMock() {
        return mBluetoothManager;
    }
}
