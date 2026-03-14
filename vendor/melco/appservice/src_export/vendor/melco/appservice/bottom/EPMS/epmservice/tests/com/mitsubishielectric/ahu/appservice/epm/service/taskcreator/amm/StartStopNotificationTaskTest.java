/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class, AudioModeManager.class})
public class StartStopNotificationTaskTest {
    @Mock private AudioModeManager mAudioModeManagerMock;

    private EStartStopStreamResult mStartStopStreamResult = EStartStopStreamResult.NO_ERROR;

    private StartStopNotificationTask mStartStopNotificationTask;

    @Before
    public void setUp() {
        mStartStopNotificationTask =
                new StartStopNotificationTask(mAudioModeManagerMock, mStartStopStreamResult);
    }

    @Test(expected = NullPointerException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new StartStopNotificationTask(null, mStartStopStreamResult);
    }

    @Test(expected = NullPointerException.class)
    public void on2stNullParameterConstructorMustThrowNullPointerException() {
        new StartStopNotificationTask(mAudioModeManagerMock, null);
    }

    @Test
    public void run() {
        mStartStopNotificationTask.run();

        verify(mAudioModeManagerMock)
                .setEndPointStreamChangeResult(mStartStopStreamResult.ordinal());
    }
}
