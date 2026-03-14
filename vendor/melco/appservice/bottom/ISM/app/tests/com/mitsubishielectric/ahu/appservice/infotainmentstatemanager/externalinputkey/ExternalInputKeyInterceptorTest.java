package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ExternalInputKeyInterceptorTest {
    @Mock private ExternalInputKeyManager mExternalInputKeyManagerMock;

    @Mock private IExternalInputKeyServiceListener mExternalInputKeyServiceListenerMock;

    private final int mKeyBrowseEnter = EKey.BROWSE_ENTER;
    private final int mKeyTuneScroll = EKey.TUNE_SCROLL;
    private final int mPriority = EKeyPriority.PRIORITY_MAX;

    private ExternalInputKeyInterceptor mExternalInputKeyInterceptor;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        mExternalInputKeyInterceptor =
                new ExternalInputKeyInterceptor(
                        mExternalInputKeyManagerMock, mExternalInputKeyServiceListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void externalInputKeyManagerIsNull() {
        mExternalInputKeyInterceptor =
                new ExternalInputKeyInterceptor(null, mExternalInputKeyServiceListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void externalInputKeyServiceListenerIsNull() {
        mExternalInputKeyInterceptor =
                new ExternalInputKeyInterceptor(mExternalInputKeyManagerMock, null);
    }

    @Test
    public void keyInterceptionOn() {
        ArgumentCaptor<KeyPriorityPair> keyPairCaptor =
                ArgumentCaptor.forClass(KeyPriorityPair.class);

        mExternalInputKeyInterceptor.keyInterceptionOn();

        verify(mExternalInputKeyManagerMock, times(2))
                .subscribeKeyPress(
                        keyPairCaptor.capture(), eq(mExternalInputKeyServiceListenerMock));

        List<KeyPriorityPair> keyPriorityPairs = keyPairCaptor.getAllValues();

        assertEquals(keyPriorityPairs.get(0).getKeyCode(), mKeyBrowseEnter);
        assertEquals(keyPriorityPairs.get(0).getKeyPrio(), mPriority);
        assertEquals(keyPriorityPairs.get(1).getKeyCode(), mKeyTuneScroll);
        assertEquals(keyPriorityPairs.get(1).getKeyPrio(), mPriority);
    }

    @Test
    public void keyInterceptionOff() {
        mExternalInputKeyInterceptor.keyInterceptionOff();

        verify(mExternalInputKeyManagerMock, times(1))
                .unsubscribeKeyPress(mKeyBrowseEnter, mExternalInputKeyServiceListenerMock);
        verify(mExternalInputKeyManagerMock, times(1))
                .unsubscribeKeyPress(mKeyTuneScroll, mExternalInputKeyServiceListenerMock);
    }
}
