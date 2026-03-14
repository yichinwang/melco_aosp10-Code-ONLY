/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

import static junit.framework.Assert.assertTrue;
import static junit.framework.TestCase.assertNull;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.when;

import static org.mockito.Mockito.never;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.google.OtaUsbUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.google.UsbOtaLog;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        Handler.class,
        Context.class,
        UsbOtaLog.class,
        UpdateStatusServiceImpl.class
})
public class UpdateStatusServiceImplTest {

    @Mock
    IPersistentStore mockPersistentStore;

    @Mock
    private Handler mockHandler;

    @Mock
    private Context mockContext;

    @Mock
    private IUpdateStatusListener mockListener;

    @Mock
    private IUpdateStatusListener mockListener2;

    @Mock
    private UpdateStatusServiceImpl mUpdateStatusService;

    Object mLock = new Object();

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(UsbOtaLog.class);

        // Handler.class should be mocked explicitly
        mockHandler = PowerMockito.mock(Handler.class);

        PowerMockito.whenNew(Handler.class).withAnyArguments().thenReturn(mockHandler);

        // Handler.post wrapper
        when(mockHandler.post(any(Runnable.class))).thenAnswer((Answer) invocation -> {
            new Thread(() -> {
                // Execute posted runnable
                invocation.getArgumentAt(0, Runnable.class).run();

                // Unlock test thread
                synchronized (mLock) {
                    mLock.notifyAll();
                }
            }).start();
            return null;
        });

        mUpdateStatusService = null;
    }

    private void requestResult() throws Exception {
        mUpdateStatusService.requestResult();
        // wait until request handling (execution is performed on another thread)
        synchronized (mLock) {
            mLock.wait(3000); // wait 3 sec maximum (just to avoid test stuck, should never happen)
        }
    }

    private void initializeUpdateStatusService() {
        mUpdateStatusService = new UpdateStatusServiceImpl(mockContext, mockPersistentStore);
    }

    private void initializePersistentStore(UPDATE_STATUS status) {
        when(mockPersistentStore.readInt(anyString(), anyInt())).thenReturn(status.toInteger());
        initializeUpdateStatusService();
    }

    @Test
    public void testCreateUpdateStatusServiceImpl_CreateWithNullContext() {
        try {
            mUpdateStatusService = new UpdateStatusServiceImpl(null, mockPersistentStore);
        } catch (NullPointerException e) {
            assertTrue(true);
        }
        assertNull(mUpdateStatusService);
    }

    @Test
    public void testCreateUpdateStatusServiceImpl_CreateWithNullSharedPersistentStore() {
        try {
            mUpdateStatusService = new UpdateStatusServiceImpl(mockContext, null);
        } catch (NullPointerException e) {
            assertTrue(true);
        }
        assertNull(mUpdateStatusService);
    }

    @Test
    public void testUpdateStatusServiceImpl_CreateNormally() {
        initializeUpdateStatusService();

        // no warning messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.w(anyInt(), anyString());

        // no error messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.e(anyInt(), anyString());
    }

    @Test
    public void testStatusServiceImpl_SubscribeWithNullListener() {
        String expectedParamValue = "UpdateStatusService.subscribeListener listener is null";
        initializeUpdateStatusService();

        mUpdateStatusService.subscribeListener(null);

        // warning log is expected
        verifyStatic(UsbOtaLog.class);
        UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, expectedParamValue);
    }

    @Test
    public void testStatusServiceImpl_SubscribeNormally() {
        initializeUpdateStatusService();
        mUpdateStatusService.subscribeListener(mockListener);

        // no warning logs
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.w(anyInt(), anyString());

        // no error messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.e(anyInt(), anyString());
    }

    @Test
    public void testStatusServiceImpl_SubscribeListenerTwice() {
        String expectedParamValue = "UpdateStatusService.subscribeListener listener was already registered";

        initializeUpdateStatusService();
        mUpdateStatusService.subscribeListener(mockListener);
        mUpdateStatusService.subscribeListener(mockListener);

        // warning log is expected
        verifyStatic(UsbOtaLog.class);
        UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, expectedParamValue);
    }

    @Test
    public void testStatusServiceImpl_Subscribe2Listeners() {
        String expectedParamValue = "UpdateStatusService.subscribeListener listener was already registered";

        initializeUpdateStatusService();
        mUpdateStatusService.subscribeListener(mockListener);
        mUpdateStatusService.subscribeListener(mockListener2);

        // no warning logs
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.w(anyInt(), anyString());

        // no error messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.e(anyInt(), anyString());
    }

    @Test
    public void testStatusServiceImpl_RequestResult() throws Exception {
        final UPDATE_STATUS status = UPDATE_STATUS.UPDATE_ONGOING;

        initializePersistentStore(status);
        mUpdateStatusService.subscribeListener(mockListener);

        requestResult();

        // when PersistentStore has been initialized,
        // update status results should return saved in PersistentStore value
        verify(mockListener,times(1)).onResult(status);
    }

    @Test
    public void testStatusServiceImpl_CreateWhenSharedPersistentStoreReadFailed() throws Exception {
        final String exceptionDescription = "readInt method";
        final String expectedMessage = "UpdateStatusService.initPersistentStore Error: " +
                "java.lang.IllegalArgumentException: "+ exceptionDescription;

        when(mockPersistentStore.readInt(anyString(), anyInt())).
                thenAnswer(new Answer<Integer>() {
                    @Override
                    public Integer answer(InvocationOnMock invocation) throws Throwable {
                        throw new IllegalArgumentException(exceptionDescription);
                    }
                });
        initializeUpdateStatusService();

        // warning log is expected
        verifyStatic(UsbOtaLog.class);
        UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, expectedMessage);

        // no error messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.e(anyInt(), anyString());
    }

    @Test
    public void testStatusServiceImpl_RequestResultWhenSharedPersistentStoreReadFailed() throws Exception {
        when(mockPersistentStore.readInt(anyString(), anyInt())).
                thenAnswer(new Answer<Integer>() {
                    @Override
                    public Integer answer(InvocationOnMock invocation) throws Throwable {
                        throw new IllegalArgumentException("failed");
                    }
                });
        initializeUpdateStatusService();

        mUpdateStatusService.subscribeListener(mockListener);
        requestResult();

        // when SharedPersistentStore was not returned value, for this case
        // status UPDATE_STATUS.UPDATE_NOT_STARTED should returned be returned
        verify(mockListener,times(1)).onResult(UPDATE_STATUS.UPDATE_NOT_STARTED);
    }

    @Test
    public void testStatusServiceImpl_RequestResultWhenRemoteExceptionWasThrown() throws Exception {
        final UPDATE_STATUS status = UPDATE_STATUS.UPDATE_NOT_STARTED;

        //PowerMockito.mockStatic(UsbOtaLog.class);

        final String exceptionDescription = "cannot invoke onResult callback!";
        final String expectedMessage = "UpdateStatusService: Access to listener failed: " +
                "android.os.RemoteException: "+ exceptionDescription;

        initializePersistentStore(status);

        // Throw RemoteException on onResult invoke
        doThrow(new RemoteException(exceptionDescription)).when(mockListener).onResult(status);

        mUpdateStatusService.subscribeListener(mockListener);
        requestResult();

        // warning log is expected
        verifyStatic(UsbOtaLog.class);
        UsbOtaLog.w(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, expectedMessage);

        // no error messages expected
        verifyStatic(UsbOtaLog.class, never());
        UsbOtaLog.e(anyInt(), anyString());
    }

    private void checkStatusChangingSync(UPDATE_STATUS from, UPDATE_STATUS to, boolean sync) throws Exception {
        initializePersistentStore(from);

        mUpdateStatusService.subscribeListener(mockListener);
        mUpdateStatusService.setStatus(to);
        mUpdateStatusService.setABSyncStatus(sync);
        requestResult();

        // update status results should be returned and depends on 'to' and 'sync'
        UPDATE_STATUS expectedStatus = (sync && to == UPDATE_STATUS.UPDATE_FINISHED)
                ? UPDATE_STATUS.UPDATE_FINISHED_AB_SYNC_NOT_FINISHED
                : to;
        verify(mockListener,times(1)).onResult(expectedStatus);
    }

    private void checkStatusChanging(UPDATE_STATUS from, UPDATE_STATUS to) throws Exception {
        checkStatusChangingSync(from, to, false);
    }

    @Test
    public void testStatusServiceImpl_StatusChanging_UPDATE_NOT_STARTED_2_UPDATE_ONGOING() throws Exception {
        checkStatusChanging(UPDATE_STATUS.UPDATE_NOT_STARTED, UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void testStatusServiceImpl_StatusChanging_UPDATE_ONGOING_2_UPDATE_FINISHED() throws Exception {
        checkStatusChanging(UPDATE_STATUS.UPDATE_ONGOING, UPDATE_STATUS.UPDATE_FINISHED);
    }

    @Test
    public void testStatusServiceImpl_StatusChanging_UPDATE_ONGOING_2_UPDATE_FINISHED_AB_SYNC_NOT_FINISHED() throws Exception {
        checkStatusChangingSync(UPDATE_STATUS.UPDATE_ONGOING, UPDATE_STATUS.UPDATE_FINISHED, true);
    }

    @Test
    public void testStatusServiceImpl_StatusChanging_UPDATE_ONGOING_2_UPDATE_FAILED_DURING_INSTALL() throws Exception {
        checkStatusChanging(UPDATE_STATUS.UPDATE_ONGOING, UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void testStatusServiceImpl_StatusChanging_UPDATE_ONGOING_2_UPDATE_FAILED_CONSISTENCY_CHECK_FAILED() throws Exception {
        checkStatusChanging(UPDATE_STATUS.UPDATE_ONGOING, UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED);
    }
}
