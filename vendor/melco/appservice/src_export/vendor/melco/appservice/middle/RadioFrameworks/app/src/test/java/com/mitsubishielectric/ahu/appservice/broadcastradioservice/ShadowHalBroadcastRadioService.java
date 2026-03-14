package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioAnnouncementListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.IRadioCloseHandleStub;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.test.IBinderStub;
import com.test.TestUtils;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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
        if (id == 0){
            return true;
        }else {
            return false;
        }
    }

    @Implementation
    public ITuner openSession(int moduleId, ITunerCallback callback) {
        return ITuner.Stub.asInterface(new IBinderStub());
    }

    @Implementation
    public ITunerDiag openDiagSession(int moduleId, ITunerDiagCallback diagCallback){
        return ITunerDiag.Stub.asInterface(new IBinderStub());
    }

    @Implementation
    public int factoryReset(int moduleId, int resetType){
        return RadioCommon.STATUS_OK;
    }

    @Implementation
    public IRadioCloseHandle setAnnouncementListener(int moduleId, int[] enabledTypes, IRadioAnnouncementListener listener){
        return new IRadioCloseHandleStub();
    }

    @Implementation
    public int[] getAnnouncementType(int moduleId) {

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        return enabledTypes;
    }

    @Implementation
    public int setBroadcastProperties(int moduleId, int[] enabledBandTypes) {

        return  RadioCommon.STATUS_OK;
    }

    @Implementation
    public int setTunerProperties(int moduleId, List<RadioManager.TunerProperties> enabledTunerTypes) {

        return  RadioCommon.STATUS_OK;
    }

}
