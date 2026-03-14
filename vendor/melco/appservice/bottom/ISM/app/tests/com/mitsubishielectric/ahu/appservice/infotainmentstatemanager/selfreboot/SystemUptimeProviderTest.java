/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import static android.os.SystemClock.uptimeMillis;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import android.os.SystemClock;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemClock.class})
public class SystemUptimeProviderTest {
    @InjectMocks private SystemUptimeProvider mSystemUptimeProvider;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(SystemClock.class);
        when(SystemClock.uptimeMillis()).thenReturn((long) 10);
    }

    @Test
    public void getSystemUptimeMillis() {
        assertEquals(uptimeMillis(), mSystemUptimeProvider.getSystemUptimeMillis());
    }
}
