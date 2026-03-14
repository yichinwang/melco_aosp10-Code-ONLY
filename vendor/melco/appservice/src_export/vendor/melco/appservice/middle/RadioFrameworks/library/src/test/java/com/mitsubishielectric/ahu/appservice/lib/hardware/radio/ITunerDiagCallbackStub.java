package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.RemoteException;

import java.util.List;

public class ITunerDiagCallbackStub extends ITunerDiagCallback.Stub {
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {

    }

    @Override
    public void onTunerStateChanged(int tunerStatus) throws RemoteException {

    }

    @Override
    public void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> tuners) throws RemoteException {

    }

    @Override
    public void onVendorStatusChanged(int type, List<String> params) throws RemoteException {

    }
}
