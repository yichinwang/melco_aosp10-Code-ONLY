package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogTunerCallbackAdapter;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

import android.os.Handler;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, CyclicLogTunerCallbackAdapter.class, LogUtil.FwLog.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27)

public class TunerCallbackAdapter_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() {

        PowerMockito.spy(CyclicLogTunerCallbackAdapter.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        ShadowLog.stream = System.out;
    }

    public RadioCallbackStub mCallBackStub = new RadioCallbackStub();
    public Handler mHandler = Mockito.mock(Handler.class);
    TunerCallbackAdapter mCallbackAdapter = new TunerCallbackAdapter(mCallBackStub, mHandler);

    /*
     * UnitTest_TunerCallbackAdapter_1
     */

    @Test
    public void UnitTest_TunerCallbackAdapter_1() throws Exception {

        Field field = TunerCallbackAdapter.class.getDeclaredField("mCallback");
        field.setAccessible(true);

        assertEquals(mCallBackStub, field.get(mCallbackAdapter));
    }

    /*
     * UnitTest_TunerCallbackAdapter_2
     */

    @Test
    public void UnitTest_TunerCallbackAdapter_2() throws Exception {

        Field field = TunerCallbackAdapter.class.getDeclaredField("mHandler");
        field.setAccessible(true);

        assertEquals(mHandler, field.get(mCallbackAdapter));
    }

    /*
     * UnitTest_TunerCallbackAdapter_3
     */

    @Test
    public void UnitTest_TunerCallbackAdapter_3() throws Exception {

        TunerCallbackAdapter testCallbackAdapter = new TunerCallbackAdapter(mCallBackStub, null);
        Field field = TunerCallbackAdapter.class.getDeclaredField("mHandler");
        field.setAccessible(true);
        Handler handler = (Handler) field.get(testCallbackAdapter);

        assertEquals(true, null != handler);
    }

    /*
     * UnitTest_close_1
     */

    @Test
    public void UnitTest_close_1() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "close");
        try {
            mCallbackAdapter.close();
        }
        catch (Exception e){
            result = false;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "close");
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        try {
            mCallbackAdapter.close();
        }
        catch (Exception e){
            result = false;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListNoReceived_1
     */

    @Test
    public void UnitTest_onStationListNoReceived_1() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListNoReceived");
        try {
            mCallbackAdapter.onStationListNoReceived();
        }
        catch (Exception e){
            result = false;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListNoReceived_2
     */

    @Test
    public void UnitTest_onStationListNoReceived_2() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListNoReceived");
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        try {
            mCallbackAdapter.onStationListNoReceived();
        }
        catch (Exception e){
            result = false;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_getCurrentProgramInfo_1
     */

    @Test
    public void UnitTest_getCurrentProgramInfo_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "getCurrentProgramInfo");
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        mCallbackAdapter.onCurrentProgramInfoChanged(programInfo);

        assertEquals(programInfo, mCallbackAdapter.getCurrentProgramInfo());
    }

    /*
     * UnitTest_isAntennaConnected_1
     */

    @Test
    public void UnitTest_isAntennaConnected_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "isAntennaConnected");
        assertEquals(true, mCallbackAdapter.isAntennaConnected());
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_1
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        mCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_2
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        mCallbackAdapter.onCurrentProgramInfoChanged(programInfo);
    }

    /*
     * UnitTest_onAntennaStateChange_1
     */

    @Test
    public void UnitTest_onAntennaStateChange_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onAntennaStateChange", any(boolean.class));
        mCallbackAdapter.onAntennaStateChange(true);
    }

    /*
     * UnitTest_onAntennaStateChange_2
     */

    @Test
    public void UnitTest_onAntennaStateChange_2() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onAntennaStateChange", any(boolean.class));
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        try {
            mCallbackAdapter.onAntennaStateChange(true);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListUpdated_1
     */

    @Test
    public void UnitTest_onStationListUpdated_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListUpdated");
        mCallbackAdapter.onStationListUpdated();
    }

    /*
     * UnitTest_onStationListUpdated_2
     */

    @Test
    public void UnitTest_onStationListUpdated_2() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListUpdated");
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        try {
            mCallbackAdapter.onStationListUpdated();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListUpdatedItem_1
     */

    @Test
    public void UnitTest_onStationListUpdatedItem_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListUpdatedItem", any());
        mCallbackAdapter.onStationListUpdatedItem(null);

    }

    /*
     * UnitTest_onServiceChanged_1
     */

    @Test
    public void UnitTest_onServiceChanged_1() throws Exception {

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onServiceChanged", any());
        mCallbackAdapter.onServiceChanged(programInfo);
    }

    /*
     * UnitTest_onScanProgress_1
     */

    @Test
    public void UnitTest_onScanProgress_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onScanProgress", anyInt());
        mCallbackAdapter.onScanProgress(50);
    }

    /*
     * UnitTest_onScanProgress_2
     */

    @Test
    public void UnitTest_onScanProgress_2() throws Exception {

        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        try {
            mCallbackAdapter.onScanProgress(50);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * UnitTest_onTunerStateChanged_1
     */

    @Test
    public void UnitTest_onTunerStateChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onTunerStateChanged", anyInt());
        mCallbackAdapter.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
    }

    /*
     * UnitTest_onTunerStateChanged_2
     */

    @Test
    public void UnitTest_onTunerStateChanged_2() throws Exception {

        boolean result = true;
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        try {
            mCallbackAdapter.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
        } catch (IllegalArgumentException e) {
            result = false;
            System.out.println(e.getMessage());
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onError_1
     */

    @Test
    public void UnitTest_onError_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onTunerStateChanged", anyInt());
        mCallbackAdapter.onError(RadioManager.TUNER_STATUS_IDLE);
    }

    /*
     * UnitTest_onError_2
     */

    @Test
    public void UnitTest_onError_2() throws Exception {

        boolean result = true;
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        try {
            mCallbackAdapter.onError(RadioManager.TUNER_STATUS_IDLE);
        } catch (IllegalArgumentException e) {
            result = false;
            System.out.println(e.getMessage());
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onFailedServiceChanged_1
     */

    @Test
    public void UnitTest_onFailedServiceChanged_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onFailedServiceChanged");
        mCallbackAdapter.onFailedServiceChanged();
    }

    /*
     * UnitTest_onFailedServiceChanged_2
     */

    @Test
    public void UnitTest_onFailedServiceChanged_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onFailedServiceChanged");
        PowerMockito.doThrow(new IllegalArgumentException("Tuner is already closed!!(onFailedServiceChanged)")).when(LogUtil.FwLog.class, "v", anyInt(), any());

        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        try {
            mCallbackAdapter.onFailedServiceChanged();
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * UnitTest_onFailedServiceChanged_3
     */

    @Test
    public void UnitTest_onFailedServiceChanged_3() {

        boolean result = true;

        try {
            Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
            field.setAccessible(true);
            field.set(mCallbackAdapter, true);
            mCallbackAdapter.onFailedServiceChanged();

        } catch (Exception ex) {
            result = false;
        }
        assertEquals(true, result);

    }

    /*
     * UnitTest_onCurrentProgramInfoChanged_3
     */

    @Test
    public void UnitTest_onCurrentProgramInfoChanged_3() throws Exception {

        boolean result = true;
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentProgramInfoChanged", any());
        PowerMockito.doThrow(new IllegalArgumentException("Tuner is already closed!!(onCurrentProgramInfoChanged)")).when(LogUtil.FwLog.class, "v", anyInt(), any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        try {
            mCallbackAdapter.onCurrentProgramInfoChanged(null);
        } catch (IllegalArgumentException e) {
            result = false;
            System.out.println(e.getMessage());
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_onStationListUpdatedItem_2
     */

    @Test
    public void UnitTest_onStationListUpdatedItem_2() throws Exception {

        boolean result = true;
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onStationListUpdatedItem", any());
        try {
            mCallbackAdapter.onStationListUpdatedItem(null);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true, result);

    }

    /*
     * UnitTest_onServiceChanged_2
     */

    @Test
    public void UnitTest_onServiceChanged_2() throws Exception {

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);

        try {
            mCallbackAdapter.onServiceChanged(programInfo);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /*
     * UnitTest_onCurrentEpgChanged_1
     */

    @Test
    public void UnitTest_onCurrentEpgChanged_1() throws Exception {

        boolean result = true;
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500), null);
        List<RadioManager.EpgInfo> epgs = new ArrayList<RadioManager.EpgInfo>();
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentEpgChanged", any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        try {
            mCallbackAdapter.onCurrentEpgChanged(selector, epgs);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true,result);
    }

    /*
     * UnitTest_onCurrentEpgChanged_2
     */

    @Test
    public void UnitTest_onCurrentEpgChanged_2() throws Exception {

        boolean result = true;
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500), null);
        List<RadioManager.EpgInfo> epgs = new ArrayList<RadioManager.EpgInfo>();
        PowerMockito.doNothing().when(CyclicLogTunerCallbackAdapter.class, "onCurrentEpgChanged", any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        Field field = TunerCallbackAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mCallbackAdapter, true);
        try {
            mCallbackAdapter.onCurrentEpgChanged(selector, epgs);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true,result);
    }

}