/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ENMN_SET_ENTITY_AVAILABLE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_SET_ENTITY_AVAILABLE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import java.util.List;

public final class TbmEntityController implements ITbmEntityController {

    private final ExtNetworkManager mExtNetworkManager;
    private final String mTbmPathnodeName;
    private final IResultCallback mResultCallback;
    private IExtNetworkControllerBinder mExtNetworkControllerBinder;
    private boolean mAvailable = false;
    private boolean mWasSet = false;

    public TbmEntityController(ExtNetworkManager manager, String tbmPathnode,
            IResultCallback resultCallback) {
        mExtNetworkManager = manager;
        mTbmPathnodeName = tbmPathnode;
        mResultCallback = resultCallback;
    }

    @Override
    public synchronized void setEntityAvailable(boolean available) {
        mAvailable = available;
        mWasSet = true;
        if (mExtNetworkControllerBinder != null) {
            List<Entity> entities = mExtNetworkManager.getEntitiesByQuery(
                    new EntityQuery().eqName(mTbmPathnodeName));
            if (!entities.isEmpty()) {
                Entity tbmPathnode = entities.iterator().next();
                if (tbmPathnode.isAvailable() != available) {
                    final String logData = String.format(
                            "'%b', uuid: '%s', mExtNetworkControllerBinder: '%s'",
                            available, tbmPathnode.getId(), mExtNetworkControllerBinder);
                    MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_SET_ENTITY_AVAILABLE, logData);
                    try {
                        mExtNetworkControllerBinder.setAvailable(tbmPathnode.getId(),
                                available, mResultCallback);
                    } catch (RemoteException e) {
                        logException(ENMN_SET_ENTITY_AVAILABLE_REMOTE_EXCEPTION, e);
                    }
                }
            }
        }
    }

    @Override
    public void setBinder(IExtNetworkControllerBinder binder) {
        if (mExtNetworkControllerBinder == null) {
            mExtNetworkControllerBinder = binder;
            if (mWasSet) {
                setEntityAvailable(mAvailable);
            }
        }
    }
}
