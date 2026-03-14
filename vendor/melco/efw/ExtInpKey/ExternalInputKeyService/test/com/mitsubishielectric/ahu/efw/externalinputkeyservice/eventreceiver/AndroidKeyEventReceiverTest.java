/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.eventreceiver;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.externalinputkeyservice.IExternalInputKeyServiceImpl;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
    "com.mitsubishielectric.ahu.efw.externalinputkeyservice.IAndroidEventNotificationListener",
})
@PrepareForTest({
    ExternalInputKeyService.class,
    IExternalInputKeyService.Stub.class,
    IExternalInputKeyService.class,
    IExternalInputKeyServiceImpl.class,
    IAndroidEventNotificationListener.class,
})
public class AndroidKeyEventReceiverTest {

    @Mock private Intent mIntentMock;

    @InjectMocks private AndroidKeyEventReceiver mAndroidKeyEventReceiver;

    private static final String mIntentExtrasKey = "KeyEvent";
    private ArrayList<IAndroidEventNotificationListener> mListeners;
    private KeyEvent mKeyEvent;

    @Before
    public void setUp() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_SERVICE_FUNCTION_ID", 1);
        PowerMockito.mockStatic(ExternalInputKeyService.class);

        mListeners = new ArrayList<>();
        mKeyEvent = new KeyEvent(1, 1);
    }

    @Test
    public void createDefaultInstance() {
        new AndroidKeyEventReceiver();
    }

    @Test
    public void onReceive() {
        when(mIntentMock.hasExtra(mIntentExtrasKey)).thenReturn(false);

        mAndroidKeyEventReceiver.onReceive(any(Context.class), mIntentMock);

        assertFalse(mIntentMock.hasExtra(mIntentExtrasKey));
    }

    @Test
    public void onReceiveEmptyListeners() throws Exception {
        when(mIntentMock.hasExtra(mIntentExtrasKey)).thenReturn(true);
        when(mIntentMock.getParcelableExtra(mIntentExtrasKey)).thenReturn(mKeyEvent);
        PowerMockito.when(ExternalInputKeyService.class, "getAndroidEventNotificationListener")
                .thenReturn(mListeners);

        mAndroidKeyEventReceiver.onReceive(any(Context.class), mIntentMock);

        assertTrue(mIntentMock.hasExtra(mIntentExtrasKey));
        assertEquals(mKeyEvent, mIntentMock.getParcelableExtra(mIntentExtrasKey));
        assertTrue(mListeners.isEmpty());
    }

    @Test
    public void onReceiveNotEmptyListeners() throws Exception {
        mListeners.add(event -> {});

        when(mIntentMock.hasExtra(mIntentExtrasKey)).thenReturn(true);
        when(mIntentMock.getParcelableExtra(mIntentExtrasKey)).thenReturn(mKeyEvent);
        PowerMockito.when(ExternalInputKeyService.class, "getAndroidEventNotificationListener")
                .thenReturn(mListeners);

        mAndroidKeyEventReceiver.onReceive(any(Context.class), mIntentMock);

        assertTrue(mIntentMock.hasExtra(mIntentExtrasKey));
        assertEquals(mKeyEvent, mIntentMock.getParcelableExtra(mIntentExtrasKey));
        assertFalse(mListeners.isEmpty());
    }
}
