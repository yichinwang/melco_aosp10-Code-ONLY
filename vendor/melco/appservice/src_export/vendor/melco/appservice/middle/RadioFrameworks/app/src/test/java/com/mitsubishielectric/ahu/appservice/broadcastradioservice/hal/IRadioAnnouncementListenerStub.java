package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioAnnouncementListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;

import java.util.List;

public class IRadioAnnouncementListenerStub extends IRadioAnnouncementListener.Stub {
    @Override
    public void onAnnouncementUpdated(List<RadioAnnouncement> list) throws RemoteException {

    }
}
