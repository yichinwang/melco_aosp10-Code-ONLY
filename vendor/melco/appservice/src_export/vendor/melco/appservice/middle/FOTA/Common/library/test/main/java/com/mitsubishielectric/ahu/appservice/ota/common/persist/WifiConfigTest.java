package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WifiConfigTest {

    @Mock private PersistentStore mockPersistentStore;
    private WifiConfig mWifiConfig;

    @Before
    public void setUp() {
        mWifiConfig = new WifiConfig(mockPersistentStore);
    }

    @Test
    public void setConfigPopup() {
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mWifiConfig.setConfigPopup(true);
    }

    @Test
    public void isConfigPopupEnabled() {
        boolean expectedValue = true;
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(expectedValue);
        assertEquals(mWifiConfig.isConfigPopupDisabled(), expectedValue);
    }

    @Test
    public void setDoNotShowAgainEnabled() {
        when(mockPersistentStore.writeBoolean(anyString(), anyBoolean())).thenReturn(true);
        mWifiConfig.setDoNotShowAgain(true);
    }

    @Test
    public void isDoNotShowAgainEnabled() {
        boolean expectedValue = true;
        when(mockPersistentStore.readBoolean(anyString(), anyBoolean())).thenReturn(expectedValue);
        assertEquals(mWifiConfig.isDoNotShowAgainEnabled(), expectedValue);
    }
}