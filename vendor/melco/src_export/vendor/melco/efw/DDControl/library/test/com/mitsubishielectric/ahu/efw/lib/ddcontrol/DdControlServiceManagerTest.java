package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    IDdControlService.Stub.class,
    DdControlServiceManager.class,
})
public class DdControlServiceManagerTest {
    @Mock private IBinder mBinderMock;

    @Mock private IDdControlService mIDdControlServiceMock;

    /**
     * Because we test a singleton class, we should provide same internal state for each test method
     */
    private ReentrantLock mutex = new ReentrantLock();

    @Before
    public void setUp() {
        mutex.lock();

        Object obj = null;
        Whitebox.setInternalState(DDControlDiagnosticManager.class, "sInstance", obj);
        Whitebox.setInternalState(DDControlDiagnosticManager.class, "sIBinder", obj);
    }

    @After
    public void tearDown() {
        mutex.unlock();
    }

    @Test(expected = IllegalStateException.class)
    public void DDControlDiagnosticManager_nullBinder() {
        DdControlServiceManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void updateBinder_nullService() {
        // when
        PowerMockito.mockStatic(IDdControlService.Stub.class);
        when(IDdControlService.Stub.asInterface(mBinderMock)).thenReturn(null);

        // then
        DdControlServiceManager.setBinder(mBinderMock);
        DdControlServiceManager.getInstance();
    }

    private void initMocks() {
        PowerMockito.mockStatic(IDdControlService.Stub.class);
        when(IDdControlService.Stub.asInterface(mBinderMock)).thenReturn(mIDdControlServiceMock);

        DdControlServiceManager.setBinder(mBinderMock);
    }

    @Test
    public void getJudgmentState() throws RemoteException {
        initMocks();

        for (EJudgmentType judgmentType : EJudgmentType.values()) {
            // when
            DdControlServiceManager.getInstance().getJudgmentState(judgmentType);

            // then
            verify(mIDdControlServiceMock).getJudgmentState(judgmentType);

            Mockito.reset(mIDdControlServiceMock);
        }
    }

    @Test
    public void subscribe() throws RemoteException {
        initMocks();

        // given
        IJudgmentListener iJudgmentListenerMock = mock(IJudgmentListener.class);

        for (EJudgmentType judgmentType : EJudgmentType.values()) {
            // when
            DdControlServiceManager.getInstance().subscribe(judgmentType, iJudgmentListenerMock);

            // then
            verify(mIDdControlServiceMock).subscribe(judgmentType, iJudgmentListenerMock);

            Mockito.reset(mIDdControlServiceMock);
        }
    }

    @Test
    public void unsubscribe() throws RemoteException {
        initMocks();

        // given
        IJudgmentListener iJudgmentListenerMock = mock(IJudgmentListener.class);

        for (EJudgmentType judgmentType : EJudgmentType.values()) {
            // when
            DdControlServiceManager.getInstance().unsubscribe(judgmentType, iJudgmentListenerMock);

            // then
            verify(mIDdControlServiceMock).unsubscribe(judgmentType, iJudgmentListenerMock);

            Mockito.reset(mIDdControlServiceMock);
        }
    }
}
