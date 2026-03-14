/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ENMN_ADD_ENTITY_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ADD_ENTITY_CB;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ADD_ENTITY_TIMEOUT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ADD_TOP_ENTITY;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_CONTROLLER_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ENTITY_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;
import static com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction.TbmPluginConstants.NET_CAPABILITY_TCU;

import android.net.NetworkCapabilities;
import android.os.ConditionVariable;
import android.os.ParcelUuid;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class TbmEntityProcessor implements IEntityProcessor {

    private static final long ADD_ENTITY_TIMEOUT_MS = 500;
    private final IEntityController mEntityController;
    private final String mTbmPathnodeName;
    private final String mTbmPathName;
    private final IResultCallback mResultCallback;
    private final ExtNetworkManager mExtNetworkManager;
    private final ITbmCellularStatusProvider mTbmCellularStatusProvider;
    private IExtNetworkControllerBinder mExtNetworkControllerBinder;
    private ParcelUuid mTbmLinkId;
    private Entity mTbmPluginPathNode;
    private Entity mTbmPluginPath;

    public TbmEntityProcessor(ExtNetworkManager manager, String tbmPathnode, String tbmPath,
            IEntityController entityController, IResultCallback resultCallback,
            ITbmCellularStatusProvider tbmCellularStatusProvider) {
        Objects.requireNonNull(entityController, "TBM.TbmEntityProcessor: " +
                               "IEntityController shouldn't be null");
        Objects.requireNonNull(resultCallback, "TBM.TbmEntityProcessor: " +
                               "IResultCallback shouldn't be null");
        mExtNetworkManager = manager;
        mTbmPathnodeName = tbmPathnode;
        mTbmPathName = tbmPath;
        mEntityController = entityController;
        mResultCallback = resultCallback;
        mTbmCellularStatusProvider = tbmCellularStatusProvider;
    }

    @Override
    public synchronized void processEntities(ParcelUuid id) {
        if (mExtNetworkControllerBinder != null) {
            Entity entity = mExtNetworkManager.getEntity(id);
            if (entity != null) {
                if (entity.getType() == Entity.EntityType.LINK) {
                    mTbmLinkId = entity.getId();
                    mTbmPluginPathNode = new Entity(entity, Entity.EntityType.PATHNODE);
                    mTbmPluginPathNode.setName(mTbmPathnodeName);
                }
                if (entity.getType() == Entity.EntityType.PATH) {
                    mTbmPluginPath = new Entity(entity, Entity.EntityType.PATH);
                    mTbmPluginPath.setName(mTbmPathName);
                    mTbmPluginPath.setExtraData(Constants.ExtraData.NETWORK_CAPABILITY,
                            getTbmCellularNetworkCapabilities());
                }
                addTbmEntitiesIfReady();
            } else {
                MLog.w(TBM_FUNCTION_ID, TBM_EXNTM_ENTITY_NOT_FOUND);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, TBM_EXNTM_CONTROLLER_IS_NULL);
        }
    }

    @Override
    public void setBinder(IExtNetworkControllerBinder binder) {
        mExtNetworkControllerBinder = binder;
    }

    private void addTbmEntitiesIfReady() {
        if (mTbmPluginPathNode != null && mTbmPluginPath != null) {
            boolean tbmCellularAvailability = mTbmCellularStatusProvider.isTbmCellularAvailable();
            mTbmPluginPathNode.setAvailable(tbmCellularAvailability);
            mTbmPluginPath.setAvailable(tbmCellularAvailability);
            addEntity(mTbmPluginPathNode, Collections.singletonList(mTbmLinkId));
            addEntity(mTbmPluginPath, Collections.singletonList(mTbmPluginPathNode.getId()));
            mTbmLinkId = null;
            mTbmPluginPathNode = null;
            mTbmPluginPath = null;
        }
    }

    private String getTbmCellularNetworkCapabilities() {
        long caps = (1L << NetworkCapabilities.NET_CAPABILITY_INTERNET)
                | (1L << NET_CAPABILITY_TCU);
        return Long.toString(caps);
    }

    private void addEntity(Entity entity, List<ParcelUuid> lowerIds) {
        try {
            MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ADD_TOP_ENTITY, entity.toString());
            ConditionVariable condVar = new ConditionVariable();
            IResultCallback waitingCallback = new IResultCallback.Stub() {
                @Override
                public void onFinish(int code, String msg) {
                    MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ADD_ENTITY_CB,
                            ResultCode.getStringRepresentationFor(code));
                    condVar.open();
                }
            };
            mExtNetworkControllerBinder.addTopEntity(entity, lowerIds,
                    mEntityController, waitingCallback);
            if (!condVar.block(ADD_ENTITY_TIMEOUT_MS)) {
                MLog.w(TBM_FUNCTION_ID, TBM_EXNTM_ADD_ENTITY_TIMEOUT);
            }
        } catch (RemoteException e) {
            logException(ENMN_ADD_ENTITY_REMOTE_EXCEPTION, e);
        }
    }
}
