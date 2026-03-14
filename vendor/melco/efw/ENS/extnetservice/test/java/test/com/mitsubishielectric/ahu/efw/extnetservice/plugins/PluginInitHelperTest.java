package com.mitsubishielectric.ahu.efw.extnetservice.plugins;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import junit.framework.TestCase;

public class PluginInitHelperTest extends TestCase {
    private static final int TIMEOUT = 500;
    private IExtNetworkControllerBinder mControllerBinder;

    public void testCreatePlugin() throws RemoteException, InterruptedException {
        Semaphore semaphore = new Semaphore(1);
        IExtNetworkPlugin testPlugin = spy(new TestPlugin(semaphore));
        Supplier<IExtNetworkPlugin> creator = mock(Supplier.class);
        PluginInitHelper pluginInitHelper = new PluginInitHelper(1, mControllerBinder);

        when(creator.get()).thenReturn(testPlugin);
        semaphore.acquire();
        pluginInitHelper.registerPlugin(creator);

        assertTrue(semaphore.tryAcquire(TIMEOUT, TimeUnit.MILLISECONDS));
        verify(creator, times(1)).get();
        verify(testPlugin, times(1)).onRegister(mControllerBinder);
    }

    public void testNullPlugin() {
        Supplier<IExtNetworkPlugin> creator = mock(Supplier.class);
        PluginInitHelper pluginInitHelper = new PluginInitHelper(1, mControllerBinder);
        when(creator.get()).thenReturn(null);
        pluginInitHelper.registerPlugin(creator);

        verify(creator, timeout(TIMEOUT).times(1)).get();
    }

    public void testException() throws RemoteException {
        Semaphore semaphore = new Semaphore(1);
        IExtNetworkPlugin testPlugin = spy(new TestPlugin(semaphore));
        Supplier<IExtNetworkPlugin> creator = mock(Supplier.class);
        PluginInitHelper pluginInitHelper = new PluginInitHelper(1, mControllerBinder);

        when(creator.get()).thenReturn(testPlugin).thenReturn(testPlugin);

        doThrow(RemoteException.class).when(testPlugin).onRegister(mControllerBinder);

        pluginInitHelper.registerPlugin(creator);

        verify(creator, timeout(TIMEOUT).times(1)).get();
        verify(testPlugin, timeout(TIMEOUT).times(1)).onRegister(mControllerBinder);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mControllerBinder = mock(IExtNetworkControllerBinder.class);
    }

    private static class TestPlugin implements IExtNetworkPlugin {
        private final Semaphore mSemaphore;

        public TestPlugin(Semaphore semaphore) {
            mSemaphore = semaphore;
        }

        @Override
        public void onRegister(IExtNetworkControllerBinder iExtNetworkControllerBinder)
                throws RemoteException {
            mSemaphore.release();
        }

        @Override
        public IBinder asBinder() {
            return null;
        }
    }
}
