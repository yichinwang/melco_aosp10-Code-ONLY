/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.IStartStopTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.concurrent.Executor;
import org.junit.Assert;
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
@PrepareForTest({IStartStopTaskCreator.class})
public class StartStopResultNotifierTest {
    @Mock private Executor mExecutorMock;

    @Mock private IStartStopTaskCreator mStartStopTaskCreatorMock;

    private StartStopResultNotifier mStartStopResultNotifier;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mStartStopResultNotifier =
                new StartStopResultNotifier(mExecutorMock, mStartStopTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new StartStopResultNotifier(null, mStartStopTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on2stNullParameterConstructorMustThrowNullPointerException() {
        new StartStopResultNotifier(mExecutorMock, null);
    }

    @Test
    public void isStarted() {
        mStartStopResultNotifier.notifyStartResult(EStartStopStreamResult.NO_ERROR);
        Assert.assertEquals(mStartStopResultNotifier.isStarted(), true);
        mStartStopResultNotifier.notifyStopResult(EStartStopStreamResult.NO_ERROR);
        Assert.assertEquals(mStartStopResultNotifier.isStarted(), false);
    }

    @Test
    public void notifyStartResult_NO_ERROR() {
        mStartStopResultNotifier.notifyStartResult(EStartStopStreamResult.NO_ERROR);

        verify(mExecutorMock)
                .execute(mStartStopTaskCreatorMock.create(EStartStopStreamResult.NO_ERROR));
    }

    @Test
    public void notifyStartResult_USB_DISCONNECTED() {
        mStartStopResultNotifier.notifyStartResult(EStartStopStreamResult.USB_DISCONNECTED);

        verify(mExecutorMock)
                .execute(mStartStopTaskCreatorMock.create(EStartStopStreamResult.USB_DISCONNECTED));
    }

    @Test
    public void notifyStopResult_NO_ERROR() {
        mStartStopResultNotifier.notifyStopResult(EStartStopStreamResult.NO_ERROR);

        verify(mExecutorMock)
                .execute(mStartStopTaskCreatorMock.create(EStartStopStreamResult.NO_ERROR));
    }

    @Test
    public void notifyStopResult_USB_DISCONNECTED() {
        mStartStopResultNotifier.notifyStopResult(EStartStopStreamResult.USB_DISCONNECTED);

        verify(mExecutorMock)
                .execute(mStartStopTaskCreatorMock.create(EStartStopStreamResult.USB_DISCONNECTED));
    }
}
