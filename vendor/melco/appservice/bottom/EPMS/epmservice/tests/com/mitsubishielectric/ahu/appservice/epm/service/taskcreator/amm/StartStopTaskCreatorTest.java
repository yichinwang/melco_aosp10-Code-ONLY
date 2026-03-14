/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    StartStopTaskCreator.class,
    AudioModeManager.class,
    StartStopNotificationTask.class
})
public class StartStopTaskCreatorTest {
    @Mock private AudioModeManager mAudioModeManagerMock;

    @Mock private StartStopNotificationTask mStartStopNotificationTaskMock;

    @InjectMocks private StartStopTaskCreator mStartStopTaskCreator;

    @Before
    public void setUp() {
        mStartStopTaskCreator = new StartStopTaskCreator(mAudioModeManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void onNullParameterConstructorMustThrowNullPointerException() {
        new StartStopTaskCreator(null);
    }

    @Test
    public void create() throws Exception {
        final EStartStopStreamResult request = EStartStopStreamResult.NO_ERROR;
        whenNew(StartStopNotificationTask.class)
                .withArguments(mAudioModeManagerMock, request)
                .thenReturn(mStartStopNotificationTaskMock);

        assertEquals(mStartStopNotificationTaskMock, mStartStopTaskCreator.create(request));
    }
}
