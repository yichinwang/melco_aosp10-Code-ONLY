package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle;

public class IRadioCloseHandleStub extends IRadioCloseHandle.Stub  {
    @Override
    public void close() throws RemoteException {

    }
}
