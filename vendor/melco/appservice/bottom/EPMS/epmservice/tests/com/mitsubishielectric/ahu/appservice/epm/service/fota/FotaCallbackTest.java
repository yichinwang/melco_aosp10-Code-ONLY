package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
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
@PrepareForTest(IUpdateResultCallback.class)
public class FotaCallbackTest {
    @Mock private IUpdateResultCallback mIUpdateResultCallbackMock;

    private FotaCallback mFotaCallback;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mFotaCallback = new FotaCallback(mIUpdateResultCallbackMock);
    }

    @Test(expected = NullPointerException.class)
    public void UpdateResultCallbackIsNull() {
        new FotaCallback(null);
    }

    @Test
    public void notifyStatus() throws RemoteException {
        EUpdateStatus status = EUpdateStatus.NO_ERROR;
        mFotaCallback.registerCallback(mIUpdateResultCallbackMock);
        mFotaCallback.notifyStatus(status);

        verify(mIUpdateResultCallbackMock).onUpdateFinished(status);
    }

    @Test(expected = IllegalStateException.class)
    public void notifystatus_IllegalStateException() {
        EUpdateStatus status = EUpdateStatus.NO_ERROR;
        mFotaCallback.registerCallback(null);

        mFotaCallback.notifyStatus(status);
    }

    @Test
    public void notifyStatus_remoteException() throws RemoteException {
        EUpdateStatus status = EUpdateStatus.NO_ERROR;
        doThrow(RemoteException.class).when(mIUpdateResultCallbackMock).onUpdateFinished(status);

        mFotaCallback.notifyStatus(status);
    }
}
