/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class AntitheftNotificationProcessorTest {
    private List<IAntitheftProcessorListener> mListeners;
    private final boolean mState = true;
    private AntitheftNotificationProcessor mNotificationProcessor;

    @Mock private IAntitheftProcessorListener mListener1Mock;

    @Mock private IAntitheftProcessorListener mListener2Mock;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mListeners = Arrays.asList(mListener1Mock, mListener2Mock);
        mNotificationProcessor = new AntitheftNotificationProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void instantiate_NullListener() {
        mNotificationProcessor =
                new AntitheftNotificationProcessor(Arrays.asList(mListener1Mock, null));
    }

    @Test
    public void onAntitheftStateChanged() {
        mNotificationProcessor.onAntitheftStateChanged(mState);

        verify(mListener1Mock).onAntitheftStateChanged(mState);
        verify(mListener2Mock).onAntitheftStateChanged(mState);

        mNotificationProcessor.onAntitheftStateChanged(mState);

        verifyNoMoreInteractions(mListener1Mock);
        verifyNoMoreInteractions(mListener2Mock);
    }

    @Test
    public void onAntitheftStateChanged_ListenerException() {
        willAnswer(
                        invocation -> {
                            throw new Exception("Message");
                        })
                .given(mListener1Mock)
                .onAntitheftStateChanged(mState);

        mNotificationProcessor.onAntitheftStateChanged(mState);

        verify(mListener1Mock).onAntitheftStateChanged(mState);
        verify(mListener2Mock).onAntitheftStateChanged(mState);
    }
}
