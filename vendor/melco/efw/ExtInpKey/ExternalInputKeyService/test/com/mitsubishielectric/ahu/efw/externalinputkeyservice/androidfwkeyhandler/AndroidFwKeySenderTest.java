/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice.androidfwkeyhandler;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import android.view.KeyEvent;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AndroidFwKeySenderTest {

    @Mock private IInputManagerKeyInjector mKeyInjectorMock;

    private AndroidFwKeySender mKeySender;
    private static final int TEST_KEYCODE = 1;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        Whitebox.setInternalState(MLog.class, "EXTERNALINPUTKEY_SERVICE_FUNCTION_ID", 1);

        mKeySender = new AndroidFwKeySender(mKeyInjectorMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullInputManagerKeyInjector() {
        new AndroidFwKeySender(null);
    }

    @Test
    public void sendKeyPress() {
        mKeySender.sendKeyPress(TEST_KEYCODE);

        verify(mKeyInjectorMock).injectKeyEvent(any(KeyEvent.class));
    }

    @Test
    public void sendKeyLongPress() {
        mKeySender.sendKeyLongPress(TEST_KEYCODE);

        verify(mKeyInjectorMock).injectKeyEvent(any(KeyEvent.class));
    }

    @Test
    public void sendKeyRelease() {
        mKeySender.sendKeyRelease(TEST_KEYCODE);

        verify(mKeyInjectorMock).injectKeyEvent(any(KeyEvent.class));
    }
}
