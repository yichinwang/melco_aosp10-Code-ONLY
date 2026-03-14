/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lcdstatus.daemon.V1_0.ELcdStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class LcdErrorListenerTest {
    @Mock private ILcdErrorProcessor mLcdErrorProcessorMock;

    private LcdErrorListener mLcdErrorListener;

    @Before
    public void setUp() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        mLcdErrorListener = new LcdErrorListener(mLcdErrorProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullPtrProcessor() {
        new LcdErrorListener(null);
    }

    @Test
    public void onLcdStatusChangedStatusOk() throws RemoteException {
        mLcdErrorListener.onLcdStatusChanged(ELcdStatus.OK);

        verifyNoInteractions(mLcdErrorProcessorMock);
    }

    @Test
    public void onLcdStatusChangedStatusError() throws RemoteException {
        mLcdErrorListener.onLcdStatusChanged(ELcdStatus.ERROR);

        verify(mLcdErrorProcessorMock, times(1)).onLcdError();
    }
}
