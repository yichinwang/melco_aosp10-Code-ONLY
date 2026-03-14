/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IExternalInputKeyNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Binder.class})
public class EikScreenOffNotificationReceiverTest {

    private ExternalInputKeyManager mExternalInputKeyManagerMock =
            mock(ExternalInputKeyManager.class);
    private IExternalInputKeyNotificationProcessor mIExternalInputKeyNotificationProcessorMock =
            mock(IExternalInputKeyNotificationProcessor.class);

    private final EikScreenOffNotificationReceiver mEikScreenOffNotificationReceiver;

    private final int mPriority = 1;
    private final KeyPriorityPair mPriorityPair =
            new KeyPriorityPair(EKey.SCREEN_OFF, EKeyPriority.PRIORITY_RESIDENT);

    public EikScreenOffNotificationReceiverTest() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mockStatic(MLog.class);
        mEikScreenOffNotificationReceiver =
                new EikScreenOffNotificationReceiver(
                        mExternalInputKeyManagerMock, mIExternalInputKeyNotificationProcessorMock);
        reset(mExternalInputKeyManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullExternalInputKeyManager() {
        new EikScreenOffNotificationReceiver(null, mIExternalInputKeyNotificationProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullIExternalInputKeyNotificationProcessor() {
        new EikScreenOffNotificationReceiver(mExternalInputKeyManagerMock, null);
    }

    @Test
    public void onKeyCBWithEKeyScreenOffAndEKeyActionShortPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);

        verify(mIExternalInputKeyNotificationProcessorMock, times(1)).onScreenOffKeyClicked();

        verifyNoMoreInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyCBWithEKeyNotScreenOffAndEKeyActionShortPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SEEK_UP, EKeyAction.SHORT_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SEEK_UP, EKeyAction.RELEASE, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyCBWithEKeyScreenOffAndEKeyActionLongPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);

        verify(mIExternalInputKeyNotificationProcessorMock, times(1)).onScreenOffKeyClicked();

        verifyNoMoreInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyCBWithEKeyNotScreenOffAndEKeyActionLongPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SEEK_UP, EKeyAction.LONG_PRESS, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyCBWithEKeyScreenOffAndEKeyNotActionShortOrLongPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.PRESS, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void doNotProcessKeyActionShortPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void doNotProcessKeyActionLongPress() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void doNotProcessKeyActionRelease() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyLongPressCB() throws RemoteException {
        int longKey = 2;
        mEikScreenOffNotificationReceiver.onKeyLongPressCB(longKey);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
        verifyNoInteractions(mExternalInputKeyManagerMock);
    }

    @Test
    public void onKeyShortPressCB() throws RemoteException {
        int shortKey = 1;
        mEikScreenOffNotificationReceiver.onKeyShortPressCB(shortKey);

        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void onFwServiceRestartedForEik() {
        mEikScreenOffNotificationReceiver.onFwServiceRestarted(EXTERNAL_INPUT_KEY_SERVICE, null);

        ArgumentCaptor<KeyPriorityPair> argument1 = ArgumentCaptor.forClass(KeyPriorityPair.class);
        ArgumentCaptor<EikScreenOffNotificationReceiver> argument2 =
                ArgumentCaptor.forClass(EikScreenOffNotificationReceiver.class);

        verify(mExternalInputKeyManagerMock)
                .subscribeKeyPress(argument1.capture(), argument2.capture());

        assertEquals(mPriorityPair.getKeyCode(), argument1.getValue().getKeyCode());
        assertEquals(mPriorityPair.getKeyPrio(), argument1.getValue().getKeyPrio());

        assertEquals(mEikScreenOffNotificationReceiver, argument2.getValue());

        verifyNoMoreInteractions(mExternalInputKeyManagerMock);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void onFwServiceRestartedNotForEik() {
        mEikScreenOffNotificationReceiver.onFwServiceRestarted("AnotherService", null);

        verifyNoInteractions(mExternalInputKeyManagerMock);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void ignoreScreenOffHardKeyShortPressBeforeBootDaemonFinished() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void ignoreScreenOffHardKeyLongPressBeforeBootDaemonFinished() throws RemoteException {
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void ignoreScreenOffHardKeyShortPressDuringIdle() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onStateChanged(ESystemState.IDLE);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void ignoreScreenOffHardKeyLongPressDuringIdle() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onStateChanged(ESystemState.IDLE);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void doNotIgnoreScreenOffHardKeyWhenStateIsNotIdle() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        for (ESystemState state : ESystemState.values()) {
            if (state != ESystemState.IDLE) {
                mEikScreenOffNotificationReceiver.onStateChanged(state);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
            }
        }
        verify(mIExternalInputKeyNotificationProcessorMock, times(ESystemState.values().length - 1))
                .onScreenOffKeyClicked();
    }

    @Test
    public void doNotIgnoreScreenOffHardKeyLongPressWhenStateIsNotIdle() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        for (ESystemState state : ESystemState.values()) {
            if (state != ESystemState.IDLE) {
                mEikScreenOffNotificationReceiver.onStateChanged(state);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
            }
        }
        verify(mIExternalInputKeyNotificationProcessorMock, times(ESystemState.values().length - 1))
                .onScreenOffKeyClicked();
    }

    @Test
    public void ignoreScreenOffHardKeyDuringEmergency() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onStateChanged(EISState.Emergency);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void ignoreScreenOffHardKeyLongPressDuringEmergency() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onStateChanged(EISState.Emergency);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void doNotIgnoreScreenOffHardKeyWhenStateIsNotEmergency() throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        for (EISState state : EISState.values()) {
            if (state != EISState.Emergency) {
                mEikScreenOffNotificationReceiver.onStateChanged(state);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
            }
        }
        verify(mIExternalInputKeyNotificationProcessorMock, times(EISState.values().length - 1))
                .onScreenOffKeyClicked();
    }

    @Test
    public void doNotIgnoreScreenOffHardKeyLongPressWhenStateIsNotEmergency()
            throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        for (EISState state : EISState.values()) {
            if (state != EISState.Emergency) {
                mEikScreenOffNotificationReceiver.onStateChanged(state);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
                mEikScreenOffNotificationReceiver.onKeyCB(
                        EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
            }
        }
        verify(mIExternalInputKeyNotificationProcessorMock, times(EISState.values().length - 1))
                .onScreenOffKeyClicked();
    }

    @Test
    public void ignoreScreenOffHardKeyLongPressWhileLoggingKeyFeasibilityValid()
            throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onLoggingFeasibilityStateChanged(
                ELoggingFeasibilityState.VALID);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.LONG_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verifyNoInteractions(mIExternalInputKeyNotificationProcessorMock);
    }

    @Test
    public void doNotIgnoreScreenOffHardKeyShortPressWhileLoggingKeyFeasibilityValid()
            throws RemoteException {
        mEikScreenOffNotificationReceiver.bootDaemonFinished(EScreenProgress.DISCLAIMER);
        mEikScreenOffNotificationReceiver.onLoggingFeasibilityStateChanged(
                ELoggingFeasibilityState.VALID);
        mEikScreenOffNotificationReceiver.onKeyCB(
                EKey.SCREEN_OFF, EKeyAction.SHORT_PRESS, mPriority);
        mEikScreenOffNotificationReceiver.onKeyCB(EKey.SCREEN_OFF, EKeyAction.RELEASE, mPriority);
        verify(mIExternalInputKeyNotificationProcessorMock, times(1)).onScreenOffKeyClicked();
    }
}
