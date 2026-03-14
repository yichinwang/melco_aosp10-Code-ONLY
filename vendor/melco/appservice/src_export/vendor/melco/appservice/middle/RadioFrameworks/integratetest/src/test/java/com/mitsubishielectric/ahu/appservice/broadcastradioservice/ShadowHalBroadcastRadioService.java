package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.test.IBinderStub;
import com.test.TestUtils;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.ArrayList;
import java.util.Collection;

@Implements(com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class)
public class ShadowHalBroadcastRadioService {

    @Implementation
    public Collection<RadioManager.ModuleProperties> loadRadioTunerModules(int idx) {
        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
        ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
        mModules.add(moduleProperties);
        return mModules;
    }

    @Implementation
    public boolean hasRadioTunerModule(int id) {
        return true;
    }

    @Implementation
    public ITuner openSession(int moduleId, ITunerCallback callback) {
        return ITuner.Stub.asInterface(new IBinderStub());
    }
}
