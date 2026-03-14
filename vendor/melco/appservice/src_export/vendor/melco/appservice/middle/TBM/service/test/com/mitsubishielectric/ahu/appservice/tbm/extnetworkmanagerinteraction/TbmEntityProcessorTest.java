/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_PATHNODE_ENTITY_NAME;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.USB_TBM_PATH_ENTITY_NAME;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import android.os.ParcelUuid;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class TbmEntityProcessorTest {
    @Mock
    private IEntityController mEntityController;

    @Mock
    private IResultCallback mResultCallback;

    @Mock
    private IExtNetworkControllerBinder mBinder;

    @Mock
    private ExtNetworkManager mNetworkManager;

    @Mock
    private Entity mLinkEntity;

    @Mock
    private Entity mPathNodeEntity;

    @Mock
    private ParcelUuid mPathNodeId;

    @Mock
    private Entity mPathEntity;

    @Mock
    private ParcelUuid mPathId;

    @Mock
    private ITbmCellularStatusProvider mTbmCellularStatusProvider;

    private IEntityProcessor mEntityProcessor;


    @Before
    public void setUp() {
        Mockito.when(mLinkEntity.getType()).thenReturn(Entity.EntityType.LINK);
        Mockito.when(mNetworkManager.getEntity(mLinkEntity.getId())).thenReturn(mLinkEntity);
        Mockito.when(mPathNodeEntity.getType()).thenReturn(Entity.EntityType.PATHNODE);
        Mockito.when(mPathNodeEntity.getId()).thenReturn(mPathNodeId);
        Mockito.when(mNetworkManager.getEntity(mPathNodeEntity.getId()))
                .thenReturn(mPathNodeEntity);
        Mockito.when(mPathEntity.getType()).thenReturn(Entity.EntityType.PATH);
        Mockito.when(mPathEntity.getId()).thenReturn(mPathId);
        Mockito.when(mNetworkManager.getEntity(mPathEntity.getId())).thenReturn(mPathEntity);
        mEntityProcessor = new TbmEntityProcessor(mNetworkManager, USB_TBM_PATHNODE_ENTITY_NAME,
                USB_TBM_PATH_ENTITY_NAME, mEntityController, mResultCallback,
                mTbmCellularStatusProvider);
        mEntityProcessor.setBinder(mBinder);
    }

    @Test
    public void testProcessEntitiesSuccessful() throws RemoteException {
        mEntityProcessor.processEntities(mLinkEntity.getId());
        mEntityProcessor.processEntities(mPathEntity.getId());
        Mockito.verify(mBinder, times(2)).addTopEntity(
                any(Entity.class), any(), eq(mEntityController), any(IResultCallback.class));
    }

    @Test
    public void testProcessEntitiesEntityNotFound() {
        Mockito.when(mNetworkManager.getEntity(mLinkEntity.getId())).thenReturn(null);
        mEntityProcessor.processEntities(mLinkEntity.getId());
        Mockito.verifyZeroInteractions(mBinder);
    }

    @Test
    public void testProcessEntitiesNullControllerBinder() {
        mEntityProcessor.setBinder(null);
        mEntityProcessor.processEntities(mLinkEntity.getId());
        Mockito.verifyZeroInteractions(mBinder);
    }

    @Test
    public void testProcessEntitiesInvalidEntityType() {
        mEntityProcessor.processEntities(mPathNodeEntity.getId());
        mEntityProcessor.processEntities(mLinkEntity.getId());
        mEntityProcessor.processEntities(mPathNodeEntity.getId());
        Mockito.verifyZeroInteractions(mBinder);
    }

    @Test
    public void testProcessEntitiesRemoteExceptionInController() throws RemoteException {
        Mockito.doThrow(RemoteException.class).when(mBinder).addTopEntity(
                any(Entity.class), any(), eq(mEntityController), any(IResultCallback.class));
        mEntityProcessor.processEntities(mLinkEntity.getId());
        mEntityProcessor.processEntities(mPathEntity.getId());
        Mockito.verify(mBinder, times(2)).addTopEntity(
                any(Entity.class), any(), eq(mEntityController), any(IResultCallback.class));
    }
}
