/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.processor;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateTransitionFotaUpdateProcessorTest {
    @Spy
    private List<ISystemStateTransitionFotaUpdateProcessorListener> mListenersSpy =
            new ArrayList<>();

    @Mock private ISystemStateTransitionFotaUpdateProcessorListener mListenerMock;

    private SystemStateTransitionFotaUpdateProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mProcessor = new SystemStateTransitionFotaUpdateProcessor();
        Whitebox.setInternalState(mProcessor, "mListeners", mListenersSpy);
    }

    @Test(expected = NullPointerException.class)
    public void addListenerIsNull() {
        mProcessor.addListener(null);
    }

    @Test
    public void addListener() {
        mProcessor.addListener(mListenerMock);

        assertEquals(1, mListenersSpy.size());
    }

    @Test
    public void onSystemStateTransitionFotaUpdate() {
        mProcessor.addListener(mListenerMock);

        mProcessor.notifyPowerButtonPressedFotaUpdate();

        verify(mListenerMock).notifyPowerButtonPressedFotaUpdate();
    }
}
