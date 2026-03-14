/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x80;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.assertEquals;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL")
@PrepareForTest({IgnOnCounter.class, IgnitionStateHandler_0x85_0x80.class})
public class IgnOnCounterTest {
    @Mock PersistentStore mockPersistentStore;
    @Mock
    IgnitionStateHandler_0x85_0x80 mockIgnitionStateHandler0x850x80;
    @Mock ICpuComServiceListener.Stub mockIIgnitionStateListener;
    private IgnOnCounter mIgnOnCounter;
    private IgnOnCounter.IgnitionStateListener spyIgnitionStateListener;
    private IgnOnCounter spyIgnOnCounter;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(IgnitionStateHandler_0x85_0x80.class).withAnyArguments().thenReturn(mockIgnitionStateHandler0x850x80);
        PowerMockito.whenNew(ICpuComServiceListener.Stub.class).withNoArguments().thenReturn(mockIIgnitionStateListener);

        mIgnOnCounter = new IgnOnCounter(mockPersistentStore);
        spyIgnOnCounter = Mockito.spy(mIgnOnCounter);
        spyIgnitionStateListener = Mockito.spy(spyIgnOnCounter.mIgnitionStateListener);
        PowerMockito.whenNew(IgnOnCounter.IgnitionStateListener.class).withNoArguments().thenReturn(spyIgnitionStateListener);
    }

    @Test
    public void isMaxIgnOnEventsReachedTrue() {
        boolean updateAvailable = true;

        PowerMockito.mockStatic(MelcoPL.class);
        boolean conditionMet = mIgnOnCounter.isMaxIgnOnEventsReached(updateAvailable);
        assertEquals(conditionMet, true);
    }

    @Test
    public void isMaxIgnOnEventsReachedFalse() {
        boolean updateAvailable = false;

        PowerMockito.mockStatic(MelcoPL.class);
        boolean conditionMet = mIgnOnCounter.isMaxIgnOnEventsReached(updateAvailable);
        assertEquals(conditionMet, true);
    }
}
