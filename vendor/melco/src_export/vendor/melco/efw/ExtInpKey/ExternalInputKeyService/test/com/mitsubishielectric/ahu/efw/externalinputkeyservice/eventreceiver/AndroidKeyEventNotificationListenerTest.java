/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.IExternalInputKeyServiceImpl;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
    IExternalInputKeyServiceImpl.class
})
public class AndroidKeyEventNotificationListenerTest {
    @Mock private KeyEvent mKeyEventMock;

    @Mock private IExternalInputKeyServiceImpl mServiceImplMock;

    @Mock private Map<Integer, Integer> mSecondPartyKeyMapMock;

    @InjectMocks private AndroidKeyEventNotificationListener mAndroidKeyEventNotificationListener;

    @Before
    public void setUp() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_SERVICE_FUNCTION_ID", 1);
        Whitebox.setInternalState(
                mAndroidKeyEventNotificationListener, "mServiceImpl", mServiceImplMock);
        Whitebox.setInternalState(
                mAndroidKeyEventNotificationListener, "mSecondPartyKeyMap", mSecondPartyKeyMapMock);
    }

    @Test
    public void onEvent() {
        when(mSecondPartyKeyMapMock.containsKey(anyInt())).thenReturn(true);
        when(mSecondPartyKeyMapMock.get(anyInt())).thenReturn(1);

        mAndroidKeyEventNotificationListener.onEvent(mKeyEventMock);

        verify(mServiceImplMock).requestKeyEventProcessing(anyInt(), anyInt());
    }

    @Test
    public void onEventActionIsACTION_UP() {
        when(mKeyEventMock.getAction()).thenReturn(KeyEvent.ACTION_UP);
        mAndroidKeyEventNotificationListener.onEvent(mKeyEventMock);
    }

    @Test
    public void onEventActionIsACTION_MULTIPLE() {
        when(mKeyEventMock.getAction()).thenReturn(KeyEvent.ACTION_MULTIPLE);
        mAndroidKeyEventNotificationListener.onEvent(mKeyEventMock);
    }

    @Test
    public void onEventEventIsLongPressAndActionIsACTION_DOWN() {
        when(mKeyEventMock.getAction()).thenReturn(KeyEvent.ACTION_DOWN);
        when(mKeyEventMock.isLongPress()).thenReturn(true);
        mAndroidKeyEventNotificationListener.onEvent(mKeyEventMock);
    }

    @Test
    public void onEventEventIsPressAndActionIsACTION_DOWN() {
        when(mKeyEventMock.getAction()).thenReturn(KeyEvent.ACTION_DOWN);
        when(mKeyEventMock.isLongPress()).thenReturn(false);
        mAndroidKeyEventNotificationListener.onEvent(mKeyEventMock);
    }
}
