/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({IExternalInputKeyService.Stub.class})
public class ExternalInputKeyManagerTest {

    @Mock private IExternalInputKeyService mIExternalInputKeyService;

    @Mock private IExternalInputKeyServiceListener mListener;

    @Mock private IBinder mBinderMock;

    private static final KeyPriorityPair TEST_KEY =
            new KeyPriorityPair(EKey.BROWSE_ENTER, EKeyPriority.PRIORITY_FOREGROUND);
    private static final int TEST_RESULT = 0;
    private static final int[] TEST_KEY_ARRAY = {1, 2, 3, 4, 5};
    private final List<Integer> TEST_KEY_LIST = Arrays.asList(1, 2, 3, 4, 5);

    @Before
    public void setup() throws NoSuchFieldException, IllegalAccessException {
        mockStatic(IExternalInputKeyService.Stub.class);

        Field instance = ExternalInputKeyManager.class.getDeclaredField("sService");
        instance.setAccessible(true);
        instance.set(ExternalInputKeyManager.class, mIExternalInputKeyService);
        suppress(everythingDeclaredIn(MLog.class));

        // Initialize EXTERNALINPUTKEY_SERVICE_FUNCTION_ID in MLog class with dummy value in order
        // to avoid NPE
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_MANAGER_FUNCTION_ID", 0);
    }

    @Test
    public void testSetBinder() {
        when(IExternalInputKeyService.Stub.asInterface(mBinderMock))
                .thenReturn(mIExternalInputKeyService);
        ExternalInputKeyManager.setBinder(mBinderMock);
    }

    @Test(expected = IllegalStateException.class)
    public void testSetBinderIllegalStateException() {
        when(IExternalInputKeyService.Stub.asInterface(mBinderMock)).thenReturn(null);
        ExternalInputKeyManager.setBinder(mBinderMock);
    }

    @Test
    public void testSubscribeMonitorAllKeys() throws RemoteException {
        when(mIExternalInputKeyService.subscribeMonitorAllKeys(mListener)).thenReturn(TEST_RESULT);

        int result = ExternalInputKeyManager.getInstance().subscribeMonitorAllKeys(mListener);

        verify(mIExternalInputKeyService).subscribeMonitorAllKeys(mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeMonitorAllKeysWithServiceThrowingException() throws RemoteException {
        when(mIExternalInputKeyService.subscribeMonitorAllKeys(mListener))
                .thenThrow(new RemoteException());

        final int result = ExternalInputKeyManager.getInstance().subscribeMonitorAllKeys(mListener);

        assertEquals(result, Error.ERR_FAILED);
    }

    @Test
    public void testSubscribeKeyPress() throws RemoteException {
        when(mIExternalInputKeyService.subscribeKeyPress(TEST_KEY, mListener))
                .thenReturn(TEST_RESULT);

        int result = ExternalInputKeyManager.getInstance().subscribeKeyPress(TEST_KEY, mListener);

        verify(mIExternalInputKeyService).subscribeKeyPress(TEST_KEY, mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeKeyShortPress() throws RemoteException {
        when(mIExternalInputKeyService.subscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener))
                .thenReturn(TEST_RESULT);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);

        verify(mIExternalInputKeyService).subscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeKeyShortPressWithServiceThrowingException() throws RemoteException {
        when(mIExternalInputKeyService.subscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener))
                .thenThrow(new RemoteException());

        final int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);

        assertEquals(result, Error.ERR_FAILED);
    }

    @Test
    public void testSubscribeMonitorKey() throws RemoteException {
        when(mIExternalInputKeyService.subscribeMonitorKey(TEST_KEY.getKeyCode(), mListener))
                .thenReturn(TEST_RESULT);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);

        verify(mIExternalInputKeyService).subscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeMonitorKeyWithServiceThrowingException() throws RemoteException {
        when(mIExternalInputKeyService.subscribeMonitorKey(TEST_KEY.getKeyCode(), mListener))
                .thenThrow(new RemoteException());

        final int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);

        assertEquals(result, Error.ERR_FAILED);
    }

    @Test
    public void testSubscribeKeyPressRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .subscribeKeyPress(TEST_KEY, mListener);

        int result = ExternalInputKeyManager.getInstance().subscribeKeyPress(TEST_KEY, mListener);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testSubscribeKeyLongPress() throws RemoteException {
        when(mIExternalInputKeyService.subscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener))
                .thenReturn(TEST_RESULT);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
        verify(mIExternalInputKeyService).subscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeKeyLongPressRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .subscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testSubscribeKeyList() throws RemoteException {
        when(mIExternalInputKeyService.subscribeKeyList(
                        Collections.singletonList(TEST_KEY), mListener))
                .thenReturn(TEST_RESULT);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyList(Collections.singletonList(TEST_KEY), mListener);
        verify(mIExternalInputKeyService)
                .subscribeKeyList(Collections.singletonList(TEST_KEY), mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeKeyListRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .subscribeKeyList(Collections.singletonList(TEST_KEY), mListener);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeKeyList(Collections.singletonList(TEST_KEY), mListener);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testSubscribeMonitorKeyList() throws RemoteException {
        when(mIExternalInputKeyService.subscribeMonitorKeyList(TEST_KEY_ARRAY, mListener))
                .thenReturn(TEST_RESULT);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeMonitorKeyList(TEST_KEY_LIST, mListener);
        verify(mIExternalInputKeyService).subscribeMonitorKeyList(TEST_KEY_ARRAY, mListener);
        assertEquals(result, TEST_RESULT);
    }

    @Test
    public void testSubscribeMonitorKeyListRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .subscribeMonitorKeyList(TEST_KEY_ARRAY, mListener);

        int result =
                ExternalInputKeyManager.getInstance()
                        .subscribeMonitorKeyList(TEST_KEY_LIST, mListener);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testUnsubscribeMonitorAllKeys() throws RemoteException {
        ExternalInputKeyManager.getInstance().unsubscribeMonitorAllKeys(mListener);
        verify(mIExternalInputKeyService).unsubscribeMonitorAllKeys(mListener);
    }

    @Test
    public void testUnsubscribeMonitorAllKeysRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeMonitorAllKeys(mListener);
        ExternalInputKeyManager.getInstance().unsubscribeMonitorAllKeys(mListener);
    }

    @Test
    public void testUnsubscribeKeyPress() throws RemoteException {
        ExternalInputKeyManager.getInstance().unsubscribeKeyPress(TEST_KEY.getKeyCode(), mListener);
        verify(mIExternalInputKeyService).unsubscribeKeyPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeKeyShortPress() throws RemoteException {
        ExternalInputKeyManager.getInstance()
                .unsubscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);
        verify(mIExternalInputKeyService)
                .unsubscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeKeyShortPressWithServiceThrowingException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);

        ExternalInputKeyManager.getInstance()
                .unsubscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);

        verify(mIExternalInputKeyService)
                .unsubscribeKeyShortPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeMonitorKey() throws RemoteException {
        ExternalInputKeyManager.getInstance()
                .unsubscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);
        verify(mIExternalInputKeyService).unsubscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeMonitorKeyWithServiceThrowingException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);

        ExternalInputKeyManager.getInstance()
                .unsubscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);

        verify(mIExternalInputKeyService).unsubscribeMonitorKey(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeKeyPressRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeKeyPress(TEST_KEY.getKeyCode(), mListener);
        ExternalInputKeyManager.getInstance().unsubscribeKeyPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeKeyLongPress() throws RemoteException {
        ExternalInputKeyManager.getInstance()
                .unsubscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
        verify(mIExternalInputKeyService).unsubscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeKeyLongPressRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
        ExternalInputKeyManager.getInstance()
                .unsubscribeKeyLongPress(TEST_KEY.getKeyCode(), mListener);
    }

    @Test
    public void testUnsubscribeAllKeys() throws RemoteException {
        ExternalInputKeyManager.getInstance().unsubscribeAllKeys();
        verify(mIExternalInputKeyService).unsubscribeAllKeys();
    }

    @Test
    public void testUnsubscribeAllKeysRemoteException() throws RemoteException {
        doThrow(new RemoteException()).when(mIExternalInputKeyService).unsubscribeAllKeys();
        ExternalInputKeyManager.getInstance().unsubscribeAllKeys();
    }

    @Test
    public void testResumeKeyEventsNotification() {
        int result =
                ExternalInputKeyManager.getInstance()
                        .resumeKeyEventsNotification(TEST_KEY.getKeyCode());
        assertEquals(TEST_RESULT, result);
    }

    @Test
    public void testResumeKeyEventsNotificationException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .resumeKeyEventsNotification(TEST_KEY.getKeyCode());
        int result =
                ExternalInputKeyManager.getInstance()
                        .resumeKeyEventsNotification(TEST_KEY.getKeyCode());
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testResumeKeyEventsNotificationList() {
        int result =
                ExternalInputKeyManager.getInstance()
                        .resumeKeyEventsNotificationList(TEST_KEY_LIST);
        assertEquals(TEST_RESULT, result);
    }

    @Test
    public void testResumeKeyEventsNotificationListException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .resumeKeyEventsNotificationList(TEST_KEY_ARRAY);
        int result =
                ExternalInputKeyManager.getInstance()
                        .resumeKeyEventsNotificationList(TEST_KEY_LIST);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testSuspendKeyEventsNotification() {
        int result =
                ExternalInputKeyManager.getInstance()
                        .suspendKeyEventsNotification(TEST_KEY.getKeyCode());
        assertEquals(TEST_RESULT, result);
    }

    @Test
    public void testSuspendKeyEventsNotificationException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .suspendKeyEventsNotification(TEST_KEY.getKeyCode());
        int result =
                ExternalInputKeyManager.getInstance()
                        .suspendKeyEventsNotification(TEST_KEY.getKeyCode());
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testSuspendKeyEventsNotificationList() {
        int result =
                ExternalInputKeyManager.getInstance()
                        .suspendKeyEventsNotificationList(TEST_KEY_LIST);
        assertEquals(TEST_RESULT, result);
    }

    @Test
    public void testSuspendKeyEventsNotificationListException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .suspendKeyEventsNotificationList(TEST_KEY_ARRAY);
        int result =
                ExternalInputKeyManager.getInstance()
                        .suspendKeyEventsNotificationList(TEST_KEY_LIST);
        assertEquals(ERR_FAILED, result);
    }

    @Test
    public void testUnsubscribeMonitorKeyList() throws RemoteException {
        ExternalInputKeyManager.getInstance().unsubscribeMonitorKeyList(TEST_KEY_LIST, mListener);
        verify(mIExternalInputKeyService).unsubscribeMonitorKeyList(TEST_KEY_ARRAY, mListener);
    }

    @Test
    public void testUnsubscribeMonitorKeyListRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mIExternalInputKeyService)
                .unsubscribeMonitorKeyList(TEST_KEY_ARRAY, mListener);
        ExternalInputKeyManager.getInstance().unsubscribeMonitorKeyList(TEST_KEY_LIST, mListener);
    }
}
