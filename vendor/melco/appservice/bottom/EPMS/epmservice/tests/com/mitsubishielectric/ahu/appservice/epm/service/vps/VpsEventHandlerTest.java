/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps.IVpsTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import java.util.concurrent.Executor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, IVehiclePowerServiceListener.Stub.class, Executor.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class VpsEventHandlerTest {
    private final Executor mExecutorMock;

    private final IVpsTaskCreator mVpsTaskCreatorMock;

    private final VpsEventHandler mVpsEventHandler;

    private final Runnable mRunnableMock;

    public VpsEventHandlerTest() {
        MemberModifier.suppress(MemberMatcher.method(MLog.class, "i"));
        MemberModifier.suppress(
                MemberMatcher.everythingDeclaredIn(IVehiclePowerServiceListener.Stub.class));

        mExecutorMock = mock(Executor.class);
        mVpsTaskCreatorMock = mock(IVpsTaskCreator.class);
        mRunnableMock = mock(Runnable.class);

        mVpsEventHandler = new VpsEventHandler(mExecutorMock, mVpsTaskCreatorMock);
    }

    @Test
    public void onAppStart() throws RemoteException {
        when(mVpsTaskCreatorMock.create(EVpsEvent.APP_START)).thenReturn(mRunnableMock);

        mVpsEventHandler.onAppStart();

        verify(mExecutorMock).execute(mRunnableMock);
    }

    @Test
    public void onAppRestart() throws RemoteException {
        when(mVpsTaskCreatorMock.create(EVpsEvent.APP_RESTART)).thenReturn(mRunnableMock);

        mVpsEventHandler.onAppRestart();

        verify(mExecutorMock).execute(mRunnableMock);
    }

    @Test
    public void onAppStop() throws RemoteException {
        when(mVpsTaskCreatorMock.create(EVpsEvent.APP_STOP)).thenReturn(mRunnableMock);

        mVpsEventHandler.onAppStop();

        verify(mExecutorMock).execute(mRunnableMock);
    }

    @Test
    public void onAppResume() throws RemoteException {
        when(mVpsTaskCreatorMock.create(EVpsEvent.APP_RESUME)).thenReturn(mRunnableMock);

        mVpsEventHandler.onAppResume();

        verify(mExecutorMock).execute(mRunnableMock);
    }
}
