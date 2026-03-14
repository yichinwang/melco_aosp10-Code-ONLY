package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EBootDaemonStatus;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Binder.class})
public class BootDaemonStatusProcessorTest {
    IBootDaemonStatusProcessorListener mListenerMock =
            mock(IBootDaemonStatusProcessorListener.class);

    private BootDaemonStatusProcessor mBootDaemonStatusProcessor;

    @Before
    public void setUp() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mockStatic(MLog.class);
        mBootDaemonStatusProcessor = new BootDaemonStatusProcessor();
        mBootDaemonStatusProcessor.addListener(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        mBootDaemonStatusProcessor.addListener(null);
    }

    @Test
    public void notifyBootDaemonStatusSuccess() throws RemoteException {
        mBootDaemonStatusProcessor.notifyBootDaemonStatus(
                EBootDaemonStatus.FINISH, EScreenProgress.STARTUP_ANIMATION);

        verify(mListenerMock).bootDaemonFinished(EScreenProgress.STARTUP_ANIMATION);
    }

    @Test
    public void notifyBootDaemonStatusNotFinish() throws RemoteException {
        mBootDaemonStatusProcessor.notifyBootDaemonStatus(
                EBootDaemonStatus.ACTIVE, EScreenProgress.STARTUP_ANIMATION);
    }

    @Test
    public void notifyBootDaemonStatusUNKNOWN() throws RemoteException {
        mBootDaemonStatusProcessor.notifyBootDaemonStatus(
                EBootDaemonStatus.FINISH, EScreenProgress.UNKNOWN);

        verifyZeroInteractions(mListenerMock);
    }

    @Test
    public void notifyBootDaemonStatusException() throws RemoteException {

        willAnswer(
                        invocation -> {
                            throw new Exception("Message");
                        })
                .given(mListenerMock)
                .bootDaemonFinished(EScreenProgress.STARTUP_ANIMATION);

        mBootDaemonStatusProcessor.notifyBootDaemonStatus(
                EBootDaemonStatus.FINISH, EScreenProgress.STARTUP_ANIMATION);
    }
}
