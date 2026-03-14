/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_PATHNODE_ENTITY_NAME;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import android.os.ParcelUuid;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.verification.VerificationMode;

import java.util.Collections;
import java.util.UUID;

@RunWith(MockitoJUnitRunner.class)
public final class TbmEntityControllerTest {

    @Mock
    private IResultCallback mResultCallback;

    @Mock
    private IExtNetworkControllerBinder mExtNetworkControllerBinder;

    @Mock
    private ExtNetworkManager mNetworkManager;

    @Mock
    private Entity mPathnode;

    private ITbmEntityController mController;

    private final static VerificationMode ONCE = times(1);

    @Before
    public void setUp() {
        Mockito.when(mNetworkManager.getEntitiesByQuery(any()))
                .thenReturn(Collections.singletonList(mPathnode));
        mController = new TbmEntityController(mNetworkManager, USB_TBM_PATHNODE_ENTITY_NAME,
                mResultCallback);
    }

    @Test
    public void testSetEntityAvailableWithPostponedSetBinder() throws RemoteException {
        mController.setEntityAvailable(true);
        Mockito.verifyZeroInteractions(mExtNetworkControllerBinder);

        mController.setBinder(mExtNetworkControllerBinder);
        Mockito.verify(mExtNetworkControllerBinder, ONCE)
                .setAvailable(mPathnode.getId(), true, mResultCallback);
    }

    @Test
    public void testSetEntityAvailableEntityIsPresent() throws RemoteException {
        mController.setBinder(mExtNetworkControllerBinder);
        Mockito.verifyZeroInteractions(mExtNetworkControllerBinder);

        mController.setEntityAvailable(false);
        Mockito.verifyZeroInteractions(mExtNetworkControllerBinder);
        mController.setEntityAvailable(true);
        Mockito.verify(mExtNetworkControllerBinder, ONCE)
                .setAvailable(mPathnode.getId(), true, mResultCallback);

        mController.setBinder(mExtNetworkControllerBinder);
        Mockito.verifyNoMoreInteractions(mExtNetworkControllerBinder);
    }

    @Test
    public void testSetEntityAvailableEntityIsAbsent() {
        Mockito.when(mNetworkManager.getEntitiesByQuery(any()))
                .thenReturn(Collections.emptyList());

        mController.setBinder(mExtNetworkControllerBinder);
        mController.setEntityAvailable(true);
        Mockito.verifyZeroInteractions(mExtNetworkControllerBinder);
    }

    @Test
    public void testSetEntityAvailableRemoteException() throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(mExtNetworkControllerBinder)
                .setAvailable(any(), anyBoolean(), any());

        mController.setBinder(mExtNetworkControllerBinder);
        mController.setEntityAvailable(true);
        Mockito.verify(mExtNetworkControllerBinder, ONCE)
                .setAvailable(mPathnode.getId(), true, mResultCallback);
    }
}
