/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.AmmTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.concurrent.Executor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    IAvbInterfaceLinkStatusProvider.class,
    IStartStopStreamResultNotifier.class,
    IStreamStatusProvider.class,
    AmmTaskCreator.class
})
public class AmmRequestHandlerTest {
    @Mock private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProviderMock;

    @Mock private IStartStopStreamResultNotifier mStartStopStreamResultNotifierMock;

    @Mock private Executor mExecutorMock;

    @Mock private AmmTaskCreator mAmmTaskCreatorMock;

    private AmmRequestHandler mAmmRequestHandler;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mAmmRequestHandler =
                new AmmRequestHandler(
                        mAvbInterfaceLinkStatusProviderMock,
                        mStartStopStreamResultNotifierMock,
                        mExecutorMock,
                        mAmmTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new AmmRequestHandler(
                null, mStartStopStreamResultNotifierMock, mExecutorMock, mAmmTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on2stNullParameterConstructorMustThrowNullPointerException() {
        new AmmRequestHandler(
                mAvbInterfaceLinkStatusProviderMock, null, mExecutorMock, mAmmTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on3stNullParameterConstructorMustThrowNullPointerException() {
        new AmmRequestHandler(
                mAvbInterfaceLinkStatusProviderMock, null, mExecutorMock, mAmmTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on4stNullParameterConstructorMustThrowNullPointerException() {
        new AmmRequestHandler(
                mAvbInterfaceLinkStatusProviderMock,
                mStartStopStreamResultNotifierMock,
                null,
                mAmmTaskCreatorMock);
    }

    @Test(expected = NullPointerException.class)
    public void on5stNullParameterConstructorMustThrowNullPointerException() {
        new AmmRequestHandler(
                mAvbInterfaceLinkStatusProviderMock,
                mStartStopStreamResultNotifierMock,
                mExecutorMock,
                null);
    }

    @Test
    public void onEndPointStreamChangeActionEavbInterfaceDisconnectedStartStream() {
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);
        mAmmRequestHandler.onEndPointStreamChangeAction(0);

        verify(mStartStopStreamResultNotifierMock)
                .notifyStartResult(EStartStopStreamResult.USB_DISCONNECTED);
    }

    @Test
    public void onEndPointStreamChangeActionEavbInterfaceDisconnectedStopStream() {
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);
        mAmmRequestHandler.onEndPointStreamChangeAction(1);

        verify(mStartStopStreamResultNotifierMock)
                .notifyStopResult(EStartStopStreamResult.USB_DISCONNECTED);
    }

    @Test
    public void onEndPointStreamChangeActionStartStream() {
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);
        mAmmRequestHandler.onEndPointStreamChangeAction(0);

        verify(mExecutorMock).execute(mAmmTaskCreatorMock.create(EAmmRequest.START_STREAM));
    }

    @Test
    public void onEndPointStreamChangeActionStopStream() {
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);
        mAmmRequestHandler.onEndPointStreamChangeAction(1);

        verify(mExecutorMock).execute(mAmmTaskCreatorMock.create(EAmmRequest.STOP_STREAM));
    }
}
