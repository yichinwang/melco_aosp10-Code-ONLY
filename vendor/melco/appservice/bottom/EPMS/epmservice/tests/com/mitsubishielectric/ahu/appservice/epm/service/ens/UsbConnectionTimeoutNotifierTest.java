/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.IEnsEventTaskCreator;
import java.util.concurrent.Executor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UsbConnectionTimeoutNotifierTest {
    @Mock private IEnsEventTaskCreator mEnsEventTaskCreatorMock;

    @Mock private Executor mExecutorMock;

    @Mock private Runnable mRunnableMock;

    private UsbConnectionTimeoutNotifier mUsbConnectionTimeoutNotifier;

    @Before
    public void setup() {
        when(mEnsEventTaskCreatorMock.createUsbConnectionTimeoutNotificationTask())
                .thenReturn(mRunnableMock);
        mUsbConnectionTimeoutNotifier =
                new UsbConnectionTimeoutNotifier(mEnsEventTaskCreatorMock, mExecutorMock);
    }

    @Test
    public void onTimeoutSubmitsUsbConnectionNotificationTask() {
        mUsbConnectionTimeoutNotifier.onTimeout();
        verify(mExecutorMock).execute(mRunnableMock);
    }
}
