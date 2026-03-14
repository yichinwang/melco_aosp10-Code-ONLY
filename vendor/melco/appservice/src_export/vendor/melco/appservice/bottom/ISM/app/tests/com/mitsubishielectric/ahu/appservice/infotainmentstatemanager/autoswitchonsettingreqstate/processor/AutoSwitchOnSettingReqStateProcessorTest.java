package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchonsettingreqstate.processor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AutoSwitchOnSettingReqStateProcessorTest {
    @Mock private ICpuComSender cpuComSenderMock;

    @Mock private ICpuCommandFactory cpuCommandFactoryMock;

    @Mock private CpuCommand cpuCommandMock;

    @Mock private IAutoSwitchOnSettingReqStateProcessorListener stateProcessorListener1;

    @Mock private IAutoSwitchOnSettingReqStateProcessorListener stateProcessorListener2;

    private ArrayList<EAutoSwitchOnMode> eAutoSwitchOnSettingReqStateArrayList;

    private AutoSwitchOnSettingReqStateProcessor uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        eAutoSwitchOnSettingReqStateArrayList = new ArrayList<>();
        eAutoSwitchOnSettingReqStateArrayList.add(EAutoSwitchOnMode.ACTIVE);
        eAutoSwitchOnSettingReqStateArrayList.add(EAutoSwitchOnMode.NOT_ACTIVE);
        eAutoSwitchOnSettingReqStateArrayList.add(EAutoSwitchOnMode.RECALL_LAST);
        uut = new AutoSwitchOnSettingReqStateProcessor(cpuComSenderMock, cpuCommandFactoryMock);
        uut.addListener(stateProcessorListener1);
        uut.addListener(stateProcessorListener2);
        when(cpuCommandFactoryMock.createAutoSwitchOnCommand(any())).thenReturn(cpuCommandMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ConstructorNullArg1() {
        new AutoSwitchOnSettingReqStateProcessor(null, cpuCommandFactoryMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ConstructorNullArg2() {
        new AutoSwitchOnSettingReqStateProcessor(cpuComSenderMock, null);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void onAutoSwitchOnSettingReqStateChangedToUNKNOWN() {
        uut.onAutoSwitchOnSettingReqStateNotification(EAutoSwitchOnMode.UNKNOWN);
    }

    @Test
    public void onAutoSwitchOnSettingReqStateChanged() {
        for (EAutoSwitchOnMode e : eAutoSwitchOnSettingReqStateArrayList) {
            uut.onAutoSwitchOnSettingReqStateNotification(e);
        }
        verify(stateProcessorListener1, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.ACTIVE);
        verify(stateProcessorListener1, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.NOT_ACTIVE);
        verify(stateProcessorListener1, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.RECALL_LAST);
        verify(stateProcessorListener2, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.ACTIVE);
        verify(stateProcessorListener2, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.RECALL_LAST);
        verify(stateProcessorListener2, times(1))
                .onAutoSwitchOnSettingReqStateChanged(EAutoSwitchOnMode.NOT_ACTIVE);
        verify(cpuCommandFactoryMock, times(1)).createAutoSwitchOnCommand(EAutoSwitchOnMode.ACTIVE);
        verify(cpuCommandFactoryMock, times(1))
                .createAutoSwitchOnCommand(EAutoSwitchOnMode.NOT_ACTIVE);
        verify(cpuCommandFactoryMock, times(1))
                .createAutoSwitchOnCommand(EAutoSwitchOnMode.RECALL_LAST);
        verify(cpuComSenderMock, times(eAutoSwitchOnSettingReqStateArrayList.size()))
                .sendCommand(cpuCommandMock);
    }
}
