package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import com.ParcelTest.ShadowParcelService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.StationList;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.ArgumentMatchers.anyInt;

import android.hardware.broadcastradio.melco.V1_0.t_MeTunerUseStatus;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Convert.class, StationList.Chunk.class, LogUtil.HwLog.class, CyclicLogTunerDiagCallback.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowParcelService.class})

public class TunerDiagCallback_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() {

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.spy(CyclicLogTunerDiagCallback.class);
        PowerMockito.spy(LogUtil.HwLog.class);
    }

    ITunerDiagCallback mTunerDiagCallbackAdapter = new ITunerDiagCallbackStub();
    TunerDiagCallback mTunerDiagCallback = new TunerDiagCallback(mTunerDiagCallbackAdapter);

    /*
     * UnitTest_TunerDiagCallback_1
     */
    @Test
    public void UnitTest_TunerCallback_1() throws Exception {

        Field field = TunerDiagCallback.class.getDeclaredField("mClientCb");
        field.setAccessible(true);
        assertEquals(mTunerDiagCallbackAdapter, field.get(mTunerDiagCallback));
    }

    /*
     * UnitTest_dispatch_1
     */
    @Test
    public void UnitTest_dispatch_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallback.class, "onCurrentProgramInfoChangedForDiag", any());
        TunerCallback.dispatch(() -> mTunerDiagCallback.onCurrentProgramInfoChangedForDiag(null));
    }

    /*
     * UnitTest_onCurrentProgramInfoChangedForDiag_1
     */
    @Test
    public void UnitTest_onCurrentProgramInfoChangedForDiag_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallback.class, "onCurrentProgramInfoChangedForDiag", any());
        mTunerDiagCallback.onCurrentProgramInfoChangedForDiag(null);
    }

    /*
     * UnitTest_onTunerStateChangedForDiag_1
     */
    @Test
    public void  UnitTest_onTunerStateChangedForDiag_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallback.class, "onTunerStateChangedForDiag", anyByte());
        byte state = Convert.phaseDiversityTypeToHal(RadioCommon.PHASEDIVERSITY_TYPE_AUTO);
        mTunerDiagCallback.onTunerStateChangedForDiag(state);
    }

    /**
     * UnitTest_onTunerUseStateChangedForDiag_1
     */
    @Test
    public void UnitTest_onTunerUseStateChangedForDiag_1() throws Exception {
        PowerMockito.doNothing().when(CyclicLogTunerDiagCallback.class, "onTunerUseStateChangedForDiag", any());

        ArrayList<t_MeTunerUseStatus> useTunerStatus = new ArrayList<>();
        mTunerDiagCallback.onTunerUseStateChangedForDiag(useTunerStatus);
    }

    /**
     * UnitTest_onVendorStatusChanged_1
     * HAL未実装のため現在試験不可
     */
    @Test
    public void UnitTest_onVendorStatusChanged_1() throws Exception {
        PowerMockito.doNothing().when(CyclicLogTunerDiagCallback.class, "onVendorStatusChangedForDiag", anyInt(), any());

        int type = 0;
        ArrayList<String> vendorStatus = new ArrayList<>();
        vendorStatus.add("test,Sample");
        mTunerDiagCallback.onVendorStatusChangedForDiag(type, vendorStatus);
    }
}
