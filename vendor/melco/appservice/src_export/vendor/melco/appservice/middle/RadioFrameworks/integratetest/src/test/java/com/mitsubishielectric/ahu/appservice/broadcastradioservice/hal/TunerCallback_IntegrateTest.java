package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallbackStub;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.StationList;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.TunerAdapter_IntegrateTest;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.booleanThat;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Convert.class, StationList.Chunk.class,  LogUtil.HwLog.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27)


public class TunerCallback_IntegrateTest {

    @BeforeClass
    public static void setUp() throws Exception {

        try {
            ClassPool cp = ClassPool.getDefault();
            CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
            CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");
            cmEnforcePolicyAccess.setBody("{return;}");
            ccServiceImpl.writeFile("build\\classes");
            ccServiceImpl.toClass();
            ccServiceImpl.defrost();
        } catch(Exception e){
        }
    }

    /*
     * IntegrateTest_onCurrentProgramInfoChanged_1
     */

    @Test
    public void IntegrateTest_onCurrentProgramInfoChanged_1() throws Exception {

        TunerCallback callback = getCallback();

        t_MeProgramInfo info = new t_MeProgramInfo();

        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        callback.onCurrentProgramInfoChanged(info);
    }

    /*
     * IntegrateTest_onTunerStateChanged_1
     */

    @Test
    public void IntegrateTest_onTunerStateChanged_1() throws Exception {

        TunerCallback callback = getCallback();
        callback.onTunerStateChanged(e_MeTunerState.E_ME_TUNER_STATE_SEEK);
        return;
    }

    /*
     * IntegrateTest_onScanProgress_1
     */

    @Test
    public void IntegrateTest_onScanProgress_1() throws Exception {

        TunerCallback callback = getCallback();
        callback.onScanProgress(50);
        return;
    }

    /*
     * IntegrateTest_onProgramListUpdated_1
     * onProgramListUpdated
     */

    @Test
    public void IntegrateTest_onProgramListUpdated_1() throws Exception {

        TunerCallback callback = getCallback();

        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramIdentifier.value = 988461;

        t_MeProgramInfo info = new t_MeProgramInfo();
        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        t_MeProgramListChunk chunk = new t_MeProgramListChunk();
        chunk.purge = true;
        chunk.complete = true;
        chunk.added.add(info);
        chunk.modified.add(info);
        chunk.removed.add(t_meProgramIdentifier);

        callback.onProgramListUpdated(chunk);
    }

    /*
     * IntegrateTest_onProgramListUpdated_2
     * onStationListUpdatedItem
     */

    @Test
    public void IntegrateTest_onProgramListUpdated_2() throws Exception {

        TunerCallback callback = getCallback();

        t_MeProgramIdentifier identifier = new t_MeProgramIdentifier();
        identifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        identifier.value = 988461;

        t_MeProgramInfo info = new t_MeProgramInfo();
        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.selector.primaryId.type = 988461;
        info.selector.secondaryIds.add(identifier);
        info.logicallyTunedTo.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = 988461;

        t_MeProgramListChunk chunk2 = new t_MeProgramListChunk();
        chunk2.purge = true;
        chunk2.complete = true;
        chunk2.modified.add(info);

        callback.onProgramListUpdated(chunk2);
    }

    /*
     * IntegrateTest_onServiceChanged_1
     */

    @Test
    public void IntegrateTest_onServiceChanged_1() throws Exception {

        TunerCallback callback = getCallback();

        t_MeProgramIdentifier identifier = new t_MeProgramIdentifier();
        identifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        identifier.value = 988461;

        t_MeProgramInfo info = new t_MeProgramInfo();
        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.selector.primaryId.type = 988461;
        info.selector.secondaryIds.add(identifier);
        info.logicallyTunedTo.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = 988461;

        callback.onAfSwitch(info);
    }

    /*
     * IntegrateTest_onAntennaStateChange_1
     */

    @Test
    public void IntegrateTest_onAntennaStateChange_1() throws Exception {

        TunerCallback callback = getCallback();
        callback.onAntennaStateChange(true);
    }

    /*
     * IntegrateTest_onTunerStateChanged_2
     * onTuneFailed
     */

    @Test
    public void IntegrateTest_onTunerStateChanged_2() throws Exception {

        TunerCallback callback = getCallback();
        callback.onTunerStateChanged(e_MeTunerState.E_ME_TUNER_NOAF);
    }

    //TunerCallbackのインスタンスの取得
    public static TunerCallback getCallback() throws Exception {

        ITuner tuner = TunerAdapter_IntegrateTest.getITuner();
        Field field = Tuner.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        return (TunerCallback) field.get(tuner);
    }

    //getBandを実行するための関数
    public static void onCurrentProgramInfoChanged(t_MeProgramInfo info) throws Exception {

        TunerCallback callback = getCallback();
        callback.onCurrentProgramInfoChanged(info);
    }
}


