/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.environment;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.SYNC_MODEM_FLAGS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.ModemFlag;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.ModemFlag.fromSyncFlagString;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;

import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockControllerBinder extends ExtNetworkControllerBinderAdapter {

    private static final List<String> MODEM_CTRL_FLAGS =
            Arrays.asList(
                    Constants.ExtraDataFlags.SYNC_MODEM_FLAGS,
                    Constants.ExtraDataFlags.MODEM_CTL_DTR,
                    Constants.ExtraDataFlags.MODEM_CTL_RTS,
                    Constants.ExtraDataFlags.MODEM_CTL_CAR,
                    Constants.ExtraDataFlags.MODEM_CTL_DSR);

    private MockServiceBinder mServiceBinder;
    private IEntityController mTargetEntityController;
    private Entity mTargetEntity;
    private final List<Entity> mEntities = new ArrayList<>();

    public MockControllerBinder(MockServiceBinder serviceBinder) {
        mServiceBinder = serviceBinder;
        mServiceBinder.setControllerBinder(this);
    }

    public void setTargetEntityController(IEntityController entityController) {
        mTargetEntityController = entityController;
    }

    public void setTargetEntity(Entity targetEntity) {
        mTargetEntity = targetEntity;
    }

    @Override
    public void setFlag(ParcelUuid uuid, String key, boolean value, IResultCallback cb) {
        boolean status = false;
        try {
            status = mTargetEntityController.requestSetFlag(uuid, key, value);
        } catch (RemoteException e) {
            // nop
        }

        if (status) {
            mTargetEntity.setFlag(key, value);
            try {
                cb.onFinish(RC_OK.getCode(), "setFlag ok");
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        } else {
            try {
                cb.onFinish(ResultCode.RC_ERROR.getCode(), "setFlag fail");
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void setExtraData(ParcelUuid uuid, String key, String value, IResultCallback cb) {
        boolean status = false;
        try {
            status = mTargetEntityController.requestSetExtraData(uuid, key, value);
        } catch (RemoteException e) {
            // nop
        }
        if (status) {
            mTargetEntity.setExtraData(key, value);
        }
    }

    @Override
    public void setAvailable(ParcelUuid uuid, boolean available, IResultCallback cb) {
        boolean status = false;
        try {
            status = mTargetEntityController.requestSetAvailable(uuid, available);
        } catch (RemoteException e) {
            // nop
        }
        if (status) {
            mTargetEntity.setAvailable(available);
        }
    }

    @Override
    public int setExtraDataWithoutRequest(ParcelUuid uuid, String key, String value) {
        mTargetEntity.setExtraData(key, value);
        return RC_OK.getCode();
    }

    @Override
    public void changeModemControlFlag(
            String ttyPath, String flagName, boolean flagValue, IResultCallback callback) {
        try {
            callback.onFinish(RC_OK.getCode(), "change ok");
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void getModemControlFlags(String ttyPath, IResultCallback callback) {
        List<Constants.Ppp.ModemFlag> flags = fromSyncFlagString(SYNC_MODEM_FLAGS);
        int numericFlag = 0;
        for (ModemFlag modemFlag : flags) {
            numericFlag |= modemFlag.getMask();
        }
        try {
            callback.onFinish(RC_OK.getCode(), String.valueOf(numericFlag));
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int setFlagWithoutRequest(ParcelUuid parcelUuid, String s, boolean b) {
        mTargetEntity.setFlag(s, b);
        return 0;
    }

    @Override
    public IExtNetworkServiceBinder getService() {
        return mServiceBinder;
    }

    @Override
    public void addEntity(
            Entity entity, IEntityController iEntityController, IResultCallback iResultCallback) {
        mEntities.add(entity);
        try {
            iResultCallback.onFinish(RC_OK.getCode(), "");
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addTopEntity(
            Entity entity,
            List<ParcelUuid> list,
            IEntityController iEntityController,
            IResultCallback iResultCallback) {
        addEntity(entity, iEntityController, iResultCallback);
    }

    public List<Entity> getEntities() {
        return mEntities;
    }
}
