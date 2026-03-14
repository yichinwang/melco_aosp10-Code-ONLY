/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks.IRadioServiceCallbackStub;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

@PrepareForTest(Binder.class)
@RunWith(PowerMockRunner.class)
public class IRadioServiceCallbackStubTest {

    private final StationInfo mStationInfo = new StationInfo();

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
    }

    @Test
    public void REF_13983_UT_001_IRadioServiceCallbackStub_callAllNotOverridedMethods() {
        IRadioServiceCallbackStub obj = new IRadioServiceCallbackStub();
        obj.onCurrentStationChanged(mStationInfo);
        obj.onWaveBandChanged(mStationInfo);
        obj.onSeekComplete(0, mStationInfo);
        obj.onTuneComplete(mStationInfo);
        obj.onTuneScanComplete(0, mStationInfo);
        obj.onTuneScanContinue(mStationInfo);
        obj.onMetaDataChanged(new MetaInfo());
        obj.onUpdateStationList(0);
        obj.onNotifyScanProgress(0);
        obj.onRequestStationListComplete(0);
        obj.onTunerInitialize();
        obj.onPresetChanged(0, 0, new PresetInfo());
        obj.onNotifyRequestStationList(0, new ArrayList<>());
        obj.onFailedServiceFollowing();
        obj.onRequestScanStationListComplete(0, 0);
        obj.onUpdateStationListItem(0, mStationInfo);
        obj.onRadioActiveChanged(true);
        obj.onAudioStateChanged(0);
        obj.onRequestScanStationListCancel();
        obj.onRadioDisconnected();
        obj.onPhoneCallStateChanged(true);
        obj.onRadioPersonalAccountReady();
        obj.onCurrentEpgChanged(0, new StationIdInfo(), new ArrayList<>());
        obj.onTimeFormatChanged(0);
        obj.onAFStatusChanged(0);
        obj.notifyKeySensePopupStatus(0);
    }
}
