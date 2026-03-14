/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EAmmRequest;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IAmmEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class AmmRequestNotificationTaskTest {
    @Mock private IAmmEventListener mAmmEventListenerMock;

    private AmmRequestNotificationTask mAmmRequestNotificationTask;

    @Test
    public void runStartStream() {
        final EAmmRequest request = EAmmRequest.START_STREAM;
        mAmmRequestNotificationTask =
                new AmmRequestNotificationTask(mAmmEventListenerMock, request);

        mAmmRequestNotificationTask.run();

        verify(mAmmEventListenerMock).onStartStream();
    }

    @Test
    public void runStopStream() {
        final EAmmRequest request = EAmmRequest.STOP_STREAM;
        mAmmRequestNotificationTask =
                new AmmRequestNotificationTask(mAmmEventListenerMock, request);

        mAmmRequestNotificationTask.run();

        verify(mAmmEventListenerMock).onStopStream();
    }

    @Test(expected = IllegalArgumentException.class)
    public void runWithNullRequest() {
        mAmmRequestNotificationTask = new AmmRequestNotificationTask(mAmmEventListenerMock, null);

        mAmmRequestNotificationTask.run();
    }

    @Test
    public void runWithNullRequestListener() {
        final EAmmRequest request = EAmmRequest.START_STREAM;
        mAmmRequestNotificationTask = new AmmRequestNotificationTask(null, request);

        mAmmRequestNotificationTask.run();
        verifyNoMoreInteractions(mAmmEventListenerMock);
    }
}
