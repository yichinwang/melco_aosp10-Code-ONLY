/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import static junit.framework.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.verify;

import android.os.Binder;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        UpdateStatusServiceIF.class,
        UpdateStatusServiceImpl.class
})
public class UpdateStatusServiceIFTest {

    private class MockUpdateStatusListener implements IUpdateStatusListener {

        @Override
        public void onResult(UPDATE_STATUS type) throws android.os.RemoteException {
            synchronized (this) {
                notifyAll(  );
            }
        }

        @Override
        public android.os.IBinder asBinder() {
            return null;
        }
    };
    @Mock
    private MockUpdateStatusListener mockListener;

    @Mock
    private UpdateStatusServiceImpl mockUpdateStatusServiceImpl;

    UpdateStatusServiceIF mUpdateStatusServiceIF;

    @Before
    public void setUp() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        MockitoAnnotations.initMocks(this);
    }

    private void requestResult() throws Exception {
        mUpdateStatusServiceIF.requestResult();
        // Thread.sleep(300);
        synchronized (mockListener) {
            mockListener.wait(300);
        }
    }

    @Test
    public void testCreateUpdateStatusServiceIF() {
        mUpdateStatusServiceIF = new UpdateStatusServiceIF(mockUpdateStatusServiceImpl);
        assertNotNull(mUpdateStatusServiceIF);
    }

    @Test
    public void testSubscribeListenerWithNull() {
        mUpdateStatusServiceIF = new UpdateStatusServiceIF(mockUpdateStatusServiceImpl);
        mUpdateStatusServiceIF.subscribeListener(null);
        verify(mockUpdateStatusServiceImpl).subscribeListener(null);
    }

    @Test
    public void testSubscribeListenerWithNotNull() {
        mUpdateStatusServiceIF = new UpdateStatusServiceIF(mockUpdateStatusServiceImpl);
        mUpdateStatusServiceIF.subscribeListener(mockListener);
        verify(mockUpdateStatusServiceImpl).subscribeListener(mockListener);
    }

    @Test
    public void testRequestResult() throws Exception {
        mUpdateStatusServiceIF = new UpdateStatusServiceIF(mockUpdateStatusServiceImpl);
        requestResult();
        verify(mockUpdateStatusServiceImpl).requestResult();
    }
}
