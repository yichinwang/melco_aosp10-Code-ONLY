package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PrefsPersisterTest {
    @Mock private PersistentStore mockPersistentStore;
    @Mock private AbstractState mockState;
    private static final String NEEDED_KEY = "state_machine_persist_state";
    private final String NEEDED_INITIAL_VALUE = null;

    private PrefsPersister mPrefsPersister;

    @Before
    public void setUp() {
        mPrefsPersister = new PrefsPersister(mockPersistentStore);
    }

    @Test
    public void restoreDefaultSate() {
        final String givenStateName = "IdleState";
        when(mockState.getName()).thenReturn(givenStateName);
        when(mockPersistentStore.readString(anyString(), anyString())).thenReturn(givenStateName);
        AbstractState result = mPrefsPersister.restoreOrDefault(mockState);
        assertEquals(result.getName(), givenStateName);
    }

    @Test
    public void addStateRestoreState() {
        // Some another state
        AbstractState givenState = mock(AbstractState.class);
        mPrefsPersister.addState(givenState);

        // Emulate saved state
        when(mockPersistentStore.readString(anyString(), anyString())).thenReturn(givenState.getClass().getSimpleName());

        // Restore given state
        AbstractState result = mPrefsPersister.restoreOrDefault(mockState);
        assertEquals(givenState.getClass().getSimpleName(), result.getClass().getSimpleName());
    }

    @Test
    public void persist() {
        final String givenStateName = "IdleState";
        when(mockState.getName()).thenReturn(givenStateName);
        when(mockPersistentStore.writeString(anyString(),anyString())).thenReturn(true);
        mPrefsPersister.persist(mockState);
        verify(mockPersistentStore).writeString(NEEDED_KEY, givenStateName);
    }

    @Test
    public void reset() {
        when(mockPersistentStore.remove(anyString())).thenReturn(true);
        mPrefsPersister.reset();
        verify(mockPersistentStore).remove(NEEDED_KEY);
    }
}
