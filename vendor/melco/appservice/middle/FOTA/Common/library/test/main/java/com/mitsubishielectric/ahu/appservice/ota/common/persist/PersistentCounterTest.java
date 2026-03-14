package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PersistentCounterTest {
    @Mock private PersistentStore mockPersistentStore;
    private static final String NEEDED_KEY = "needed_key";
    private final int NEEDED_INITIAL_VALUE = 0;

    private PersistentCounter mPersistentCounter;

    @Before
    public void setUp() {
        mPersistentCounter = new PersistentCounter(mockPersistentStore, NEEDED_KEY, NEEDED_INITIAL_VALUE);
    }

    @Test
    public void addCount() {
        int givenInitialValue = 100;
        int expectedValue = 101;
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(givenInitialValue);
        when(mockPersistentStore.writeInt(anyString(),anyInt())).thenReturn(true);
        mPersistentCounter.addCount();
        verify(mockPersistentStore).readInt(NEEDED_KEY, NEEDED_INITIAL_VALUE);
        verify(mockPersistentStore).writeInt(NEEDED_KEY, expectedValue);
    }

    @Test
    public void resetCount() {
        when(mockPersistentStore.writeInt(anyString(),anyInt())).thenReturn(true);
        mPersistentCounter.resetCount();
        verify(mockPersistentStore).writeInt(NEEDED_KEY, NEEDED_INITIAL_VALUE);
    }

    @Test
    public void getCount() {
        int expectedValue = 100;
        when(mockPersistentStore.readInt(anyString(),anyInt())).thenReturn(expectedValue);
        assertEquals(mPersistentCounter.getCount(), expectedValue);
        verify(mockPersistentStore).readInt(NEEDED_KEY, NEEDED_INITIAL_VALUE);
    }
}
