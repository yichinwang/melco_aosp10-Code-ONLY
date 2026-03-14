package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public final class DoorStatusControlProcessorTest {
    @Mock private IDoorStatusNotificationProcessorListener mListenerMock;

    private DoorStatusControlProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mProcessor = new DoorStatusControlProcessor(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListeners() {
        new DoorStatusControlProcessor(null);
    }

    @Test
    public void onDoorStatusChangedOpen() {
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock);
    }

    @Test
    public void onDoorStatusChangedDefault() {
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock);
    }

    @Test
    public void onDoorStatusChangedClosed() {
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verifyNoMoreInteractions(mListenerMock);
    }

    @Test
    public void onDoorStatusChangedFromOpenToClosed() {
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.OPEN);
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verify(mListenerMock, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
    }

    @Test
    public void onDoorStatusChangedFromOpenToDefault() {
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.OPEN);
        mProcessor.onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock);
    }
}
