/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.appmanagerinstaller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.IIntentSender;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Binder;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.appmanagerinstaller.LocalIntentReceiver*"},
        value = { MLog.class, Binder.class, Utils.class, Thread.class, Bundle.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class LocalIntentReceiverTest {

    private final static String INTENT_SENDER_STUB_FIELD_NAME = "mLocalSender";

    private final static int CODE = 0;

    @Mock private Intent mIntentMock;
    @Mock private IntentSender mIntentSenderMock;
    @Mock private SynchronousQueue mSynchronousQueueMock;
    @Mock private Thread mThreadMock;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(Utils.class);
    }

    @Test
    public void REF_30667_UT_001_getIntentSender() throws Exception {
        whenNew(IntentSender.class).withAnyArguments().thenReturn(mIntentSenderMock);

        assertNotNull(new LocalIntentReceiver().getIntentSender());
    }

    @Test
    public void REF_30667_UT_002_send_getResult_success() throws Exception {
        LocalIntentReceiver receiver = new LocalIntentReceiver();
        IIntentSender.Stub sender =
                Whitebox.getInternalState(receiver, INTENT_SENDER_STUB_FIELD_NAME);

        final Intent[] res = new Intent[1];

        Thread thread = new Thread(() -> {
            try {
                res[0] = receiver.getResult();
            } catch (Exception e) { }
        });
        thread.start();

        sender.send(CODE, mIntentMock, null, null, null, null, null);

        if (!thread.isInterrupted()) {
            thread.join();
        }

        assertEquals(res[0], mIntentMock);
    }

    @Test
    public void REF_30667_UT_003_send_throwInterruptedException() throws Exception {
        whenNew(SynchronousQueue.class).withAnyArguments().thenReturn(mSynchronousQueueMock);
        mockThread();

        LocalIntentReceiver receiver = new LocalIntentReceiver();
        IIntentSender.Stub sender =
                Whitebox.getInternalState(receiver, INTENT_SENDER_STUB_FIELD_NAME);

        doThrow(InterruptedException.class).when(mSynchronousQueueMock).
                offer(mIntentMock, 5, TimeUnit.SECONDS);

        sender.send(CODE, mIntentMock, null, null, null, null, null);

        verifyThreadIsInterrupted();
    }

    private void mockThread() {
        mockStatic(Thread.class);
        when(Thread.currentThread()).thenReturn(mThreadMock);
    }

    private void verifyThreadIsInterrupted() {
        verify(mThreadMock).interrupt();
    }
}
