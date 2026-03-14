/**
 * @file        ExternalInputKeyServiceListenerTest.java
 * Class used to test ExternalInputKeyServiceListenerTest.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import android.os.SharedMemory;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * Class used to test ExternalInputKeyServiceListenerTest.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class,
        LogdogCyclicData.class, SharedMemory.class,
        IExternalInputKeyServiceListener.Stub.class, IExternalInputKeyServiceListener.class})
public class ExternalInputKeyServiceListenerTest {

    /**
     * Variable to store the instance of IExternalInputKeyServiceListener.
     */
    @Mock
    private ExternalInputKeyServiceListener.IExternalInputKeyServiceListener mListener;

    /**
     * Variable to store the instance of ExternalInputKeyServiceListener.
     */
    @InjectMocks
    private ExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(IExternalInputKeyServiceListener.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(IExternalInputKeyServiceListener.Stub.class));
        mExternalInputKeyServiceListener = new ExternalInputKeyServiceListener();
        Whitebox.setInternalState(mExternalInputKeyServiceListener, "mListener", mListener);
    }

    /**
     * Method to test onKeyCB.
     */
    @Test
    public void test_onKeyCB() {
        mExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.PRESS, EKeyPriority.PRIORITY_FOREGROUND);
        verify(mListener).onKeyEvent(EKey.SEEK_UP, EKeyAction.PRESS, EKeyPriority.PRIORITY_FOREGROUND);
    }

    /**
     * Method to test onKeyCB on null listener object.
     */
    @Test
    public void test_onKeyCB_nullListener() {
        Whitebox.setInternalState(mExternalInputKeyServiceListener, "mListener", (Object) null);
        mExternalInputKeyServiceListener.onKeyCB(EKey.SEEK_UP, EKeyAction.PRESS,
                EKeyPriority.PRIORITY_FOREGROUND);
        verify(mListener, never()).onKeyEvent(EKey.SEEK_UP, EKeyAction.PRESS, EKeyPriority.PRIORITY_FOREGROUND);
    }

    /**
     * Method to test onKeyLongPressCB.
     */
    @Test
    public void test_onKeyLongPressCB() {
        mExternalInputKeyServiceListener.onKeyLongPressCB(EKey.SEEK_UP);
        verify(mListener).onKeyLongPressEvent(EKey.SEEK_UP);
    }

    /**
     * Method to test onKeyLongPressCB on null listener.
     */
    @Test
    public void test_onKeyLongPressCB_nullListener() {
        Whitebox.setInternalState(mExternalInputKeyServiceListener, "mListener", (Object) null);
        mExternalInputKeyServiceListener.onKeyLongPressCB(EKey.SEEK_UP);
        verify(mListener, never()).onKeyLongPressEvent(EKey.SEEK_UP);
    }

    /**
     * Method to test onKeyShortPressCB null listener.
     */
    @Test
    public void test_onShortPressCB_nullListener() {
        Whitebox.setInternalState(mExternalInputKeyServiceListener, "mListener", (Object) null);
        mExternalInputKeyServiceListener.onKeyShortPressCB(EKey.SEEK_UP);
        verifyNoMoreInteractions(mListener);
    }
}