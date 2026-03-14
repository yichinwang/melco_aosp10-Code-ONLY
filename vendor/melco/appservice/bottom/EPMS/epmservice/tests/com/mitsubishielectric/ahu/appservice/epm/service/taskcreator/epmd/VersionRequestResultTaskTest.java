/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class, FwVersion.class})
public class VersionRequestResultTaskTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    @Mock private FwVersion mFwVersionMock;

    @InjectMocks private VersionRequestResultTask mVersionRequestResultTask;

    @Test
    public void run() {
        mVersionRequestResultTask.run();

        verify(mEpmdEventListenerMock).onVersionRequestResult(mFwVersionMock);
    }
}
