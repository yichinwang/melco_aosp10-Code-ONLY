/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.singlethreadexecutor;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class SingleThreadExecutorTest {
    @Mock private Runnable mRunnableMock;

    @Mock private Throwable mThrowable;

    private SingleThreadExecutor mExecutor;

    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));

        mExecutor = new SingleThreadExecutor();
    }

    @Test
    public void afterExecute() {
        mExecutor.afterExecute(mRunnableMock, mThrowable);

        verify(mThrowable).getMessage();
    }

    @Test
    public void afterExecuteWithNullRunnable() {
        mExecutor.afterExecute(null, mThrowable);

        verify(mThrowable).getMessage();
    }

    @Test
    public void afterExecuteWithNullThrowable() {
        mExecutor.afterExecute(mRunnableMock, null);

        verifyZeroInteractions(mThrowable);
    }
}
