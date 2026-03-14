/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DLog.class})
public class QueuePollerTest {
    private static final int DLOG_ID_INTERRUPTED = 1001;

    private class QueueEvent {

    }

    private QueuePoller<QueueEvent> mPoller;

    @Mock
    private BlockingQueue<QueueEvent> mQueue;

    @Mock
    private DLog dLog;

    @Before
    public void setUp() {
        mPoller = new QueuePoller<>(mQueue, dLog);
    }

    @Test
    public void pollEmptyTest() throws InterruptedException {
        when(mQueue.poll(anyInt(), anyObject())).thenReturn(null);

        QueueEvent event = mPoller.pollWithTimeout(1, DLOG_ID_INTERRUPTED);

        verify(mQueue).poll(1, TimeUnit.SECONDS);
        verifyNoMoreInteractions(dLog);
        assertNull(event);
    }

    @Test
    public void pollNotEmptyTest() throws InterruptedException {
        when(mQueue.poll(anyInt(), anyObject())).thenReturn(new QueueEvent());

        QueueEvent event = mPoller.pollWithTimeout(1, DLOG_ID_INTERRUPTED);

        verify(mQueue).poll(1, TimeUnit.SECONDS);
        verifyNoMoreInteractions(dLog);
        assertNotNull(event);
    }

    @Test
    public void pollInterruptedTest() throws InterruptedException {
        when(mQueue.poll(anyInt(), anyObject())).thenThrow(new InterruptedException());

        QueueEvent event = mPoller.pollWithTimeout(1, DLOG_ID_INTERRUPTED);

        verify(mQueue).poll(1, TimeUnit.SECONDS);
        verify(dLog).w(DLOG_ID_INTERRUPTED);
        assertNull(event);
        assertTrue(Thread.interrupted());
    }
}
