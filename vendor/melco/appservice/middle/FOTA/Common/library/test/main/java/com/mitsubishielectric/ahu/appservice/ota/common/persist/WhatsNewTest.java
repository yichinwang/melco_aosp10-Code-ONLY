package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WhatsNewTest {
    @Mock private PersistentStore mockPersistentStore;
    private static final String NEEDED_KEY = "whats_new_information";
    private final String NEEDED_INITIAL_VALUE = null;

    private WhatsNew mWhatsNew;

    @Before
    public void setUp() {
        mWhatsNew = new WhatsNew(mockPersistentStore);
    }

    @Test
    public void write() {
        String expectedValue = "Some what's new!";
        when(mockPersistentStore.writeString(anyString(),anyString())).thenReturn(true);
        mWhatsNew.write(expectedValue);
        verify(mockPersistentStore).writeString(NEEDED_KEY, expectedValue);
    }

    @Test
    public void read() {
        String expectedValue = "Some what's new!";
        when(mockPersistentStore.readString(anyString(), anyString())).thenReturn(expectedValue);
        assertEquals(mWhatsNew.read(), expectedValue);
    }

    @Test
    public void remove() {
        when(mockPersistentStore.remove(anyString())).thenReturn(true);
        mWhatsNew.remove();
        verify(mockPersistentStore).remove(NEEDED_KEY);
    }
}