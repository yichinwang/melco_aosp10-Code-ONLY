package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.RemoteException;

import java.util.List;

public class IRadioAnnouncementListenerStub extends IRadioAnnouncementListener.Stub {
    @Override
    public void onAnnouncementUpdated(List<RadioAnnouncement> list) throws RemoteException {

    }
}
