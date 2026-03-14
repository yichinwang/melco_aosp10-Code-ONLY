package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Handler;
import android.os.RemoteException;

import java.util.List;

public class ITunerCallbackStub extends ITunerCallback.Stub {

    public RadioCallbackStub mCallBackStub = new RadioCallbackStub();
    public Handler mHandler = new Handler();
    TunerCallbackAdapter mCallbackAdapter = new TunerCallbackAdapter(mCallBackStub, mHandler);

    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {
    }

    @Override
    public void onAntennaStateChange(boolean b) throws RemoteException {

    }

    @Override
    public void onStationListUpdated() throws RemoteException {
    }

    @Override
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> list) throws RemoteException {
    }

    @Override
    public void onStationListNoReceived() throws RemoteException {

    }

    @Override
    public void onServiceChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {

    }

    @Override
    public void onScanProgress(int i) throws RemoteException {

    }

    @Override
    public void onTunerStateChanged(int i) throws RemoteException {

    }

    @Override
    public void onFailedServiceChanged() throws RemoteException {

    }

    @Override
    public void onCurrentEpgChanged(ProgramSelector selector, List<RadioManager.EpgInfo> epgs)
            throws RemoteException {

    }

    @Override
    public void onError(int i) throws RemoteException {

    }
}
