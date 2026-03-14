/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.LONG_PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.PRESS_EVENT;
import static com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.KeyPressType.RELEASE_EVENT;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.*;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler.IAndroidFwKeySender;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.IAndroidFwKeyConverter;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.keyconverter.ISecondPartyAppKeyConverter;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.externalinputkeyservice.IExternalInputKeyServiceImpl"
})
@PrepareForTest({
    IExternalInputKeyService.Stub.class,
    IExternalInputKeyService.class,
    IExternalInputKeyServiceImpl.class,
    IAndroidFwKeySender.class,
    IAndroidFwKeyConverter.class,
    ISecondPartyAppKeyConverter.class,
    IExternalInputKeyServiceListener.class,
    System.class,
    Context.class,
    Binder.class
})
public class IExternalInputKeyServiceImplTest {

    private interface IRemoteCallbackDied<E extends IExternalInputKeyServiceListener> {
        public void remoteCallbackDied(E callback, Object cookie);
    }

    private final class RemoteCallbackListWithDiedCB<E extends IExternalInputKeyServiceListener>
            extends RemoteCallbackList<E> {
        IRemoteCallbackDied<E> mRemoteCallbackDied;

        public RemoteCallbackListWithDiedCB(IRemoteCallbackDied<E> remoteCallbackDied) {
            mRemoteCallbackDied = remoteCallbackDied;
        }

        @Override
        public void onCallbackDied(E callback, Object cookie) {
            super.onCallbackDied(callback, cookie);
            mRemoteCallbackDied.remoteCallbackDied(callback, cookie);
        }
    }

    private class ListenersMap
            extends HashMap<
                    Integer, RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>> {}

    private static int ANDROID_FW_TEST_KEY = 1;
    private Integer ANDROID_FW_TEST_KEY_CODE = 3;
    private static int SECOND_APP_TEST_KEY = 1;
    private Integer SECOND_APP_TEST_KEY_CODE = 4;
    private static final String TEMPORARY_DISABLE_PERMISSION =
            "com.mitsubishielectric.ahu.efw.externalinputkeyservice.permission.TEMPORARY_DISABLE";
    private static final String MONITOR_KEY_PERMISSION =
            "com.mitsubishielectric.ahu.efw.externalinputkeyservice.permission.MONITOR_KEY";

    @Mock private IAndroidFwKeyConverter mAndroidFwKeyConverterMock;

    @Mock private ISecondPartyAppKeyConverter mSecondPartyAppKeyConverterMock;

    @Mock private IAndroidFwKeySender mAndroidFwKeySenderMock;

    @Mock private IBinder mIBinderMock;

    @Mock private KeyPriorityPair mKeyPriorityPairMock;

    @Mock private IExternalInputKeyServiceListener mIExternalInputKeyServiceListenerMock;

    @Mock private Context mContextMock;

    @Mock private Object mLockObjMock;

    @Mock private IExternalInputKeyServiceImpl.ListenersMap mPressMapMock;

    @Mock private IExternalInputKeyServiceImpl.ListenersMap mLongPressMapMock;

    @Mock private IExternalInputKeyServiceImpl.ListenersMap mShortPressMapMock;

    @Mock private IExternalInputKeyServiceImpl.ListenersMap mMonitorPressMapMock;

    private List<Integer> mAllKeyList =
            Arrays.asList(
                    EKey.BROWSE_ENTER,
                    EKey.SCREEN_OFF,
                    EKey.TUNE_SCROLL,
                    EKey.SEEK_UP,
                    EKey.SEEK_DOWN,
                    EKey.PHONE_ANSWER,
                    EKey.PHONE_HANGUP,
                    EKey.MODE_ADVANCE,
                    EKey.VOICE_RECOGNITION,
                    EKey.PRESET,
                    EKey.RIGHT,
                    EKey.LEFT,
                    EKey.OK,
                    EKey.PHONE,
                    EKey.BACK,
                    EKey.POWER,
                    EKey.MUTE,
                    EKey.VOLUME,
                    EKey.STEERING_WHEEL_VOLUME_UP,
                    EKey.STEERING_WHEEL_VOLUME_DOWN,
                    EKey.STEERING_WHEEL_MUTE,
                    EKey.UP,
                    EKey.DOWN);

    private List<Integer> mMonitorKeyList =
            Arrays.asList(
                    EKey.POWER,
                    EKey.MUTE,
                    EKey.VOLUME,
                    EKey.STEERING_WHEEL_VOLUME_UP,
                    EKey.STEERING_WHEEL_VOLUME_DOWN,
                    EKey.STEERING_WHEEL_MUTE,
                    EKey.UP,
                    EKey.DOWN);

    private IExternalInputKeyServiceImpl.ListenerContext mListenerContextSpy1;
    private IExternalInputKeyServiceImpl.ListenerContext mListenerContextSpy2;
    private IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<
                    IExternalInputKeyServiceListener>
            mRemoteCallbackListWithDiedCBSpy;
    private IExternalInputKeyServiceImpl.IRemoteCallbackDied<IExternalInputKeyServiceListener>
            mRemoteCallbackDiedSpy;
    private IExternalInputKeyServiceImpl.IRemoteCallbackDied<IExternalInputKeyServiceListener>
            mRemoteCallbackDiedSpy2;

    @Mock
    private IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<
                    IExternalInputKeyServiceListener>
            mRemoteCallbackListWithDiedCBMock;

    private IExternalInputKeyServiceImpl mIExternalInputKeyServiceImpl;

    private IExternalInputKeyServiceImpl mIExternalInputKeyServiceImplSpy;
    private IExternalInputKeyServiceImpl.ListenerContext mListenerContext;

    @Before
    public void initializeTest() throws Exception {
        PowerMockito.mockStatic(Binder.class);
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        MemberModifier.suppress(everythingDeclaredIn(MLog.class));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "isProviderExistsNative"));
        MemberModifier.suppress(method(IExternalInputKeyServiceImpl.class, "addProviderNative"));
        MemberModifier.suppress(method(IExternalInputKeyServiceImpl.class, "removeProviderNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeMonitorAllKeysNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeKeyPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeKeyShortPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeKeyLongPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeMonitorKeyNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeKeyListNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "subscribeMonitorKeyListNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeMonitorAllKeysNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeKeyPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeKeyLongPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeKeyShortPressNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeMonitorKeyNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeAllKeysNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "unsubscribeMonitorKeyListNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "resumeKeyEventsNotificationNative"));
        MemberModifier.suppress(
                method(
                        IExternalInputKeyServiceImpl.class,
                        "resumeKeyEventsNotificationListNative"));
        MemberModifier.suppress(
                method(IExternalInputKeyServiceImpl.class, "suspendKeyEventsNotificationNative"));
        MemberModifier.suppress(
                method(
                        IExternalInputKeyServiceImpl.class,
                        "suspendKeyEventsNotificationListNative"));
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_SERVICE_FUNCTION_ID", 1);

        mIExternalInputKeyServiceImpl =
                new IExternalInputKeyServiceImpl(mContextMock, mAllKeyList, mMonitorKeyList);

        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl,
                "mAndroidFwKeyConverter",
                mAndroidFwKeyConverterMock);

        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl,
                "mSecondPartyAppKeyConverter",
                mSecondPartyAppKeyConverterMock);
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mPressMap", mPressMapMock);
        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl, "mLongPressMap", mLongPressMapMock);
        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl, "mShortPressMap", mShortPressMapMock);
        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl, "mMonitorPressMap", mMonitorPressMapMock);
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mLockObj", mLockObjMock);
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mContext", mContextMock);
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mAllKeyList", mAllKeyList);
        Whitebox.setInternalState(
                mIExternalInputKeyServiceImpl, "mMonitorKeyList", mMonitorKeyList);

        mIExternalInputKeyServiceImplSpy = spy(mIExternalInputKeyServiceImpl);

        when(mContextMock.checkPermission(eq(TEMPORARY_DISABLE_PERMISSION), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);

        mListenerContextSpy1 = spy(new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 64, 1));
        mListenerContextSpy2 = spy(new IExternalInputKeyServiceImpl.ListenerContext(20, 1, 64, 2));

        when(mContextMock.checkPermission(eq(MONITOR_KEY_PERMISSION), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        mRemoteCallbackDiedSpy = spy(mIExternalInputKeyServiceImpl.new RemoteCallbackDied());
        mRemoteCallbackDiedSpy2 = spy(mIExternalInputKeyServiceImplSpy.new RemoteCallbackDied());
        mRemoteCallbackListWithDiedCBSpy =
                spy(
                        new IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<>(
                                mRemoteCallbackDiedSpy));
    }

    @Test
    public void onCallbackDied() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mRemoteCallbackListWithDiedCBSpy.onCallbackDied(
                mIExternalInputKeyServiceListenerMock, mListenerContextSpy1);

        verify(mRemoteCallbackDiedSpy)
                .remoteCallbackDied(
                        any(IExternalInputKeyServiceListener.class),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void remoteCallbackDied() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mRemoteCallbackDiedSpy.remoteCallbackDied(
                mIExternalInputKeyServiceListenerMock, mListenerContextSpy1);
    }

    @Test
    public void remoteCallbackDiedNativeProviderExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mRemoteCallbackDiedSpy2.remoteCallbackDied(
                mIExternalInputKeyServiceListenerMock, mListenerContextSpy1);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce()).removeProviderNative(anyInt());
    }

    @Test
    public void onAndroidFwKeyPressCBKeyCodeIsNull() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY)).thenReturn(null);

        mIExternalInputKeyServiceImpl.onAndroidFwKeyPressCB(ANDROID_FW_TEST_KEY, RELEASE_EVENT);
        verifyNoInteractions(mAndroidFwKeySenderMock);
    }

    @Test
    public void onAndroidFwKeyPressCBValueIsRELEASE_EVENT() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY))
                .thenReturn(ANDROID_FW_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyRelease(ANDROID_FW_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onAndroidFwKeyPressCB(ANDROID_FW_TEST_KEY, RELEASE_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyRelease(ANDROID_FW_TEST_KEY_CODE);
    }

    @Test
    public void onAndroidFwKeyPressCBValueIsPRESS_EVENT() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY))
                .thenReturn(ANDROID_FW_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyPress(ANDROID_FW_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onAndroidFwKeyPressCB(ANDROID_FW_TEST_KEY, PRESS_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyPress(ANDROID_FW_TEST_KEY_CODE);
    }

    @Test
    public void onAndroidFwKeyPressCBValueIsLONG_PRESS_EVENT() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY))
                .thenReturn(ANDROID_FW_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyLongPress(ANDROID_FW_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onAndroidFwKeyPressCB(ANDROID_FW_TEST_KEY, LONG_PRESS_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyLongPress(ANDROID_FW_TEST_KEY_CODE);
    }

    @Test
    public void onAndroidFwKeyPressCBDifferentValue() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY))
                .thenReturn(ANDROID_FW_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.onAndroidFwKeyPressCB(ANDROID_FW_TEST_KEY, 2);
        verifyNoInteractions(mAndroidFwKeySenderMock);
    }

    @Test
    public void onSecondPartyAppKeyPressCBKeyCodeIsNull() {
        when(mSecondPartyAppKeyConverterMock.toAndroidKeyCode(SECOND_APP_TEST_KEY))
                .thenReturn(null);

        mIExternalInputKeyServiceImpl.onSecondPartyAppKeyPressCB(
                SECOND_APP_TEST_KEY, RELEASE_EVENT);
        verifyNoInteractions(mAndroidFwKeySenderMock);
    }

    @Test
    public void onSecondPartyAppKeyPressCBValueIsRELEASE_EVENT() {
        when(mSecondPartyAppKeyConverterMock.toAndroidKeyCode(SECOND_APP_TEST_KEY))
                .thenReturn(SECOND_APP_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyRelease(SECOND_APP_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onSecondPartyAppKeyPressCB(
                SECOND_APP_TEST_KEY, RELEASE_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyRelease(SECOND_APP_TEST_KEY_CODE);
    }

    @Test
    public void onSecondPartyAppKeyPressCBValueIsPRESS_EVENT() {
        when(mSecondPartyAppKeyConverterMock.toAndroidKeyCode(SECOND_APP_TEST_KEY))
                .thenReturn(SECOND_APP_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyPress(SECOND_APP_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onSecondPartyAppKeyPressCB(SECOND_APP_TEST_KEY, PRESS_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyPress(SECOND_APP_TEST_KEY_CODE);
    }

    @Test
    public void onSecondPartyAppKeyPressCBValueIsLONG_PRESS_EVENT() {
        when(mSecondPartyAppKeyConverterMock.toAndroidKeyCode(SECOND_APP_TEST_KEY))
                .thenReturn(SECOND_APP_TEST_KEY_CODE);
        doNothing().when(mAndroidFwKeySenderMock).sendKeyLongPress(SECOND_APP_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.setAndroidFwKeySender(mAndroidFwKeySenderMock);
        mIExternalInputKeyServiceImpl.onSecondPartyAppKeyPressCB(
                SECOND_APP_TEST_KEY, LONG_PRESS_EVENT);

        verify(mAndroidFwKeySenderMock).sendKeyLongPress(SECOND_APP_TEST_KEY_CODE);
    }

    @Test
    public void onSecondPartyAppKeyPressCBDifferentValue() {
        when(mAndroidFwKeyConverterMock.toAndroidKeyCode(ANDROID_FW_TEST_KEY))
                .thenReturn(ANDROID_FW_TEST_KEY_CODE);

        mIExternalInputKeyServiceImpl.onSecondPartyAppKeyPressCB(ANDROID_FW_TEST_KEY, 8);
        verifyNoInteractions(mAndroidFwKeySenderMock);
    }

    @Test
    public void subscribeKeyShortPressKeyIsNotValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyShortPress(
                        -1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyShortPressIsMonitorKey() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyShortPress(
                        15, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyShortPressERR_FAILED() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIExternalInputKeyServiceImplSpy.subscribeKeyShortPressNative(
                        anyInt(), anyInt(), anyInt()))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyShortPress(
                        1, mIExternalInputKeyServiceListenerMock));

        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeKeyShortPressNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void subscribeKeyShortPressIsValidNativeProviderExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyShortPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPress() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyLongPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPressNativeProviderExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyLongPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyShortPress() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyShortPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeMonitorKeyIsNotValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        -1, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorKeyNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void subscribeMonitorKeyListenerIsNull() {
        final int key = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS, mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(key, null));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mRemoteCallbackListWithDiedCBMock)
                .register(eq(null), any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyNative(mListenerContextSpy1.pid, key, 0);
    }

    @Test
    public void subscribeMonitorKeyERR_FAILED() {
        final int key = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyNative(
                        anyInt(), eq(key), anyInt()))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .subscribeMonitorKeyNative(eq(mListenerContextSpy1.pid), eq(key), anyInt());
    }

    @Test
    public void subscribeMonitorKeysIsValidNativeProviderExists() {
        final int key = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyNative(mListenerContextSpy1.pid, key, 0);
        verify(mRemoteCallbackListWithDiedCBMock)
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyPermissionDenied() {
        final int key = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeMonitorKey(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorKeyNative(mListenerContextSpy1.pid, key, 0);
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyDoubleSubscription() {
        final int key = 1;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);

        when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorKeyNative(
                        mListenerContextSpy1.pid, key, mListenerContextSpy1.listenerId);
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyDoubleSubscriptionDifferentPid() {
        final int key = 1;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy2.listenerId);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);
        when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyNative(
                        mListenerContextSpy1.pid, key, mListenerContextSpy2.listenerId))
                .thenReturn(Error.ERR_SUCCESS);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyNative(
                        mListenerContextSpy1.pid, key, mListenerContextSpy2.listenerId);
        verify(mRemoteCallbackListWithDiedCBMock)
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeKeyLongPressKeyIsNotValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyLongPress(
                        256, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPressIsMonitorKey() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyLongPress(
                        15, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPressERR_FAILED() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIExternalInputKeyServiceImplSpy.subscribeKeyLongPressNative(
                        anyInt(), anyInt(), anyInt()))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyLongPress(
                        1, mIExternalInputKeyServiceListenerMock));
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeKeyLongPressNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void subscribeMonitorAllKeysPermissionDenied() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorAllKeysIsValidNativeProviderExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeysNative(
                        eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(Error.ERR_SUCCESS);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));

        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());

        for (int key : mAllKeyList) {
            verify(mMonitorPressMapMock, times(2)).get(key); // find listener and addListenerToMap
        }
        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorAllKeysIsValidNativeProviderNotExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeysNative(
                        eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(Error.ERR_SUCCESS);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));

        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());

        for (int key : mAllKeyList) {
            verify(mMonitorPressMapMock, times(2)).get(key); // find listener and addListenerToMap
        }
        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorAllKeysERR_FAILED() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeysNative(
                        eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorAllKeysDoubleSubscription() {
        final int doubleKey = 10; // random key for double subscription
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeysNative(
                        eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(Error.ERR_SUCCESS);

        // already subscribed for key [10]
        when(mMonitorPressMapMock.get(doubleKey)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        // default behavior for all other keys
        for (int key : mAllKeyList) {
            if (key != doubleKey) {
                when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
            }
        }
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());
        for (int key : mAllKeyList) {
            if (key == doubleKey) {
                verify(mMonitorPressMapMock, times(1)).get(key); // only find listener
            } else {
                verify(mMonitorPressMapMock, times(2))
                        .get(key); // find listener and addListenerToMap
            }
        }

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size() - 1))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(remoteCallbackListWithDiedCBMock).getRegisteredCallbackCount();
        verify(remoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test // to cover branch with requested same listener Id from different pid (null listener for
    // exmpl)
    public void subscribeMonitorAllKeysDoubleSubscriptionDifferentPid() {
        final int doubleKey = 10; // random key for double subscription
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy2.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeysNative(
                        eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(Error.ERR_SUCCESS);

        // already subscribed for key [10]
        when(mMonitorPressMapMock.get(doubleKey)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        // default behavior for all other keys
        for (int key : mAllKeyList) {
            if (key != doubleKey) {
                when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
            }
        }
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorAllKeysNative(eq(mListenerContextSpy1.pid), anyInt());
        for (int key : mAllKeyList) {
            if (key == doubleKey) {
                verify(mMonitorPressMapMock, times(2)).get(key); // only find listener
            } else {
                verify(mMonitorPressMapMock, times(2))
                        .get(key); // find listener and addListenerToMap
            }
        }

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size() - 1))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(remoteCallbackListWithDiedCBMock).getRegisteredCallbackCount();
        verify(remoteCallbackListWithDiedCBMock)
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeKeyPressKeyAndPrioArentValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(256);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(256);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressKeyIsValidPrioIsNotValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(1);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(-1);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressIsMonitorKey() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(15);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(32);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressKeyIsNotValidPrioIsValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(-1);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(64);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressERR_FAILED() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(1);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(64);
        when(mIExternalInputKeyServiceImplSpy.subscribeKeyPressNative(
                        anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(Error.ERR_FAILED);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressERR_SUCCESS() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(255);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mPressMapMock, atLeastOnce()).containsKey(anyInt());
        verify(mPressMapMock, atLeastOnce())
                .put(
                        anyInt(),
                        any(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class));
    }

    @Test
    public void subscribeKeyPressNativeProviderExists() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(255);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListKeysAndPriosAreNotValid() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(-1, 256);
        KeyPriorityPair pair2 = new KeyPriorityPair(256, -1);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListKeysAreValidPriosAreNotValid() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, -1);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 256);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListKeysAreNotValidPriosAreValid() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(-1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(256, 64);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListKeysAndPriosAreValid() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 64);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListNativeProviderExists() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 64);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListERR_FAILED() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 64);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mIExternalInputKeyServiceImplSpy.subscribeKeyListNative(
                        anyInt(), any(int[].class), any(int[].class), anyInt()))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListNativeProviderDoesNotExist() {
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 64);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);

        mIExternalInputKeyServiceImplSpy.subscribeKeyList(
                keyPriorityPairs, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy).addProviderNative(anyInt());
    }

    @Test
    public void subscribeMonitorKeyListPermissionDenied() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);
        final int[] keys = {1, 3, 5};

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorKeyListNative(eq(mListenerContextSpy1.pid), eq(keys), anyInt());
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListKeyIsNotValid() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        final int[] keys = {-1, 3, 5};

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .subscribeMonitorKeyListNative(eq(mListenerContextSpy1.pid), eq(keys), anyInt());
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListNativeProviderExists() {
        final int[] keys = {1, 3, 5};

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId))
                .thenReturn(Error.ERR_SUCCESS);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyListNative(eq(mListenerContextSpy1.pid), eq(keys), anyInt());
        for (int key : keys) {
            verify(mMonitorPressMapMock, times(2)).get(key); // find listener and addListenerToMap
        }
        verify(mRemoteCallbackListWithDiedCBMock, times(keys.length))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListNativeProviderNotExists() {
        final int[] keys = {1, 3, 5};

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(false);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId))
                .thenReturn(Error.ERR_SUCCESS);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).isProviderExistsNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy).addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyListNative(eq(mListenerContextSpy1.pid), eq(keys), anyInt());
        for (int key : keys) {
            verify(mMonitorPressMapMock, times(2)).get(key); // find listener and addListenerToMap
        }
        verify(mRemoteCallbackListWithDiedCBMock, times(keys.length))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListERR_FAILED() {
        final int[] keys = {1, 3, 5};
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId))
                .thenReturn(Error.ERR_FAILED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId);
        verify(mMonitorPressMapMock, never()).get(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListDoubleSubscription() {
        final int doubleKey = 10; // random key for double subscription
        final int[] keys = {1, 3, 5, 10};
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId))
                .thenReturn(Error.ERR_SUCCESS);

        // already subscribed for key [10]
        when(mMonitorPressMapMock.get(doubleKey)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        // default behavior for all other keys
        for (int key : keys) {
            if (key != doubleKey) {
                when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
            }
        }
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy1.listenerId);
        for (int key : keys) {
            if (key == doubleKey) {
                verify(mMonitorPressMapMock, times(1)).get(key); // only find listener
            } else {
                verify(mMonitorPressMapMock, times(2))
                        .get(key); // find listener and addListenerToMap
            }
        }

        verify(mRemoteCallbackListWithDiedCBMock, times(keys.length - 1))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(remoteCallbackListWithDiedCBMock).getRegisteredCallbackCount();
        verify(remoteCallbackListWithDiedCBMock, never())
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void subscribeMonitorKeyListDoubleSubscriptionDifferentPid() {
        final int doubleKey = 10; // random key for double subscription
        final int[] keys = {1, 3, 5, 10};
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy2.listenerId);
        when(mContextMock.checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy2.listenerId))
                .thenReturn(Error.ERR_SUCCESS);

        // already subscribed for key [10]
        when(mMonitorPressMapMock.get(doubleKey)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(remoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        // default behavior for all other keys
        for (int key : keys) {
            if (key != doubleKey) {
                when(mMonitorPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
            }
        }
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
        verify(mContextMock)
                .checkPermission(
                        eq(MONITOR_KEY_PERMISSION), eq(mListenerContextSpy1.pid), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never())
                .addProviderNative(mListenerContextSpy1.pid);
        verify(mIExternalInputKeyServiceImplSpy)
                .subscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keys, mListenerContextSpy2.listenerId);
        for (int key : keys) {
            if (key == doubleKey) {
                verify(mMonitorPressMapMock, times(2)).get(key); // only find listener
            } else {
                verify(mMonitorPressMapMock, times(2))
                        .get(key); // find listener and addListenerToMap
            }
        }

        verify(mRemoteCallbackListWithDiedCBMock, times(keys.length - 1))
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
        verify(remoteCallbackListWithDiedCBMock).getRegisteredCallbackCount();
        verify(remoteCallbackListWithDiedCBMock)
                .register(
                        eq(mIExternalInputKeyServiceListenerMock),
                        any(IExternalInputKeyServiceImpl.ListenerContext.class));
    }

    @Test
    public void unsubscribeMonitorAllKeysFailed() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();
        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorAllKeys(
                mIExternalInputKeyServiceListenerMock);

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .unregister(mIExternalInputKeyServiceListenerMock);
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorAllKeysNative(
                        mListenerContextSpy1.pid, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy, times(0))
                .removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorAllKeysUnregisterAndNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();
        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorAllKeys(
                mIExternalInputKeyServiceListenerMock);

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .unregister(mIExternalInputKeyServiceListenerMock);
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorAllKeysNative(
                        mListenerContextSpy1.pid, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy, times(0))
                .removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorAllKeysRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();
        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorAllKeys(
                mIExternalInputKeyServiceListenerMock);

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .unregister(mIExternalInputKeyServiceListenerMock);
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorAllKeysNative(
                        mListenerContextSpy1.pid, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorAllKeysRemoveProviderException() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();
        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(0);
        doThrow(new RuntimeException("Error"))
                .when(mIExternalInputKeyServiceImplSpy)
                .removeProviderNative(anyInt());

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorAllKeys(
                mIExternalInputKeyServiceListenerMock);

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .unregister(mIExternalInputKeyServiceListenerMock);
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorAllKeysNative(
                        mListenerContextSpy1.pid, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorAllKeysProviderDoesNotExist() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();
        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorAllKeys(
                mIExternalInputKeyServiceListenerMock);

        verify(mRemoteCallbackListWithDiedCBMock, times(mAllKeyList.size()))
                .unregister(mIExternalInputKeyServiceListenerMock);
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorAllKeysNative(
                        mListenerContextSpy1.pid, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy, times(0))
                .removeProviderNative(mListenerContextSpy1.pid);
    }

    public void unsubscribeAllKeysDoNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap keyPressListeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        keyPressListeners.put(1, mRemoteCallbackListWithDiedCBMock);

        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mPressMapMock.entrySet()).thenReturn(keyPressListeners.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeAllKeys();

        verify(mIExternalInputKeyServiceImplSpy).unsubscribeAllKeysNative(anyInt());
        verify(mIExternalInputKeyServiceImplSpy, times(0)).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeAllKeysAndRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1, 0);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeAllKeys();

        verify(mIExternalInputKeyServiceImplSpy).unsubscribeAllKeysNative(anyInt());
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeAllKeysRemoveProviderException() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1, 0);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        doThrow(new RuntimeException("Error"))
                .when(mIExternalInputKeyServiceImplSpy)
                .removeProviderNative(anyInt());

        mIExternalInputKeyServiceImplSpy.unsubscribeAllKeys();

        verify(mIExternalInputKeyServiceImplSpy).unsubscribeAllKeysNative(anyInt());
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeAllKeysProviderDoesNotExist() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1, 0);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeAllKeys();

        verify(mIExternalInputKeyServiceImplSpy).unsubscribeAllKeysNative(anyInt());
        verify(mIExternalInputKeyServiceImplSpy, times(0)).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeAllKeysListenerNotSubscribed() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy2);

        mIExternalInputKeyServiceImplSpy.unsubscribeAllKeys();

        verify(mIExternalInputKeyServiceImplSpy).unsubscribeAllKeysNative(anyInt());
    }

    @Test
    public void onKeyCB() {
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, 32);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBWithException() throws RemoteException {
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        doThrow(new RemoteException())
                .when(mIExternalInputKeyServiceListenerMock)
                .onKeyCB(anyInt(), anyInt(), anyInt());

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, 32);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBValueIsRELEASE_EVENT() {
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, RELEASE_EVENT);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBValueIsPRESS_EVENT() {
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, PRESS_EVENT);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBPendingUnregisterOnKeyReleaseValueIsRELEASE_EVENT() {
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, RELEASE_EVENT);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyLongPressCB() {
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyLongPressCB(10, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mLongPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyLongPressCBWithException() throws RemoteException {
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        doThrow(new RemoteException())
                .when(mIExternalInputKeyServiceListenerMock)
                .onKeyLongPressCB(anyInt());

        mIExternalInputKeyServiceImpl.onKeyLongPressCB(10, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mLongPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyShortPressCB() {
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        mIExternalInputKeyServiceImpl.onKeyShortPressCB(10, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mShortPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyShortPressCBWithException() throws RemoteException {
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);

        doThrow(new RemoteException())
                .when(mIExternalInputKeyServiceListenerMock)
                .onKeyShortPressCB(anyInt());

        mIExternalInputKeyServiceImpl.onKeyShortPressCB(10, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mShortPressMapMock).get(anyInt());
    }

    @Test
    public void resumeKeyEventsNotificationKeyIsNotValid() {
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.resumeKeyEventsNotification(-1));
    }

    @Test
    public void resumeKeyEventsNotificatioIsMonitorKey() {
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.resumeKeyEventsNotification(15));
    }

    @Test
    public void resumeKeyEventsNotificationPermissionDenied() {
        when(mContextMock.checkPermission(anyString(), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.resumeKeyEventsNotification(-1));
    }

    @Test
    public void resumeKeyEventsNotificationKeyIsValid() {
        assertEquals(
                Error.ERR_SUCCESS, mIExternalInputKeyServiceImpl.resumeKeyEventsNotification(1));
    }

    @Test
    public void resumeKeyEventsNotificationERR_FAILED() {
        when(mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotificationNative(anyInt(), anyInt()))
                .thenReturn(Error.ERR_FAILED);
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotification(1));
        assertFalse(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt()));
    }

    @Test
    public void resumeKeyEventsNotificationProviderExistsNative() {
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        assertEquals(
                Error.ERR_SUCCESS, mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotification(1));
        assertTrue(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt()));
    }

    @Test
    public void resumeKeyListKeysAreNotValid() {
        final int[] keys = {-1, 256, 257};
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.resumeKeyEventsNotificationList(keys));
    }

    @Test
    public void resumeKeyListKeysPermissionDenied() {
        final int[] keys = {-1, 256, 257};
        when(mContextMock.checkPermission(anyString(), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.resumeKeyEventsNotificationList(keys));
    }

    @Test
    public void resumeKeyListKeysAreValid() {
        final int[] keys = {1, 2, 3};
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.resumeKeyEventsNotificationList(keys));
    }

    @Test
    public void resumeKeyListERR_FAILED() {
        final int[] keys = {1, 2, 3};
        when(mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotificationListNative(
                        anyInt(), any(int[].class)))
                .thenReturn(Error.ERR_FAILED);
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotificationList(keys));
    }

    @Test
    public void resumeKeyListProviderExistsNative() {
        final int[] keys = {1, 2, 3};
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.resumeKeyEventsNotificationList(keys));
        assertTrue(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt()));
    }

    @Test
    public void suspendKeyEventsNotificationKeyIsNotValid() {
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.suspendKeyEventsNotification(256));
    }

    @Test
    public void suspendKeyEventsNotificationIsMonitorKey() {
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.suspendKeyEventsNotification(15));
    }

    @Test
    public void suspendKeyEventsNotificationKeyIsValid() {
        assertEquals(
                Error.ERR_SUCCESS, mIExternalInputKeyServiceImpl.suspendKeyEventsNotification(1));
    }

    @Test
    public void suspendKeyEventsNotificationPermissionDenied() {
        when(mContextMock.checkPermission(anyString(), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImpl.suspendKeyEventsNotification(256));
    }

    @Test
    public void suspendKeyEventsNotificationERR_FAILED() {
        when(mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotificationNative(
                        anyInt(), anyInt()))
                .thenReturn(Error.ERR_FAILED);
        assertEquals(
                Error.ERR_FAILED, mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotification(1));
    }

    @Test
    public void suspendKeyEventsNotificationProviderExistsNative() {
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotification(1));
    }

    @Test
    public void suspendKeyListKeysAreNotValid() {
        final int[] keys = {-1, 256, 257};
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.suspendKeyEventsNotificationList(keys));
    }

    @Test
    public void suspendKeyListKeysAreValid() {
        final int[] keys = {1, 3, 5};
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.suspendKeyEventsNotificationList(keys));
    }

    @Test
    public void suspendKeyEventsNotificationListPermissionDenied() {
        when(mContextMock.checkPermission(anyString(), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);
        final int[] keys = {1, 3, 5};

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImpl.suspendKeyEventsNotificationList(keys));
    }

    @Test
    public void suspendKeyListERR_FAILED() {
        when(mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotificationListNative(
                        anyInt(), any(int[].class)))
                .thenReturn(Error.ERR_FAILED);
        final int[] keys = {1, 3, 5};
        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotificationList(keys));
    }

    @Test
    public void suspendKeyListProviderExistsNative() {
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);
        final int[] keys = {1, 3, 5};
        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.suspendKeyEventsNotificationList(keys));
        assertTrue(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt()));
    }

    @Test
    public void unsubscribeKeyPressFailed() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, never())
                .unsubscribeKeyPressNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void unsubscribeKeyPressProviderDoesNotExist() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyPressAndRemoveProvider() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .unsubscribeKeyPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyPressDoNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);

        when(mPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyLongPressFailed() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyLongPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, never())
                .unsubscribeKeyLongPressNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void unsubscribeKeyLongPressProviderDoesNotExist() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyLongPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .unsubscribeKeyLongPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyLongPressAndRemoveProvider() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyLongPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .unsubscribeKeyLongPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyLongPressDoNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);

        when(mLongPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyLongPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyLongPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyShortPressFailed() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyShortPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, never())
                .unsubscribeKeyShortPressNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void unsubscribeKeyShortPressProviderDoesNotExist() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyShortPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .unsubscribeKeyShortPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyShortPressAndRemoveProvider() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyShortPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, atLeastOnce())
                .unsubscribeKeyShortPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeKeyShortPressDoNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap listeners =
                new IExternalInputKeyServiceImpl.ListenersMap();
        listeners.put(1, mRemoteCallbackListWithDiedCBMock);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);

        when(mShortPressMapMock.entrySet()).thenReturn(listeners.entrySet());
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeKeyShortPress(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyShortPressNative(anyInt(), anyInt(), anyInt());
        verify(mIExternalInputKeyServiceImplSpy, never()).removeProviderNative(anyInt());
    }

    @Test
    public void unsubscribeMonitorKeyFailed() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKey(
                1, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, never())
                .unsubscribeMonitorKeyNative(anyInt(), anyInt(), anyInt());
    }

    @Test
    public void unsubscribeMonitorKeyAndRemoveProvider() {
        final int expectedKey = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.get(expectedKey)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKey(
                expectedKey, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorKeyNative(
                        mListenerContextSpy1.pid, expectedKey, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorKeyAndDoNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();

        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);
        final int expectedKey = 1;
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);

        when(mMonitorPressMapMock.get(expectedKey)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKey(
                expectedKey, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorKeyNative(
                        mListenerContextSpy1.pid, expectedKey, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy, times(0))
                .removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorKeyListFailed() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(false);
        final int[] keyList = {1, 2};

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKeyList(
                keyList, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy, never())
                .unsubscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keyList, mListenerContextSpy1.listenerId);
    }

    @Test
    public void unsubscribeMonitorKeyListAndRemoveProvider() {
        final int[] keyList = {1, 3, 5};
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKeyList(
                keyList, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keyList, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void unsubscribeMonitorKeyListAndNotRemoveProvider() {
        final IExternalInputKeyServiceImpl.ListenersMap monitorListenersMap =
                new IExternalInputKeyServiceImpl.ListenersMap();

        monitorListenersMap.put(1, mRemoteCallbackListWithDiedCBMock);
        final int[] keyList = {1, 3, 5};
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIBinderMock.hashCode()).thenReturn(mListenerContextSpy1.listenerId);

        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mMonitorPressMapMock.entrySet()).thenReturn(monitorListenersMap.entrySet());
        when(mRemoteCallbackListWithDiedCBMock.unregister(mIExternalInputKeyServiceListenerMock))
                .thenReturn(true);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContextSpy1.pid))
                .thenReturn(true);

        mIExternalInputKeyServiceImplSpy.unsubscribeMonitorKeyList(
                keyList, mIExternalInputKeyServiceListenerMock);

        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeMonitorKeyListNative(
                        mListenerContextSpy1.pid, keyList, mListenerContextSpy1.listenerId);
        verify(mIExternalInputKeyServiceImplSpy, times(0))
                .removeProviderNative(mListenerContextSpy1.pid);
    }

    @Test
    public void toStringListenerIdNull() throws Exception {
        assertEquals(
                "null",
                Whitebox.invokeMethod(mIExternalInputKeyServiceImpl, "toStringListenerId", 0));
    }

    @Test
    public void toStringListenerIdNotNull() throws Exception {
        assertNotEquals(
                "null",
                Whitebox.invokeMethod(mIExternalInputKeyServiceImpl, "toStringListenerId", 1));
    }

    @Test
    public void isValidPrio() throws Exception {
        assertTrue(
                Whitebox.invokeMethod(
                        mIExternalInputKeyServiceImpl, "isValidPrio", EKeyPriority.PRIORITY_MIN));
    }

    @Test
    public void isValidPrioTooSmall() throws Exception {
        assertFalse(
                Whitebox.invokeMethod(
                        mIExternalInputKeyServiceImpl,
                        "isValidPrio",
                        EKeyPriority.PRIORITY_MIN - 1));
    }

    @Test
    public void isValidPrioTooLarge() throws Exception {
        assertFalse(
                Whitebox.invokeMethod(
                        mIExternalInputKeyServiceImpl,
                        "isValidPrio",
                        EKeyPriority.PRIORITY_MAX + 1));
    }

    @Test
    public void subscribeKeyPressFindListenerPriosAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 0, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(255);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressFindListenerPidsAndPriosAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 255, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(0);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyPressFindListenerPidsAndPriosAreEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 255, 255, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(0);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void scheduleUnregisteringFindListenerPriosAreNotEqual() {
        IExternalInputKeyServiceImpl.ListenerContext listenerContext =
                new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 0, 0);
        listenerContext.inPressReleaseCycle = false;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(0);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenAnswer(
                        new Answer<IExternalInputKeyServiceImpl.ListenerContext>() {
                            private int count = 0;

                            @Override
                            public IExternalInputKeyServiceImpl.ListenerContext answer(
                                    InvocationOnMock invocation) {
                                if (count++ == 0) {
                                    return mListenerContextSpy1;
                                }

                                return listenerContext;
                            }
                        });

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void scheduleUnregisteringFindListenerPriosAreEqualPressReleaseCycleFalse() {
        IExternalInputKeyServiceImpl.ListenerContext listenerContext =
                new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 255, 0);
        listenerContext.inPressReleaseCycle = false;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(0);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenAnswer(
                        new Answer<IExternalInputKeyServiceImpl.ListenerContext>() {
                            private int count = 0;

                            @Override
                            public IExternalInputKeyServiceImpl.ListenerContext answer(
                                    InvocationOnMock invocation) {
                                if (count++ == 0) {
                                    return mListenerContextSpy1;
                                }

                                return listenerContext;
                            }
                        });

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void scheduleUnregisteringFindListenerPriosAreEqual() {
        IExternalInputKeyServiceImpl.ListenerContext listenerContext =
                new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 255, 0);
        listenerContext.inPressReleaseCycle = true;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(255);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenAnswer(
                        new Answer<IExternalInputKeyServiceImpl.ListenerContext>() {
                            private int count = 0;

                            @Override
                            public IExternalInputKeyServiceImpl.ListenerContext answer(
                                    InvocationOnMock invocation) {
                                if (count++ == 0) {
                                    return mListenerContextSpy1;
                                }

                                return listenerContext;
                            }
                        });

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeMonitorAllKeysUnregisterListener() {
        IExternalInputKeyServiceImpl.ListenerContext listenerContext =
                new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 255, 0);
        listenerContext.inPressReleaseCycle = true;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenAnswer(
                        new Answer<IExternalInputKeyServiceImpl.ListenerContext>() {
                            private int count = 0;

                            @Override
                            public IExternalInputKeyServiceImpl.ListenerContext answer(
                                    InvocationOnMock invocation) {
                                if (count++ == 0) {
                                    return mListenerContextSpy1;
                                }

                                return listenerContext;
                            }
                        });

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPressFindListenerPidsAreEqual() {
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyLongPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyLongPressFindListenerPidsAreNotEqual() {
        final int key = 50;
        final int hashCode = 123456;
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIBinderMock.hashCode()).thenReturn(hashCode);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mLongPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy2);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyLongPress(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyLongPressNative(mListenerContextSpy2.pid, key, hashCode);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy2.pid);
    }

    @Test
    public void subscribeKeyShortPressPidsAreEqual() {
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeKeyShortPress(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyShortPressPidsAreNotEqual() {
        final int key = 50;
        final int hashCode = 123456;
        PowerMockito.mockStatic(Binder.class);
        when(Binder.getCallingPid()).thenReturn(mListenerContextSpy1.pid);
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mIBinderMock.hashCode()).thenReturn(hashCode);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mShortPressMapMock.get(key)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy2);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyShortPress(
                        key, mIExternalInputKeyServiceListenerMock));
        verify(mIExternalInputKeyServiceImplSpy)
                .unsubscribeKeyShortPressNative(mListenerContextSpy2.pid, key, hashCode);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContextSpy2.pid);
    }

    @Test
    public void subscribeMonitorAllKeyPidsAreEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 0, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorAllKeys(
                        mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeMonitorKeyPidsAreEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 0, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_FAILED,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeMonitorKeyPidsAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKey(
                        1, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListPriosAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 1, 0, 0);
        mListenerContext.inPressReleaseCycle = false;

        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 32);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(2);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void subscribeKeyListPriosAreEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 1, 32, 0);
        mListenerContext.inPressReleaseCycle = false;
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);

        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 32);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(1)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mPressMapMock.get(3)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContext.pid))
                .thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContext.pid);
    }

    @Test
    public void subscribeKeyListPriosAreEqualPressReleaseCycleIsTrue() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 1, 32, 0);
        mListenerContext.inPressReleaseCycle = true;
        IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB<IExternalInputKeyServiceListener>
                remoteCallbackListWithDiedCBMock =
                        mock(IExternalInputKeyServiceImpl.RemoteCallbackListWithDiedCB.class);
        List<KeyPriorityPair> keyPriorityPairs = new ArrayList<>();
        KeyPriorityPair pair1 = new KeyPriorityPair(1, 32);
        KeyPriorityPair pair2 = new KeyPriorityPair(3, 32);
        keyPriorityPairs.add(pair1);
        keyPriorityPairs.add(pair2);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mPressMapMock.get(1)).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mPressMapMock.get(3)).thenReturn(remoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImpl.subscribeKeyList(
                        keyPriorityPairs, mIExternalInputKeyServiceListenerMock));
        verify(mIExternalInputKeyServiceImplSpy, never())
                .removeProviderNative(mListenerContext.pid);
    }

    @Test
    public void subscribeMonitorKeyListUnregisterListener() {
        IExternalInputKeyServiceImpl.ListenerContext listenerContext =
                new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 255, 0);
        final int[] keys = {1, 3, 5};

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenAnswer(
                        new Answer<IExternalInputKeyServiceImpl.ListenerContext>() {
                            private int count = 0;

                            @Override
                            public IExternalInputKeyServiceImpl.ListenerContext answer(
                                    InvocationOnMock invocation) {
                                if (count++ == 0) {
                                    return mListenerContextSpy1;
                                }

                                return listenerContext;
                            }
                        });

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeMonitorKeyList(
                        keys, mIExternalInputKeyServiceListenerMock));
    }

    @Test
    public void onKeyCBFindListenerPriosAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, 32);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never()).getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBFindListenerPidsAndPriosAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyCB(10, 1, 64, 32);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never()).getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyCBFindListenerPidsAndPriosAreEqual() throws RemoteException {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImplSpy.onKeyCB(10, 10, 0, 32);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock).get(anyInt());
        verify(mIExternalInputKeyServiceListenerMock).onKeyCB(10, 32, 0);
        verify(mIExternalInputKeyServiceImplSpy, never())
                .removeProviderNative(mListenerContext.pid);
    }

    @Test
    public void onKeyCBPendingUnregisterOnKeyRelease() throws RemoteException {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);
        mListenerContext.pendingUnregisterOnKeyRelease = true;

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);
        when(mIExternalInputKeyServiceImplSpy.isProviderExistsNative(mListenerContext.pid))
                .thenReturn(true);

        mIExternalInputKeyServiceImplSpy.onKeyCB(10, 10, 0, RELEASE_EVENT);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .unregister(any(IExternalInputKeyServiceListener.class));
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mPressMapMock, atLeastOnce()).get(anyInt());
        verify(mIExternalInputKeyServiceListenerMock).onKeyCB(10, RELEASE_EVENT, 0);
        verify(mIExternalInputKeyServiceImplSpy).removeProviderNative(mListenerContext.pid);
    }

    @Test
    public void onKeyLongPressCBFindListenerPidsAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyLongPressCB(0, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never()).getRegisteredCallbackItem(anyInt());
        verify(mLongPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyLongPressCBFindListenerPidsAreEqual() throws RemoteException {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mLongPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyLongPressCB(10, 1);
        verify(mIExternalInputKeyServiceListenerMock).onKeyLongPressCB(1);
    }

    @Test
    public void onKeyShortPressCBFindListenerPidsAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyShortPressCB(0, 1);

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, never()).getRegisteredCallbackItem(anyInt());
        verify(mShortPressMapMock).get(anyInt());
    }

    @Test
    public void onKeyShortPressCBFindListenerPidsAreEqual() throws RemoteException {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(10, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mShortPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImpl.onKeyShortPressCB(10, 1);
        verify(mIExternalInputKeyServiceListenerMock).onKeyShortPressCB(1);
    }

    @Test
    public void onMonitorKeyCBPidsAreEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 0, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImplSpy.onMonitorKeyCB(anyInt(), anyInt(), anyInt(), anyInt());

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mMonitorPressMapMock).get(anyInt());
    }

    @Test
    public void onMonitorKeyCBPidsAreNotEqual() {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(255, 1, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        mIExternalInputKeyServiceImplSpy.onMonitorKeyCB(anyInt(), anyInt(), anyInt(), anyInt());

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mMonitorPressMapMock).get(anyInt());
    }

    @Test
    public void onMonitorKeyCBWithException() throws RemoteException {
        mListenerContext = new IExternalInputKeyServiceImpl.ListenerContext(0, 0, 0, 0);

        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mMonitorPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContext);

        doThrow(new RemoteException())
                .when(mIExternalInputKeyServiceListenerMock)
                .onKeyCB(anyInt(), anyInt(), anyInt());

        mIExternalInputKeyServiceImplSpy.onMonitorKeyCB(anyInt(), anyInt(), anyInt(), anyInt());

        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce()).getRegisteredCallbackCount();
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackCookie(anyInt());
        verify(mRemoteCallbackListWithDiedCBMock, atLeastOnce())
                .getRegisteredCallbackItem(anyInt());
        verify(mMonitorPressMapMock).get(anyInt());
    }

    @Test
    public void addListenerToMapContainsKey() {
        when(mIExternalInputKeyServiceListenerMock.asBinder()).thenReturn(mIBinderMock);
        when(mKeyPriorityPairMock.getKeyCode()).thenReturn(255);
        when(mKeyPriorityPairMock.getKeyPrio()).thenReturn(255);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCount()).thenReturn(1);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackItem(anyInt()))
                .thenReturn(mIExternalInputKeyServiceListenerMock);
        when(mPressMapMock.get(anyInt())).thenReturn(mRemoteCallbackListWithDiedCBMock);
        when(mRemoteCallbackListWithDiedCBMock.getRegisteredCallbackCookie(anyInt()))
                .thenReturn(mListenerContextSpy1);
        when(mPressMapMock.containsKey(anyInt())).thenReturn(true);

        assertEquals(
                Error.ERR_SUCCESS,
                mIExternalInputKeyServiceImplSpy.subscribeKeyPress(
                        mKeyPriorityPairMock, mIExternalInputKeyServiceListenerMock));
        assertTrue(mPressMapMock.containsKey(anyInt()));
    }

    @Test
    public void isPermissionGrantedContextIsNull() throws Exception {
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mContext", (Context) null);

        assertFalse(
                Whitebox.invokeMethod(mIExternalInputKeyServiceImpl, "isPermissionGranted", 0, 0));
    }

    @Test
    public void isMonitorPermissionGrantedContextIsNull() throws Exception {
        Whitebox.setInternalState(mIExternalInputKeyServiceImpl, "mContext", (Context) null);

        assertFalse(
                Whitebox.invokeMethod(
                        mIExternalInputKeyServiceImpl, "isMonitorPermissionGranted", 0, 0));
    }
}
