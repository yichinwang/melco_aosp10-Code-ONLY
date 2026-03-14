package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WirelessContextTest {
    private WirelessContext mWirelessContext;

    @Before
    public void setUp() throws Exception {
        mWirelessContext = new WirelessContext();
    }

    @Test
    public void setFotaUpdateState() {
        final EFotaUpdateState state = EFotaUpdateState.AVAILABLE;
        mWirelessContext.setFotaUpdateState(state);
        assertEquals(mWirelessContext.getFotaUpdateState(), state);
    }

    @Test
    public void getFotaUpdateDafaultState() {
        assertEquals(mWirelessContext.getFotaUpdateState(), EFotaUpdateState.UNKNOWN);
    }
}
