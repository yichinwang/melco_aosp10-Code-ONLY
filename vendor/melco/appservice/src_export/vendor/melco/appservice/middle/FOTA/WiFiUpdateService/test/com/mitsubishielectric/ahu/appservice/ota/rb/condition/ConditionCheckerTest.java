package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import android.os.Binder;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryState;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryStateHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IIgnitionStateListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x80;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x87;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({ ConditionChecker.class, MelcoPL.class, IgnitionStateHandler_0x85_0x80.class, IgnitionStateHandler_0x85_0x87.class})
public class ConditionCheckerTest {
    private IIgnitionStateListener mIgnitionStateListener;
    private IIgnitionStateListener mIgnitionStateListener0x850x87;
    private ConditionChecker mConditionChecker;
    @Mock private BatteryHelper mockBatteryHelper;
    @Mock IgnitionStateHandler_0x85_0x80 mockIgnitionStateHandler0x850x80;
    @Mock IgnitionStateHandler_0x85_0x87 mockIgnitionStateHandler0x850x87;
    @Mock ICpuComServiceErrorListener.Stub mockICpuComServiceErrorListenerStub;
    @Mock Stream<String> mockString;
    @Mock BatteryState mockState;
    @Mock BatteryStateHandler mockStateHandler;
    @Mock EngineCyclesStopWatch spyStopWatch;

    @Before
    public void setUp() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(BatteryStateHandler.class).withNoArguments().thenReturn(mockStateHandler);
        PowerMockito.whenNew(IgnitionStateHandler_0x85_0x80.class).withAnyArguments().thenReturn(mockIgnitionStateHandler0x850x80);
        PowerMockito.whenNew(IgnitionStateHandler_0x85_0x87.class).withAnyArguments().thenReturn(mockIgnitionStateHandler0x850x87);
        PowerMockito.whenNew(EngineCyclesStopWatch.class).withAnyArguments().thenReturn(spyStopWatch);
        mConditionChecker = new ConditionChecker(mockBatteryHelper);
        mIgnitionStateListener = mConditionChecker.new IgnitionStateListener_0x85_0x80();
        mIgnitionStateListener0x850x87 = mConditionChecker.new IgnitionStateListener_0x85_0x87();
    }

    @Test
    public void isConditionMet() {
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(false);

        boolean result = mConditionChecker.isCurrentIgnCycleMetBatteryConditions();
        assertEquals(result, true);
    }

    @Test
    public void isConditionMetFalse() {
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(true);

        boolean result = mConditionChecker.isCurrentIgnCycleMetBatteryConditions();
        assertEquals(result, false);

    }

    @Test
    public void isConditionMetThird() {
        final String[] BATTERY_CHECK_SUPPORTED_MODELS = new String[] {"WL"};
        PowerMockito.mockStatic(Arrays.class);
        PowerMockito.when(Arrays.stream(eq(BATTERY_CHECK_SUPPORTED_MODELS))).thenReturn(mockString);
        PowerMockito.when(mockString.anyMatch(any())).thenReturn(true);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(true);
        PowerMockito.when(MelcoPL.getFwId()).thenReturn("WL");
        when(mockStateHandler.getCurrentState()).thenReturn(mockState);

        boolean result = mConditionChecker.isCurrentIgnCycleMetBatteryConditions();
        assertEquals(result, false);
    }

    @Test
    public void isConditionMetThirdFalse() {
        final String[] BATTERY_CHECK_SUPPORTED_MODELS = new String[] {"WL"};
        final int BATTERY_SNA = 127;

        PowerMockito.mockStatic(Arrays.class);
        PowerMockito.when(Arrays.stream(eq(BATTERY_CHECK_SUPPORTED_MODELS))).thenReturn(mockString);
        PowerMockito.when(mockString.anyMatch(any())).thenReturn(true);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(true);
        PowerMockito.when(MelcoPL.getFwId()).thenReturn("WL");
        when(mockStateHandler.getCurrentState()).thenReturn(mockState);
        when(mockState.getBatteryLevel()).thenReturn(BATTERY_SNA);

        boolean result = mConditionChecker.isCurrentIgnCycleMetBatteryConditions();
        assertEquals(result, false);
    }

    @Test
    public void isConditionMetBatteryCheck() {
        Boolean result = false;
        final String[] BATTERY_CHECK_SUPPORTED_MODELS = new String[] {"WL"};
        PowerMockito.mockStatic(Arrays.class);
        PowerMockito.when(Arrays.stream(eq(BATTERY_CHECK_SUPPORTED_MODELS))).thenReturn(mockString);
        PowerMockito.when(mockString.anyMatch(any())).thenReturn(true);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(true);
        PowerMockito.when(MelcoPL.getFwId()).thenReturn("WL");
        when(mockStateHandler.getCurrentState()).thenReturn(mockState);
        when(mockBatteryHelper.isBatteryCheckSupported(anyBoolean())).thenReturn(true);
        when(mockBatteryHelper.isBatteryLevelGood(anyBoolean())).thenReturn(result);
        assertEquals(result, mConditionChecker.isCurrentIgnCycleMetBatteryConditions());
        verify(mockBatteryHelper).isBatteryLevelGood(anyBoolean());

    }

    @Test
    public void isConditionMetBatteryCheckFalse() {
        final String[] BATTERY_CHECK_SUPPORTED_MODELS = new String[] {"WL"};
        final int BATTERY_SNA = 127;

        PowerMockito.mockStatic(Arrays.class);
        PowerMockito.when(Arrays.stream(eq(BATTERY_CHECK_SUPPORTED_MODELS))).thenReturn(mockString);
        PowerMockito.when(mockString.anyMatch(any())).thenReturn(true);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.getConditionCheck()).thenReturn(true);
        PowerMockito.when(MelcoPL.getFwId()).thenReturn("WL");
        when(mockStateHandler.getCurrentState()).thenReturn(mockState);
        when(mockState.getBatteryLevel()).thenReturn(BATTERY_SNA);

        boolean result = mConditionChecker.isCurrentIgnCycleMetBatteryConditions();
        assertEquals(result, false);
    }

    @Test
    public void onIgnitionOff() {

        mIgnitionStateListener.onIgnition(8);
        verify(spyStopWatch).start();
    }

    @Test
    public void onIgnitionElse() {

        mIgnitionStateListener.onIgnition(9);
        verify(spyStopWatch).stop();
    }
}
