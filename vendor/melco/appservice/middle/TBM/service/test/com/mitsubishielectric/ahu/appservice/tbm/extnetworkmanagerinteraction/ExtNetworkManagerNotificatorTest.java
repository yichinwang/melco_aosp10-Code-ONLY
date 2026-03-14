/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Collections;

import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_EXT_LINK_ENT_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_EXT_PATH_ENT_NAME;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTNETWORK_SERVICE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"MLog", })
@PrepareForTest({ExtNetworkManager.class, Entity.class})
public final class ExtNetworkManagerNotificatorTest {

    private ExtNetworkManager mExtNetworkManager = mock(ExtNetworkManager.class);
    private IEntityProcessor mEntityProcessor = mock(IEntityProcessor.class);
    private IEntityEventListener mEntityEventListener = mock(IEntityEventListener.class);
    private ITbmEntityController mTbmEntityController = mock(ITbmEntityController.class);

    private ExtNetworkManagerNotificator mNotificator;

    public ExtNetworkManagerNotificatorTest() {
        mNotificator = new ExtNetworkManagerNotificator(
                mExtNetworkManager,
                mEntityProcessor,
                mEntityEventListener,
                mTbmEntityController,
                USB_TBM_EXT_LINK_ENT_NAME,
                USB_TBM_EXT_PATH_ENT_NAME);
    }

    @Test
    public void testRegisterPlugin() {
        mNotificator.registerPlugin();
        verify(mExtNetworkManager, times(1)).registerPlugin(any(TbmNetworkPlugin.class));
    }

    @Test
    public void onPluginRegistered() throws RemoteException {
        // setup
        ArgumentCaptor<IExtNetworkPlugin> mArgCaptor = ArgumentCaptor.forClass(
                IExtNetworkPlugin.class);

        Entity entity = mock(Entity.class);
        when(mExtNetworkManager.getEntitiesByQuery(any())).thenReturn(Collections.singletonList(entity));

        mNotificator.registerPlugin();
        verify(mExtNetworkManager, times(1)).registerPlugin(mArgCaptor.capture());

        // actions
        final int anyInt = 123;
        final IExtNetworkControllerBinder mIExtNetworkControllerBinderMock = mock(
                IExtNetworkControllerBinder.class);
        mArgCaptor.getValue().onRegister(mIExtNetworkControllerBinderMock);

        verify(mTbmEntityController, times(1)).setBinder(any());
        verify(mEntityProcessor, times(1)).setBinder(any());

        verify(mExtNetworkManager, times(1)).registerEntityEventListener(eq(mEntityEventListener), any());

        verify(mEntityProcessor, times(1)).processEntities(any());
    }

    @Test
    public void onPluginRegisteredWithEmptyListEntity() throws RemoteException {
        // setup
        ArgumentCaptor<IExtNetworkPlugin> mArgCaptor = ArgumentCaptor.forClass(
                IExtNetworkPlugin.class);

        when(mExtNetworkManager.getEntitiesByQuery(any())).thenReturn(new ArrayList<>());

        mNotificator.registerPlugin();
        verify(mExtNetworkManager, times(1)).registerPlugin(mArgCaptor.capture());

        // actions
        final int anyInt = 123;
        final IExtNetworkControllerBinder mIExtNetworkControllerBinderMock = mock(
                IExtNetworkControllerBinder.class);
        mArgCaptor.getValue().onRegister(mIExtNetworkControllerBinderMock);

        verify(mTbmEntityController, times(1)).setBinder(any());
        verify(mEntityProcessor, times(1)).setBinder(any());

        verify(mExtNetworkManager, times(1)).registerEntityEventListener(eq(mEntityEventListener), any());

        verifyZeroInteractions(mEntityProcessor);
    }

    @Test
    public void onFwServiceRestartedWithoutRegisterPluginBefore() {
        final IBinder binder = new Binder();

        mNotificator.onFwServiceRestarted(EXTNETWORK_SERVICE, binder);

        verifyZeroInteractions(
                mExtNetworkManager, mEntityProcessor, mEntityEventListener, mTbmEntityController);
    }

    @Test
    public void onFwServiceRestartedWithRegisterPluginBefore() {
        final IBinder binder = new Binder();

        when(mExtNetworkManager.registerPlugin(any())).thenReturn(ResultCode.RC_OK.getCode());
        mNotificator.registerPlugin();
        reset(mExtNetworkManager);

        mNotificator.onFwServiceRestarted(EXTNETWORK_SERVICE, binder);
        verify(mExtNetworkManager, times(1)).registerPlugin(any(TbmNetworkPlugin.class));

        verifyNoMoreInteractions(mExtNetworkManager);
        verifyZeroInteractions(mEntityProcessor, mEntityEventListener, mTbmEntityController);
    }

    @Test
    public void onFwServiceRestartedWithRegisterPluginBeforeForAnotherService() {
        final IBinder binder = new Binder();

        //Init
        mNotificator.registerPlugin();
        reset(mExtNetworkManager);

        mNotificator.onFwServiceRestarted("", binder);
        verifyZeroInteractions(
                mExtNetworkManager, mEntityProcessor, mEntityEventListener, mTbmEntityController);
    }
}
