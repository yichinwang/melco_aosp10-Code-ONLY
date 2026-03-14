/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.EVpsEvent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class, EVpsEvent.class})
public class VpsEventTaskTest {
    @Mock private IVpsEventListener mVpsEventListenerMock;

    private VpsEventTask mVpsEventTask;

    @Test
    public void runAppStart() {
        final EVpsEvent event = EVpsEvent.APP_START;
        mVpsEventTask = new VpsEventTask(mVpsEventListenerMock, event);

        mVpsEventTask.run();

        verify(mVpsEventListenerMock).onAppStart();
    }

    @Test
    public void runAppStop() {
        final EVpsEvent event = EVpsEvent.APP_STOP;
        mVpsEventTask = new VpsEventTask(mVpsEventListenerMock, event);

        mVpsEventTask.run();

        verify(mVpsEventListenerMock).onAppStop();
    }

    @Test
    public void runAppResume() {
        final EVpsEvent event = EVpsEvent.APP_RESUME;
        mVpsEventTask = new VpsEventTask(mVpsEventListenerMock, event);

        mVpsEventTask.run();

        verify(mVpsEventListenerMock).onAppResume();
    }

    @Test
    public void runAppRestart() {
        final EVpsEvent event = EVpsEvent.APP_RESTART;
        mVpsEventTask = new VpsEventTask(mVpsEventListenerMock, event);

        mVpsEventTask.run();

        verify(mVpsEventListenerMock).onAppRestart();
    }

    @Test(expected = IllegalArgumentException.class)
    public void runAppNullVpsEvent() {
        mVpsEventTask = new VpsEventTask(mVpsEventListenerMock, null);

        mVpsEventTask.run();
    }

    @Test
    public void runAppNullVpsEventListener() {
        final EVpsEvent event = EVpsEvent.APP_START;
        mVpsEventTask = new VpsEventTask(null, event);

        mVpsEventTask.run();
        verifyNoMoreInteractions(mVpsEventListenerMock);
    }
}
