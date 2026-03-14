/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.defaultConstructorIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Optional;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    LinkStatusNotificator.class,
    LinkEventHandler.class,
    EndPointServiceLog.class,
    Binder.class,
    Entity.class
})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class LinkStatusNotificatorTest {
    @Mock private IAvbInterfaceEntityProvider mockAvbInterfaceEntityProvider;
    @Mock private IExtNetworkServiceBinder mEsnMock;
    @Mock private Entity mockEntity;
    @Mock private IExtNetworkControllerBinder mEsnControlBinerMock;
    @Captor private ArgumentCaptor<IExtNetworkPlugin> argumentCaptor;
    private IExtNetworkPlugin mPlugin;
    private ParcelUuid mUuid = new ParcelUuid(UUID.randomUUID());
    private LinkStatusNotificator statusNotificator;

    @Before
    public void init() throws RemoteException {
        suppress(defaultConstructorIn(Binder.class));
        suppress(constructor(Binder.class, String.class));
        PowerMockito.suppress(PowerMockito.method(MLog.class, "printLog"));

        final Optional<Entity> givenEntityOpt = Optional.of(mockEntity);
        when(mockAvbInterfaceEntityProvider.getEavbEntity()).thenReturn(givenEntityOpt);
        when(mockEntity.getId()).thenReturn(mUuid);

        statusNotificator = new LinkStatusNotificator(mockAvbInterfaceEntityProvider, mEsnMock);
        verify(mEsnMock).registerPlugin(argumentCaptor.capture());
        mPlugin = argumentCaptor.getValue();
        mPlugin.onRegister(mEsnControlBinerMock);
    }

    @Test
    public void registerEnsPluginFailedTest() {
        doThrow(new RemoteException()).when(mEsnMock);
        statusNotificator = new LinkStatusNotificator(mockAvbInterfaceEntityProvider, mEsnMock);
    }

    @Test
    public void notifyLinkStatus() throws Exception {
        statusNotificator.notifyLinkStatus(true);
        verify(mEsnControlBinerMock).setAvailable(mUuid, true, null);
    }

    @Test
    public void notifyLinkStatus_REMOTE_EXCEPTION() throws Exception {
        doThrow(new RemoteException())
                .when(mEsnControlBinerMock)
                .setAvailable(any(ParcelUuid.class), anyBoolean(), any());
        statusNotificator.notifyLinkStatus(true);
        verify(mEsnControlBinerMock).setAvailable(any(ParcelUuid.class), eq(true), eq(null));
    }

    @Test
    public void ensRestartTest() throws RemoteException {
        statusNotificator.onEfwServiceRestarted(Const.EXTNETWORK_SERVICE, mock(IBinder.class));
        verify(mEsnMock, times(2)).registerPlugin(any(IExtNetworkPlugin.class));
    }

    @Test
    public void restartOtherEfwServiceTest() throws RemoteException {
        final String FW_SERVICE_NAME = "other efw service";
        statusNotificator.onEfwServiceRestarted(FW_SERVICE_NAME, mock(IBinder.class));
        verifyNoMoreInteractions(mEsnMock);
    }
}
