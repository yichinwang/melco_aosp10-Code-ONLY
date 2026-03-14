/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.assertEquals;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL")
@PrepareForTest({MelcoPL.class, TBMFreeDaysCounter.class})
public class TBMFreeDaysCounterTest {
    private TBMFreeDaysCounter tbmFreeDaysCounter;
    @Mock PersistentStore mockPersistentStore;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        tbmFreeDaysCounter = new TBMFreeDaysCounter(mockPersistentStore);
    }

    @Test(expected = IllegalArgumentException.class)
    public void isTimePassed() {
        tbmFreeDaysCounter.isTimePassed();
    }

    @Test
    public void isTimePassedWithBooleanArgument() throws Exception {
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.class, "getConditionCheck").thenReturn(true);
        boolean updateAvailable = true;

        boolean output = tbmFreeDaysCounter.isTimePassed(updateAvailable);
        assertEquals(false, output);
    }

    @Test
    public void isTimePassedWithBooleanArgumentFalse() throws Exception {
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.when(MelcoPL.class, "getConditionCheck").thenReturn(true);
        boolean updateAvailable = false;

        boolean output = tbmFreeDaysCounter.isTimePassed(updateAvailable);
        assertEquals(false, output);
    }
}