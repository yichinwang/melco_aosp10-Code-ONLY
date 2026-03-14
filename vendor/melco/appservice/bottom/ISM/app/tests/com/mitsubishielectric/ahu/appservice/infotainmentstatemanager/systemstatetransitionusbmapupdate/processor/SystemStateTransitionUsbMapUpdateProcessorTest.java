/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.processor;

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
public class SystemStateTransitionUsbMapUpdateProcessorTest {
    @Spy
    private List<ISystemStateTransitionUsbMapUpdateProcessorListener> mListenersSpy =
            new ArrayList<>();

    @Mock private ISystemStateTransitionUsbMapUpdateProcessorListener mListenerMock;

    private SystemStateTransitionUsbMapUpdateProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mProcessor = new SystemStateTransitionUsbMapUpdateProcessor();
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
    public void onSystemStateTransitionUsbMapUpdate() {
        mProcessor.addListener(mListenerMock);

        mProcessor.notifyPowerButtonPressedUsbMapUpdate();

        verify(mListenerMock).notifyPowerButtonPressedUsbMapUpdate();
    }
}
