package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.RemoteException;

import java.util.List;

public class IRadioServiceStub extends IRadioService.Stub {
    @Override
    public RadioManager.ModuleProperties getProperties() throws RemoteException {
        return null;
    }

    @Override
    public ITuner openSession(ITunerCallback iTunerCallback) throws RemoteException {
        return null;
    }

    @Override
    public ITunerDiag openDiagSession(ITunerDiagCallback iTunerDiagCallback) throws RemoteException {
        return null;
    }

    @Override
    public int factoryReset(int i) throws RemoteException {
        return 0;
    }

    @Override
    public IRadioCloseHandle setAnnouncementListener(int[] ints, IRadioAnnouncementListener iRadioAnnouncementListener) throws RemoteException {
        return null;
    }

    @Override
    public int[] getAnnouncementType() throws RemoteException {
        return null;
    }

    @Override
    public int setBroadcastProperties(int[] ints) throws RemoteException {
        return 0;
    }

    @Override
    public int setTunerProperties(List<RadioManager.TunerProperties> list) throws RemoteException {
        return 0;
    }
}
