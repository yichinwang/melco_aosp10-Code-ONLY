package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class BrickCounterTest {
    @Mock private PersistentStore mockPersistentStore;
    private static final String NEEDED_KEY = "bricked_vcpu_count";
    private static final int NEEDED_INITIAL_VALUE = 0;

    private BrickCounter mBrickCounter;

    @Before
    public void setUp() {
        mBrickCounter = new BrickCounter(mockPersistentStore);
    }

    @Test
    public void addBrick() {
        int givenInitialValue = 100;
        int expectedValue = 101;
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(givenInitialValue);
        when(mockPersistentStore.writeInt(anyString(),anyInt())).thenReturn(true);
        mBrickCounter.addBrick();
        verify(mockPersistentStore).readInt(NEEDED_KEY, NEEDED_INITIAL_VALUE);
        verify(mockPersistentStore).writeInt(NEEDED_KEY, expectedValue);
    }
}
