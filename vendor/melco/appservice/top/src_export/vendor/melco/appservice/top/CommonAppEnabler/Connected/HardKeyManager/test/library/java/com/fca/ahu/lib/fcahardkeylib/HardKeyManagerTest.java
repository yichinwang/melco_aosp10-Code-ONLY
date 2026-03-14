/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcahardkeylib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.IHardKeyManager;
import com.fca.uconnect.managers.IHardKeyManager.FCAIHardKeyCallback;
import com.fca.uconnect.managers.IHardKeyManager.FCAIScrollKnobCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIHardKeyCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFCAIScrollKnobCallback;
import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Binder.class})
public class HardKeyManagerTest {

    @Mock private IFcaHardKeyService mIFcaHardKeyServiceMock;
    @Mock private FCAIHardKeyCallback mFCAIHardKeyCallbackMock;
    @Mock private FCAIScrollKnobCallback mFCAIScrollKnobCallbackMock;

    @Captor ArgumentCaptor<IFCAIHardKeyCallback> mIFCAIHardKeyCallbackCaptor;
    @Captor ArgumentCaptor<IFCAIScrollKnobCallback> mIFCAIScrollKnobCallbackCaptor;

    private HardKeyManager mHardKeyManager;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));

        mHardKeyManager = new HardKeyManager(mIFcaHardKeyServiceMock);
    }

    private void registerOneKeyCallback() throws Exception {
        when(mIFcaHardKeyServiceMock.registerKeyChange(anyInt(), any())).thenReturn(true);

        mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock);
    }

    private void registerOneScrollKnobCallback() throws Exception {
        when(mIFcaHardKeyServiceMock.registerScrollKnobChange(anyInt(), any())).thenReturn(true);

        mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock);
    }

    private IFCAIHardKeyCallback captureIFCAIHardKeyCallback() throws Exception {
        when(mIFcaHardKeyServiceMock.registerKeyChange(anyInt(), any())).thenReturn(true);
        mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock);

        verify(mIFcaHardKeyServiceMock).
                registerKeyChange(anyInt(), mIFCAIHardKeyCallbackCaptor.capture());

        return mIFCAIHardKeyCallbackCaptor.getValue();
    }

    @Test
    public void REF_8414_UT_001_getManagerVersion() {
        assertEquals(mHardKeyManager.getManagerVersion(), IHardKeyManager.version);
    }

    @Test
    public void REF_8414_UT_002_registerKeyChange_success() throws Exception {
        when(mIFcaHardKeyServiceMock.registerKeyChange(anyInt(), any())).thenReturn(true);

        assertTrue(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_003_registerKeyChange_failed() throws Exception {
        when(mIFcaHardKeyServiceMock.registerKeyChange(anyInt(), any())).thenReturn(false);

        assertFalse(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_004_registerKeyChange_alreadyRegistered() throws Exception {
        when(mIFcaHardKeyServiceMock.registerKeyChange(anyInt(), any())).thenReturn(true);

        mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock);
        assertFalse(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_005_registerKeyChange_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaHardKeyServiceMock).
                registerKeyChange(anyInt(), any());

        assertFalse(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));
    }

    @Test
    public void REF_8414_UT_006_registerKeyChange_callbackIsNull() throws Exception {
        assertFalse(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, null));

        verify(mIFcaHardKeyServiceMock, never()).registerKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_007_registerKeyChange_invalidKeyCode() throws Exception {
        assertFalse(mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).registerKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_008_unregisterKeyChange_success() throws Exception {
        registerOneKeyCallback();
        when(mIFcaHardKeyServiceMock.unregisterKeyChange(anyInt(), any())).thenReturn(true);

        assertTrue(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock).unregisterKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_009_unregisterKeyChange_listNotEmptyAfterRemove() throws Exception {
        registerOneKeyCallback();

        mHardKeyManager.registerKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mock(FCAIHardKeyCallback.class));

        assertFalse(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_010_unregisterKeyChange_noneRegisteredCallbacks() throws Exception {
        assertFalse(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_011_unregisterKeyChange_throwRemoteException() throws Exception {
        registerOneKeyCallback();
        doThrow(RemoteException.class).when(mIFcaHardKeyServiceMock).
                unregisterKeyChange(anyInt(), any());

        assertFalse(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIHardKeyCallbackMock));
    }

    @Test
    public void REF_8414_UT_012_unregisterKeyChange_nullCallback() throws Exception {
        assertFalse(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, null));

        verify(mIFcaHardKeyServiceMock, never()).unregisterKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_013_unregisterKeyChange_invalidKeyCode() throws Exception {
        assertFalse(mHardKeyManager.unregisterKeyChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIHardKeyCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterKeyChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_014_registerScrollKnobChange_success() throws Exception {
        when(mIFcaHardKeyServiceMock.registerScrollKnobChange(anyInt(), any())).thenReturn(true);

        assertTrue(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_015_registerScrollKnobChange_failed() throws Exception {
        when(mIFcaHardKeyServiceMock.registerScrollKnobChange(anyInt(), any())).thenReturn(false);

        assertFalse(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_016_registerScrollKnobChange_throwRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaHardKeyServiceMock).
                registerScrollKnobChange(anyInt(), any());

        assertFalse(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));
    }

    @Test
    public void REF_8414_UT_017_registerScrollKnobChange_alreadyRegistered() throws Exception {
        when(mIFcaHardKeyServiceMock.registerScrollKnobChange(anyInt(), any())).thenReturn(true);

        mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock);
        assertFalse(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock).registerScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_018_registerScrollKnobChange_callbackIsNull() throws Exception {
        assertFalse(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, null));

        verify(mIFcaHardKeyServiceMock, never()).registerScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_019_registerScrollKnobChange_invalidKeyCode() throws Exception {
        assertFalse(mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).registerScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_020_unregisterScrollKnobChange_success() throws Exception {
        registerOneScrollKnobCallback();
        when(mIFcaHardKeyServiceMock.unregisterScrollKnobChange(anyInt(), any())).thenReturn(true);

        assertTrue(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock).unregisterScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_021_unregisterScrollKnobChange_throwRemoteException() throws Exception {
        registerOneScrollKnobCallback();
        doThrow(RemoteException.class).when(mIFcaHardKeyServiceMock).
                unregisterScrollKnobChange(anyInt(), any());

        assertFalse(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));
    }

    @Test
    public void REF_8414_UT_022_unregisterScrollKnobChange_listNotEmptyAfterRemove()
            throws Exception {
        registerOneScrollKnobCallback();

        mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mock(FCAIScrollKnobCallback.class));

        assertFalse(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_023_unregisterScrollKnobChange_noneRegisteredCallbacks()
            throws Exception {
        assertFalse(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_024_unregisterScrollKnobChange_callbackIsNull() throws Exception {
        assertFalse(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, null));

        verify(mIFcaHardKeyServiceMock, never()).unregisterScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_025_unregisterScrollKnobChange_invalidKeyCode() throws Exception {
        assertFalse(mHardKeyManager.unregisterScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS, mFCAIScrollKnobCallbackMock));

        verify(mIFcaHardKeyServiceMock, never()).unregisterScrollKnobChange(anyInt(), any());
    }

    @Test
    public void REF_8414_UT_026_onKeyPress() throws Exception {
        IFCAIHardKeyCallback callback = captureIFCAIHardKeyCallback();

        callback.onKeyPress(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);

        verify(mFCAIHardKeyCallbackMock).
                onKeyPress(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
    }

    @Test
    public void REF_8414_UT_027_onKeyUp() throws Exception {
        IFCAIHardKeyCallback callback = captureIFCAIHardKeyCallback();

        callback.onKeyUp(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);

        verify(mFCAIHardKeyCallbackMock).
                onKeyUp(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB_PRESS);
    }

    @Test
    public void REF_8414_UT_028_onSteps() throws Exception {
        when(mIFcaHardKeyServiceMock.registerScrollKnobChange(anyInt(), any())).thenReturn(true);
        mHardKeyManager.registerScrollKnobChange(
                IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, mFCAIScrollKnobCallbackMock);
        verify(mIFcaHardKeyServiceMock).registerScrollKnobChange(anyInt(),
                mIFCAIScrollKnobCallbackCaptor.capture());

        IFCAIScrollKnobCallback callback = mIFCAIScrollKnobCallbackCaptor.getValue();

        callback.onSteps(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, 0);

        verify(mFCAIScrollKnobCallbackMock).
                onSteps(IHardKeyManager.KEYCODE_TUNER_SCROLL_KNOB, 0);
    }
}
