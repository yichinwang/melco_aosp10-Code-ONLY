/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.ens.Const.AVB_LINK_QUERY;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTNETWORK_SERVICE;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    AvbInterfaceEntityProvider.class,
    Entity.class,
    LinkEventHandler.class,
})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class EnsSubscriptionControlTest {
    @Before
    public void setUp() {
        suppress(method(MLog.class, "i"));
        suppress(method(MLog.class, "w"));
    }

    private EnsSubscriptionControl getUutEnsSubscriptionControlNormal() throws RemoteException {
        final IExtNetworkServiceBinder extNetworkServiceMock = mock(IExtNetworkServiceBinder.class);
        final ILinkEventListener linkEventListenerMock = mock(ILinkEventListener.class);
        final int givenErrorCode = ResultCode.RC_OK.getCode();

        when(extNetworkServiceMock.registerLinkEventListener(linkEventListenerMock, AVB_LINK_QUERY))
                .thenReturn(givenErrorCode);

        return new EnsSubscriptionControl(extNetworkServiceMock, linkEventListenerMock);
    }

    private EnsSubscriptionControl getUutEnsSubscriptionControlRemoteException()
            throws RemoteException {
        final IExtNetworkServiceBinder extNetworkServiceMock = mock(IExtNetworkServiceBinder.class);
        final ILinkEventListener linkEventListenerMock = mock(ILinkEventListener.class);

        when(extNetworkServiceMock.registerLinkEventListener(linkEventListenerMock, AVB_LINK_QUERY))
                .thenThrow(RemoteException.class);
        when(extNetworkServiceMock.unregisterLinkEventListener(linkEventListenerMock))
                .thenThrow(RemoteException.class);

        return new EnsSubscriptionControl(extNetworkServiceMock, linkEventListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void on_null_1st_parameter_constructor_must_throw_NullPointerException() {
        new EnsSubscriptionControl(null, mock(LinkEventHandler.class));
    }

    @Test(expected = NullPointerException.class)
    public void on_null_2nd_parameter_constructor_must_throw_NullPointerException() {
        new EnsSubscriptionControl(mock(IExtNetworkServiceBinder.class), null);
    }

    @Test
    public void must_return_success() throws RemoteException {
        final EnsSubscriptionControl uutEnsSubscriptionControl =
                getUutEnsSubscriptionControlNormal();

        assertTrue(uutEnsSubscriptionControl.subscribeEnsListener());
    }

    @Test
    public void must_return_fail_on_remote_exception() throws RemoteException {
        final EnsSubscriptionControl uutEnsSubscriptionControl =
                getUutEnsSubscriptionControlRemoteException();

        assertFalse(uutEnsSubscriptionControl.subscribeEnsListener());
    }

    @Test
    public void must_be_successfully_executed() throws RemoteException {
        getUutEnsSubscriptionControlNormal().unsubscribeEnsListener();
    }

    @Test
    public void must_be_successfully_executed_on_remote_exception() throws RemoteException {
        getUutEnsSubscriptionControlRemoteException().unsubscribeEnsListener();
    }

    @Test
    public void must_resubscribe_if_ens_rebooted() throws RemoteException {
        final EnsSubscriptionControl uutEnsSubscriptionControl =
                getUutEnsSubscriptionControlNormal();

        uutEnsSubscriptionControl.subscribeEnsListener();

        uutEnsSubscriptionControl.onEfwServiceRestarted(EXTNETWORK_SERVICE, mock(IBinder.class));

        assertTrue(uutEnsSubscriptionControl.subscribeEnsListener());
    }

    @Test
    public void must_not_resubscribe_if_ens_already_subscribed() throws RemoteException {
        final EnsSubscriptionControl uutEnsSubscriptionControl =
                getUutEnsSubscriptionControlNormal();

        uutEnsSubscriptionControl.onEfwServiceRestarted(EXTNETWORK_SERVICE, mock(IBinder.class));

        assertTrue(uutEnsSubscriptionControl.subscribeEnsListener());
    }

    @Test
    public void must_not_resubscribe_if_another_service_name() throws RemoteException {
        final EnsSubscriptionControl uutEnsSubscriptionControl =
                getUutEnsSubscriptionControlNormal();

        uutEnsSubscriptionControl.subscribeEnsListener();

        uutEnsSubscriptionControl.onEfwServiceRestarted(AUDIO_MODE_SERVICE, mock(IBinder.class));

        assertTrue(uutEnsSubscriptionControl.subscribeEnsListener());
    }
}
