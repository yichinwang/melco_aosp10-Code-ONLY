/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemStateTransitionSecondAppPopupRequestProcessorTest {
    @Mock private ISystemStateTransitionSecondAppPopupRequestProcessorListener mListenerMock1;

    @Mock private ISystemStateTransitionSecondAppPopupRequestProcessorListener mListenerMock2;

    @Spy
    private List<ISystemStateTransitionSecondAppPopupRequestProcessorListener> mListenersSpy =
            new ArrayList<>();

    @InjectMocks private SystemStateTransitionSecondAppPopupRequestProcessor mProcessor;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mListenersSpy.add(mListenerMock1);
        mListenersSpy.add(mListenerMock2);
        Whitebox.setInternalState(mProcessor, "mListeners", mListenersSpy);
    }

    @Test(expected = NullPointerException.class)
    public void addListenerNullObject() {
        mProcessor.addListener(null);

        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }

    @Test
    public void addListener() {
        mProcessor.addListener(
                mock(ISystemStateTransitionSecondAppPopupRequestProcessorListener.class));

        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }

    @Test
    public void notifyPowerButtonPressedOrDoorOpenedInTimed() {
        mProcessor.notifyPowerButtonPressedOrDoorOpenedInTimed();

        verify(mListenerMock1).notifyPowerButtonPressedOrDoorOpenedInTimed();
        verify(mListenerMock2).notifyPowerButtonPressedOrDoorOpenedInTimed();
    }
}
