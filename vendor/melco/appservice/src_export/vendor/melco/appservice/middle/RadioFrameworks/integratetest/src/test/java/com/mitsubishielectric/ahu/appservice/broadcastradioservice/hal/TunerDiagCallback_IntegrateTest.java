package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import android.hardware.broadcastradio.melco.V1_0.e_MeBand;
import android.hardware.broadcastradio.melco.V1_0.e_MeIdentifierType;
import android.hardware.broadcastradio.melco.V1_0.e_MeTunerState;
import android.hardware.broadcastradio.melco.V1_0.t_MeProgramIdentifier;
import android.hardware.broadcastradio.melco.V1_0.t_MeProgramInfo;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.TunerDiagAdapter_IntegrateTest;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)

public class TunerDiagCallback_IntegrateTest {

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
        } catch (Exception e) {
        }
    }

    /*
     * IntegrateTest_onCurrentProgramInfoChanged_1
     */

    @Test
    public void IntegrateTest_onCurrentProgramInfoChanged_1() throws Exception {

        TunerDiagCallback diagCallback = getDiagCallback();

        t_MeProgramIdentifier t_meProgramIdentifier = new t_MeProgramIdentifier();
        t_meProgramIdentifier.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meProgramIdentifier.value = 988461;

        t_MeProgramInfo info = new t_MeProgramInfo();
        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.selector.primaryId.type = 988461;
        info.selector.secondaryIds.add(t_meProgramIdentifier);
        info.logicallyTunedTo.value = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = 988461;

        diagCallback.onCurrentProgramInfoChangedForDiag(info);
    }

    /*
     * IntegrateTest_onTunerStateChanged_2
     */

    @Test
    public void IntegrateTest_onTunerStateChanged_2() throws Exception {

        TunerDiagCallback diagCallback = getDiagCallback();
        diagCallback.onTunerStateChangedForDiag(e_MeTunerState.E_ME_TUNER_STATE_SEEK);
    }


        //TunerCallbackのインスタンスの取得
    public TunerDiagCallback getDiagCallback() throws Exception {

        ITunerDiag tunerDiag = TunerDiagAdapter_IntegrateTest.getITunerDiag();
        Field field = TunerDiag.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        return (TunerDiagCallback) field.get(tunerDiag);
    }
}
