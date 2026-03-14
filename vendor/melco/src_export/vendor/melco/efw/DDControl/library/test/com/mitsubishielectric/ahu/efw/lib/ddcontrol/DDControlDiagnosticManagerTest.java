package com.mitsubishielectric.ahu.efw.lib.ddcontrol;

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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    IDdControlService.Stub.class,
})
public class DDControlDiagnosticManagerTest {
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
        DDControlDiagnosticManager.getInstance();
    }

    @Test(expected = IllegalStateException.class)
    public void updateBinder_nullService() {
        // when
        PowerMockito.mockStatic(IDdControlService.Stub.class);
        when(IDdControlService.Stub.asInterface(mBinderMock)).thenReturn(null);

        // then
        DDControlDiagnosticManager.setBinder(mBinderMock);
        DDControlDiagnosticManager.getInstance();
    }

    private void initMocks() {
        PowerMockito.mockStatic(IDdControlService.Stub.class);
        when(IDdControlService.Stub.asInterface(mBinderMock)).thenReturn(mIDdControlServiceMock);

        DDControlDiagnosticManager.setBinder(mBinderMock);
        DDControlDiagnosticManager.getInstance();
    }

    @Test
    public void disable() throws RemoteException {
        initMocks();

        // when
        DDControlDiagnosticManager.getInstance().disable();

        // then
        verify(mIDdControlServiceMock).disable();
    }

    @Test
    public void enable() throws RemoteException {
        initMocks();

        // when
        DDControlDiagnosticManager.getInstance().enable();

        // then
        verify(mIDdControlServiceMock).enable();
    }

    @Test
    public void isDdControlEnabled() throws RemoteException {
        initMocks();

        // when
        DDControlDiagnosticManager.getInstance().isDdControlEnabled();

        // then
        verify(mIDdControlServiceMock).isDdControlEnabled();
    }
}
