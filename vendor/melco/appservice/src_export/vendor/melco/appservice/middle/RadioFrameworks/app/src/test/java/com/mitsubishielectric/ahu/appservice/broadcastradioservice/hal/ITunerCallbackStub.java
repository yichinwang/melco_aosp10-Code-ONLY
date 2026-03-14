package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogTunerCallbackAdapter;

import java.util.List;

public class ITunerCallbackStub extends ITunerCallback.Stub {

    @Override
    public void onError(int i) throws RemoteException {

    }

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
    public void onCurrentEpgChanged(ProgramSelector programSelector,
            List<RadioManager.EpgInfo> list) throws RemoteException {

    }
}
