package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LoadShedWirelessControlProcessorTest {
    @Mock private ILoadShedWirelessControl mWirelessControlMock;

    private LoadShedWirelessControlProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mProcessor = new LoadShedWirelessControlProcessor(mWirelessControlMock);
    }

    @Test(expected = NullPointerException.class)
    public void wirelessControlIsNull() {
        mProcessor = new LoadShedWirelessControlProcessor(null);
    }

    @Test
    public void loadShedStateChanged() {
        mProcessor.onLoadShedNotification(true);
        mProcessor.onLoadShedNotification(false);
        verify(mWirelessControlMock, times(1)).onLoadShedStateChanged(true);
        verify(mWirelessControlMock, times(1)).onLoadShedStateChanged(false);
    }

    @Test
    public void loadShedStateChangedECallLegislativeOn() {
        mProcessor.onECallStatusChanged(EECallStatus.LEGISLATIVE_ON);
        mProcessor.onLoadShedNotification(true);
        mProcessor.onLoadShedNotification(false);
        verifyZeroInteractions(mWirelessControlMock);
    }

    @Test
    public void loadShedStateChangedECallPrivateOn() {
        mProcessor.onECallStatusChanged(EECallStatus.PRIVATE_ON);
        mProcessor.onLoadShedNotification(true);
        mProcessor.onLoadShedNotification(false);
        verifyZeroInteractions(mWirelessControlMock);
    }

    @Test
    public void loadShedStateChangedACallIsActive() {
        mProcessor.onACallStatusChanged(EACallStatus.ON);
        mProcessor.onLoadShedNotification(true);
        mProcessor.onLoadShedNotification(false);
        verifyZeroInteractions(mWirelessControlMock);
    }

    @Test
    public void loadShedStateChangedACallStateChanged() {
        mProcessor.onLoadShedNotification(true);
        verify(mWirelessControlMock, times(1)).onLoadShedStateChanged(true);
        mProcessor.onACallStatusChanged(EACallStatus.ON);
        mProcessor.onLoadShedNotification(false);
        verify(mWirelessControlMock, times(1)).onLoadShedStateChanged(false);
    }

    @Test
    public void onLoadShedNotificationChangeLoadChangeState() {
        mProcessor.onLoadShedNotification(true);
        verify(mWirelessControlMock).onLoadShedStateChanged(true);
        mProcessor.onLoadShedNotification(true);
        verify(mWirelessControlMock, times(0)).onLoadShedStateChanged(false);
    }
}
