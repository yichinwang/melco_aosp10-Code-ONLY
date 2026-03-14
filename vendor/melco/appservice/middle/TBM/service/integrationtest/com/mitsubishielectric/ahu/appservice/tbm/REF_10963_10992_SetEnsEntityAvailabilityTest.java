/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import android.os.ParcelUuid;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmNetworkPlugin;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class REF_10963_10992_SetEnsEntityAvailabilityTest extends TbmEnvironment {

    @Mock private IExtNetworkControllerBinder mExtNetworkControllerBinder;

    @Mock private ParcelUuid mPathId;
    @Mock private ParcelUuid mLinkId;
    @Mock private Entity mPathEntity;
    @Mock private Entity mLinkEntity;

    private ICpuComServiceListener mTbmNotificationHandler;
    private List<Entity> mEntities;

    @Override
    public void setExternalInteractions() throws Exception {
        setVehicle(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        notifyAppStartWithDelay(100);
        setUpEns();

        Mockito.doAnswer(invocation -> {
            mTbmNotificationHandler = invocation.getArgument(1);
            mTbmNotificationHandler.onReceiveCmd(getSignalStrengthCmd(true));
            return null;
        }).when(mCpuComService).subscribeListCB(anyList(), any(ICpuComServiceListener.class));
    }

    @Test
    public void testSwitchEnsEntityAvailability() throws RemoteException {
        waitNotifyStartComplete();

        int registeredEntities = 0;
        for (Entity entity : mEntities) {
            if (entity != mPathEntity && entity != mLinkEntity) {
                verify(mExtNetworkControllerBinder).addTopEntity(
                        eq(entity),
                        anyList(),
                        any(),
                        any());
                registeredEntities++;
            }
        }
        assertEquals(2, registeredEntities);

        Entity pathNode = mEntities.stream()
                .filter(e -> e.getType() == Entity.EntityType.PATHNODE)
                .findFirst().orElse(null);
        assertNotNull(pathNode);

        mTbmNotificationHandler.onReceiveCmd(getSignalStrengthCmd(false));
        verify(mExtNetworkControllerBinder).setAvailable(
                eq(pathNode.getId()),
                eq(false),
                any());
        verifyNoMoreInteractions(mExtNetworkControllerBinder);

        mTbmNotificationHandler.onReceiveCmd(getSignalStrengthCmd(true));
        verify(mExtNetworkControllerBinder).setAvailable(
                eq(pathNode.getId()),
                eq(true),
                any());
        verifyNoMoreInteractions(mExtNetworkControllerBinder);

        clearInvocations(mExtNetworkControllerBinder);
        mVpsAdapter.onAppStop();
        verify(mExtNetworkControllerBinder).setAvailable(
                eq(pathNode.getId()),
                eq(false),
                any());
        verifyNoMoreInteractions(mExtNetworkControllerBinder);
    }

    private void setUpEntities() {
        when(mPathEntity.getType()).thenReturn(Entity.EntityType.PATH);
        when(mPathEntity.getName()).thenReturn("tbm_path");
        when(mPathEntity.getId()).thenReturn(mPathId);

        when(mLinkEntity.getType()).thenReturn(Entity.EntityType.LINK);
        when(mLinkEntity.getName()).thenReturn("tbm_link");
        when(mLinkEntity.getId()).thenReturn(mLinkId);

        mEntities = new ArrayList<>();
        mEntities.add(mPathEntity);
        mEntities.add(mLinkEntity);
    }

    private void setUpEns() throws RemoteException {
        setUpEntities();

        doAnswer(invocation -> {
            Entity entity = invocation.getArgument(0);
            mEntities.add(entity);
            return null;
        }).when(mExtNetworkControllerBinder).addTopEntity(
                any(Entity.class),
                anyList(),
                any(IEntityController.class),
                any(IResultCallback.class));

        doAnswer(invocation -> {
            TbmNetworkPlugin plugin = invocation.getArgument(0);
            plugin.onRegister(mExtNetworkControllerBinder);
            return ResultCode.RC_OK.getCode();
        }).when(mExtNetworkService).registerPlugin(any(TbmNetworkPlugin.class));

        doAnswer(invocation -> {
            // Compare IDs by reference because we don't have real ParcelUuid object anyway
            mEntities.stream()
                    .filter(e -> e.getId() == invocation.getArgument(0))
                    .findFirst()
                    .ifPresent(e -> e.setAvailable(invocation.getArgument(1)));
            return null;
        }).when(mExtNetworkControllerBinder).setAvailable(
                any(),
                anyBoolean(),
                any());

        doAnswer(invocation -> {
            List<Entity> resultList;
            EntityQuery query = invocation.getArgument(0);
            String queryString = query.toString();
            if (queryString.contains("usb_tbm_plugin_pathnode")) {
                Entity tbmPathnode = mEntities.stream()
                        .filter(e -> "usb_tbm_plugin_pathnode".equals(e.getName()))
                        .findFirst()
                        .orElse(null);
                if (tbmPathnode != null) {
                    resultList = Collections.singletonList(tbmPathnode);
                } else {
                    resultList = Collections.emptyList();
                }
            } else {
                resultList = Arrays.asList(mLinkEntity, mPathEntity);
            }
            return resultList;
        }).when(mExtNetworkService).getEntitiesByQuery(any());

        doAnswer(invocation -> {
            ParcelUuid uuid = invocation.getArgument(0);
            Entity result = null;
            if (uuid == mPathId) {
                result = mPathEntity;
            } else if (uuid == mLinkId) {
                result = mLinkEntity;
            }
            return result;
        }).when(mExtNetworkService).getEntity(any(ParcelUuid.class));

        ExtNetworkManager.setBinder(mEnsBinder);
    }

    private CpuCommand getSignalStrengthCmd(boolean isActive) {
        CpuCommand signalCmd = new CpuCommand(0x40, 0x81, new byte[17]);
        signalCmd.data[10] = (byte) (isActive ? 5 : 0);
        return signalCmd;
    }
}
