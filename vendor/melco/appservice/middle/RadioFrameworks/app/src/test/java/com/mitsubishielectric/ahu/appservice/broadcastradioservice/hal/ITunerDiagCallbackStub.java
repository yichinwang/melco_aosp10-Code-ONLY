package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import java.util.List;

public class ITunerDiagCallbackStub extends ITunerDiagCallback.Stub {
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {

    }

    @Override
    public void onTunerStateChanged(int tunerStatus) throws RemoteException {

    }

    @Override
    public void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> list) throws RemoteException {

    }

    @Override
    public void onVendorStatusChanged(int i, List<String> list) throws RemoteException {

    }
}
