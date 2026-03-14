/**
 * @file        AlexaPhoneListenerTest.java
 * Class used to test alexa phone manager.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

/**
 * Class used to test alexa phone manager.
 */
public class AlexaPhoneListenerTest {

    /**
     * Variable to store the mock object List of IAlexaAdapterPhoneListener.
     */
    @Mock
    private List<IAlexaAdapterPhoneListener> mAlexaAdapterPhoneListeners;

    /**
     * Variable to store the mock object of Object.
     */
    @Mock
    private Object mAdapterPhoneListenerLock;

    /**
     * Variable to store the mock object of AlexaPhoneListener.
     */
    @InjectMocks
    private AlexaPhoneListener mAlexaPhoneListener;

    /**
     * Variable to store the mock object of IAlexaAdapterPhoneListener.
     */
    @Mock
    private IAlexaAdapterPhoneListener mAdapterManagerListener;

    /**
     * Method to test alexa phone listener test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        ArrayList<IAlexaAdapterPhoneListener> listeners = new ArrayList<>();
        listeners.add(mAdapterManagerListener);
        Whitebox.setInternalState(mAlexaPhoneListener,
                "mAlexaAdapterPhoneListeners",
                listeners);
    }

    /**
     * Method used to test phone listener.
     */
    @Test
    public void test_addPhoneListener() {
        Whitebox.setInternalState(mAlexaPhoneListener, "mAlexaAdapterPhoneListeners",
                mAlexaAdapterPhoneListeners);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaPhoneListener.addPhoneListener(listener);
        verify(mAlexaAdapterPhoneListeners).add(listener);
    }

    /**
     * Method used to test phone listener.
     */
    @Test
    public void test_addPhoneListener_FirstParamNull() {
        Whitebox.setInternalState(mAlexaPhoneListener, "mAlexaAdapterPhoneListeners",
                mAlexaAdapterPhoneListeners);
        mAlexaPhoneListener.addPhoneListener(null);
        verify(mAlexaAdapterPhoneListeners, never()).add(any());
    }

    /**
     * Method used to test remove phone listener.
     */
    @Test
    public void test_removePhoneListener() {
        Whitebox.setInternalState(mAlexaPhoneListener, "mAlexaAdapterPhoneListeners",
                mAlexaAdapterPhoneListeners);
        IAlexaAdapterPhoneListener listener = mock(IAlexaAdapterPhoneListener.class);
        mAlexaPhoneListener.removePhoneListener(listener);
        verify(mAlexaAdapterPhoneListeners, atMost(1)).remove(listener);
    }

    /**
     * Method used to test is phone listener empty.
     */
    @Test
    public void test_isPhoneListEmpty() {
        Whitebox.setInternalState(mAlexaPhoneListener, "mAlexaAdapterPhoneListeners",
                mAlexaAdapterPhoneListeners);
        when(mAlexaAdapterPhoneListeners.isEmpty()).thenReturn(true);
        boolean result = mAlexaPhoneListener.isPhoneListEmpty();
        assertTrue(result);
    }
}