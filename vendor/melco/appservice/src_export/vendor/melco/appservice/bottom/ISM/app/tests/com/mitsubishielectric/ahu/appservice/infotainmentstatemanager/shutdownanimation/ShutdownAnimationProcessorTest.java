/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutdownAnimationProcessorTest {
    @Mock private IShutdownAnimationEventListener mIShutdownAnimationEventListener1Mock;

    @Mock private IShutdownAnimationEventListener mIShutdownAnimationEventListener2Mock;

    private ShutdownAnimationProcessor mShutdownAnimationProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mShutdownAnimationProcessor = new ShutdownAnimationProcessor();
    }

    @Test
    public void testConstructorWithAParameter() {
        mShutdownAnimationProcessor = new ShutdownAnimationProcessor(new ArrayList<>());
    }

    @Test
    public void onShutdownAnimationCancel() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.onShutdownAnimationCancel();

        verify(mIShutdownAnimationEventListener1Mock, times(1)).onShutdownAnimationCancel();
        verify(mIShutdownAnimationEventListener2Mock, times(1)).onShutdownAnimationCancel();
    }

    @Test
    public void onShutdownAnimationRequest() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.onShutdownAnimationRequest();

        verify(mIShutdownAnimationEventListener1Mock, times(1)).onShutdownAnimationRequest();
        verify(mIShutdownAnimationEventListener2Mock, times(1)).onShutdownAnimationRequest();
    }

    @Test
    public void onShutdownAnimationCancelAfterUnsubscribe1Listener() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.unsubscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.onShutdownAnimationCancel();

        verify(mIShutdownAnimationEventListener1Mock, never()).onShutdownAnimationCancel();
        verify(mIShutdownAnimationEventListener2Mock, times(1)).onShutdownAnimationCancel();
    }

    @Test
    public void onShutdownAnimationRequestAfterUnsubscribe1Listener() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.unsubscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.onShutdownAnimationRequest();

        verify(mIShutdownAnimationEventListener1Mock, times(1)).onShutdownAnimationRequest();
        verify(mIShutdownAnimationEventListener2Mock, never()).onShutdownAnimationRequest();
    }

    @Test
    public void subscribe() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
    }

    @Test
    public void unsubscribe() {
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.subscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.unsubscribe(mIShutdownAnimationEventListener1Mock);
        mShutdownAnimationProcessor.unsubscribe(mIShutdownAnimationEventListener2Mock);
        mShutdownAnimationProcessor.unsubscribe(mIShutdownAnimationEventListener2Mock);
    }
}
