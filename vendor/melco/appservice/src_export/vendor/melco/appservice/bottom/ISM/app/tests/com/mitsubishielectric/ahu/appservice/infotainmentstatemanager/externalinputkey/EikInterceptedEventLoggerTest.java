package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKIEL_IGNORE_ONKEYCB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKIEL_IGNORE_ONKEYLONGCB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({
    MLog.class,
    Binder.class,
    EikInterceptedEventLogger.class,
    IExternalInputKeyServiceListener.class
})
public class EikInterceptedEventLoggerTest {

    private final int[] mKeys = {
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
        EKey.OK
    };
    private final int[] mValues = {
        EKeyAction.PRESS, EKeyAction.RELEASE, EKeyAction.SHORT_PRESS, EKeyAction.LONG_PRESS
    };
    private final int[] mPriorities = {
        EKeyPriority.PRIORITY_MIN,
        EKeyPriority.PRIORITY_MAX,
        EKeyPriority.PRIORITY_RESIDENT,
        EKeyPriority.PRIORITY_FOREGROUND,
        EKeyPriority.PRIORITY_OVERLAY,
        EKeyPriority.PRIORITY_INTERRUPT
    };

    private EikInterceptedEventLogger mEikInterceptedEventLogger;

    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mEikInterceptedEventLogger = new EikInterceptedEventLogger();
    }

    @Test
    public void onKeyCB() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);

        for (int key : mKeys) {
            for (int value : mValues) {
                for (int priority : mPriorities) {
                    mEikInterceptedEventLogger.onKeyCB(key, value, priority);
                    PowerMockito.verifyStatic(MLog.class);
                    MLog.i(ISM_FUNCTION_ID, EIKIEL_IGNORE_ONKEYCB, key, value, priority);
                }
            }
        }
    }

    @Test
    public void onKeyLongPressCB() throws RemoteException {
        PowerMockito.mockStatic(MLog.class);

        for (int key : mKeys) {
            mEikInterceptedEventLogger.onKeyLongPressCB(key);
            PowerMockito.verifyStatic(MLog.class);
            MLog.i(ISM_FUNCTION_ID, EIKIEL_IGNORE_ONKEYLONGCB, key);
        }
    }

    @Test
    public void onKeyShortPressCB() throws RemoteException {
        for (int key : mKeys) {
            mEikInterceptedEventLogger.onKeyShortPressCB(key);
        }
    }
}
