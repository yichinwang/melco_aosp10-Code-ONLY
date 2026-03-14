package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Handler;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogTunerDiagCallbackAdapter;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, CyclicLogTunerDiagCallbackAdapter.class, LogUtil.FwLog.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27)

public class TunerDiagCallbackAdapter_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() {

        PowerMockito.spy(CyclicLogTunerDiagCallbackAdapter.class);
        PowerMockito.spy(LogUtil.FwLog.class);
    }

    public RadioDiagCallbackStub mDiagCallBackStub = new RadioDiagCallbackStub();
    public Handler mHandler = Mockito.mock(Handler.class);
    TunerDiagCallbackAdapter mDiagCallbackAdapter = new TunerDiagCallbackAdapter(mDiagCallBackStub, mHandler);

    /*
     * UnitTest_TunerDiagCallbackAdapter_1
     */

    @Test
    public void UnitTest_TunerDiagCallbackAdapter_1() throws Exception {

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        assertEquals(mDiagCallBackStub, field.get(mDiagCallbackAdapter));
    }

    /*
     * UnitTest_TunerDiagCallbackAdapter_2
     */

    @Test
    public void UnitTest_TunerDiagCallbackAdapter_2() throws Exception {

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mHandler");
        field.setAccessible(true);
        assertEquals(mHandler, field.get(mDiagCallbackAdapter));
    }

    /*
     * UnitTest_TunerDiagCallbackAdapter_3
     */

    @Test
    public void UnitTest_TunerDiagCallbackAdapter_3() throws Exception {

        TunerDiagCallbackAdapter testDiagCallbackAdapter = new TunerDiagCallbackAdapter(mDiagCallBackStub, null);
        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mHandler");
        field.setAccessible(true);
        Handler handler = (Handler) field.get(testDiagCallbackAdapter);
        assertEquals(true, null != handler);
    }

    /*
     * UnitTest_close_1
     */

    @Test
    public void UnitTest_close_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallbackAdapter.class, "close");
        mDiagCallbackAdapter.close();
    }

    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() throws Exception {

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mDiagCallbackAdapter, true);
        boolean result = true;
        try {
            mDiagCallbackAdapter.close();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_1
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        mDiagCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_2
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "e", anyInt(), any(String.class));
        mDiagCallbackAdapter.onCurrentProgramInfoChanged(null);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_3
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_3() throws Exception {

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mDiagCallbackAdapter, true);
        boolean result = true;
        try {
            mDiagCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
        } catch (IllegalArgumentException e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onTunerStateChanged_1
     */

    @Test
    public void UnitTest_onTunerStateChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerDiagCallbackAdapter.class, "onTunerStateChanged", anyInt());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "v", anyInt(), any());

        mDiagCallbackAdapter.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /*
     * UnitTest_onTunerStateChanged_2
     */

    @Test
    public void UnitTest_onTunerStateChanged_2() throws Exception {

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mDiagCallbackAdapter, true);

        boolean result = true;
        try {
            mDiagCallbackAdapter.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
        } catch (Exception e) {
            result = true;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onTunerUseStateChanged_1
     */
    @Test
    public void UnitTest_onTunerUseStateChanged_1(){
        List<RadioManager.TunerUseStatus> params = new ArrayList<RadioManager.TunerUseStatus>();
        boolean result = true;
        try {
            mDiagCallbackAdapter.onTunerUseStateChanged(params);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onTunerUseStateChanged_2
     */
    @Test
    public void UnitTest_onTunerUseStateChanged_2(){
        boolean result = true;
        try {
            mDiagCallbackAdapter.onTunerUseStateChanged(null);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onTunerUseStateChanged_3
     */
    @Test
    public void UnitTest_onTunerUseStateChanged_3() throws Exception {
        List<RadioManager.TunerUseStatus> params = new ArrayList<RadioManager.TunerUseStatus>();

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mDiagCallbackAdapter, true);

        boolean result = true;
        try {
            mDiagCallbackAdapter.onTunerUseStateChanged(params);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onVendorStatusChanged_1
     */
    @Test
    public void UnitTest_onVendorStatusChanged_1(){
        int type = 0;
        List<String> params = new ArrayList<String>();
        boolean result = true;
        try {
            mDiagCallbackAdapter.onVendorStatusChanged(type, params);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onVendorStatusChanged_2
     */
    @Test
    public void UnitTest_onVendorStatusChanged_2() throws Exception {
        int type = 0;
        boolean result = true;

        try {
            mDiagCallbackAdapter.onVendorStatusChanged(type, null);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

    /**
     * UnitTest_onVendorStatusChanged_3
     */
    @Test
    public void UnitTest_onVendorStatusChanged_3() throws Exception {
        int type = 0;
        List<String> params = new ArrayList<String>();
        boolean result = true;

        Field field = TunerDiagCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mDiagCallbackAdapter, true);

        try {
            mDiagCallbackAdapter.onVendorStatusChanged(type, params);
        } catch (Exception e) {
            result = false;
        }
        assertEquals(true, result);
    }

}
