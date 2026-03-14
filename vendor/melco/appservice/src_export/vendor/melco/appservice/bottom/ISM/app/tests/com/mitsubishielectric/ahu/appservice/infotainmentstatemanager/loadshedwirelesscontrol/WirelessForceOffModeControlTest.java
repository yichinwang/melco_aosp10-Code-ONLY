package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WirelessForceOffModeControlTest {
    @Mock private IConnectionManagerAdapter mConnectionManagerAdapterMock;

    private WirelessForceOffModeControl mWirelessForceOffModeControl;

    @Before
    public void setUp() {
        mWirelessForceOffModeControl =
                new WirelessForceOffModeControl(mConnectionManagerAdapterMock);
    }

    @Test(expected = NullPointerException.class)
    public void cmsAdapterIsNull() {
        mWirelessForceOffModeControl = new WirelessForceOffModeControl(null);
    }

    @Test
    public void loadShedOn() {
        mWirelessForceOffModeControl.onLoadShedStateChanged(true);
        verify(mConnectionManagerAdapterMock).forceWirelessDisable();
    }

    @Test
    public void loadShedOff() {
        mWirelessForceOffModeControl.onLoadShedStateChanged(false);
        verify(mConnectionManagerAdapterMock).forceWirelessEnable();
    }
}
