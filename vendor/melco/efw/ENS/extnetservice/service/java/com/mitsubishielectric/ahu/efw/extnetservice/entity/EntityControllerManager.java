/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.entity;

import android.annotation.NonNull;
import android.os.DeadObjectException;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

/**
 * Simple wrapper for IEntityController. It uses simple approach to make all request and return
 * result code which can be simply analysed by EntityManager.
 */
public class EntityControllerManager {

    /** IEntityController instance. */
    private static IEntityController mController;

    /**
     * Single instance of EntityController. EntityControllerManager should not be created for each
     * real controller and we can use one manager for interaction with all controllers. It saves
     * time and memory.
     */
    private static EntityControllerManager sInstance;

    /** Set controller instance to manager. */
    public static synchronized void setBinder(IEntityController binder) {
        mController = binder;
    }

    /** Get instance of EntityControllerManager. */
    public static synchronized EntityControllerManager getInstance() {
        if (sInstance == null) {
            sInstance = new EntityControllerManager();
        }
        return sInstance;
    }

    /**
     * Calls {@link IEntityController#requestSetAvailable(ParcelUuid, boolean)}.
     *
     * @return ResultCode according to the status of call. {@link ResultCode#RC_OK} is returned if
     *     response from controller is positive otherwise see {@link ResultCode} documentation. Also
     *     result from controller can be ignored in case if available value is false and set value
     *     action is requested by lower entity.
     */
    public ResultCode setAvailable(ParcelUuid id, boolean available, RequestType type) {
        ResultCode rc;
        if (RequestType.LOWER_REQUEST == type) {
            if (!available) {
                rc = ResultCode.RC_OK;
            } else {
                rc = invoke(b -> b.requestSetAvailable(id, available));
            }
        } else {
            rc = invoke(b -> b.requestSetAvailable(id, available));
        }
        return rc;
    }

    /**
     * Calls {@link IEntityController#requestSetExtraData(ParcelUuid, String, String)}
     *
     * @return ResultCode according to the status of call. {@link ResultCode#RC_OK} is returned if
     *     response from controller is positive otherwise see {@link ResultCode} documentation.
     */
    public ResultCode setExtraData(ParcelUuid id, @NonNull String key, @NonNull String value) {
        return invoke(c -> c.requestSetExtraData(id, key, value));
    }

    /**
     * Calls {@link IEntityController#requestSetFlag(ParcelUuid, String, boolean)}
     *
     * @return ResultCode according to the status of call. {@link ResultCode#RC_OK} is returned if
     *     response from controller is positive otherwise see {@link ResultCode} documentation.
     */
    public ResultCode setFlag(ParcelUuid id, @NonNull String flag, boolean addNotRemove) {
        return invoke(c -> c.requestSetFlag(id, flag, addNotRemove));
    }

    /**
     * Calls {@link IEntityController#requestRemove(ParcelUuid)}}.
     *
     * @return ResultCode according to the status of call. {@link ResultCode#RC_OK} is returned if
     *     response from controller is positive otherwise see {@link ResultCode} documentation. Also
     *     result from controller can be ignored in case if remove is requested by lower entity.
     */
    public ResultCode remove(ParcelUuid id, RequestType type) {
        ResultCode rc;
        if (RequestType.LOWER_REQUEST == type) {
            rc = ResultCode.RC_OK;
        } else {
            rc = invoke(b -> b.requestRemove(id));
        }
        return rc;
    }

    /**
     * Wrap call to the controller.
     *
     * @return status of call.
     */
    @NonNull
    private static ResultCode invoke(@NonNull BinderInvoker b) {
        ResultCode result = ResultCode.RC_BINDER_IS_NULL;
        if (mController != null) {
            try {
                result =
                        b.callBinder(mController)
                                ? ResultCode.RC_OK
                                : ResultCode.RC_REJECTED_BY_CONTROLLER;
            } catch (DeadObjectException doe) {
                result = ResultCode.RC_BINDER_IS_DEAD;
            } catch (RemoteException re) {
                result = ResultCode.RC_REMOTE_EXCEPTION;
            }
        }
        return result;
    }

    /** Wrapper for binder method invocation. */
    @FunctionalInterface
    private interface BinderInvoker {
        boolean callBinder(IEntityController controller) throws RemoteException;
    }
}
