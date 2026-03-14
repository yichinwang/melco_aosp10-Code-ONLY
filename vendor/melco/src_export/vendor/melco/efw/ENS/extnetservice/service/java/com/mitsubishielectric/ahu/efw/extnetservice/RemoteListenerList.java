/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.RemoteListenerList.GENERATE_EVENT;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.Handler;
import android.os.IInterface;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;

/** Class list of listeners and generate event */
public class RemoteListenerList<T extends IInterface> {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(RemoteListenerList.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    /** List of {@link T}s. EntityQueries for filtering are stored as cookies of listeners. */
    private RemoteCallbackList<T> mRemoteListener = new RemoteCallbackList<>();

    /** Handler to handle events in a separate thread */
    private final Handler mHandler = new Handler();

    /**
     * Registers listener for "Entity state changed" events.
     *
     * @param listener is entity event listener.
     * @param filter   is a filter for events to be listen. If filter is null then listener will be
     *                 notified about all events.
     * @return {@link ResultCode#RC_OK) in case of success.
     */
    public ResultCode registerListener(@NonNull T listener, @Nullable EntityQuery filter) {
        ResultCode resultCode;
        if (filter == null) {
            filter = new EntityQuery();
        }
        if (mRemoteListener.register(listener, filter)) {
            resultCode = ResultCode.RC_OK;
        } else {
            resultCode = ResultCode.RC_ERROR;
        }
        return resultCode;
    }

    /** Unregisters listener for "Entity state changed" events. */
    public ResultCode unregisterListener(@NonNull T listener) {
        ResultCode resultCode;
        if (mRemoteListener.unregister(listener)) {
            resultCode = ResultCode.RC_OK;
        } else {
            resultCode = ResultCode.RC_ERROR;
        }
        return resultCode;
    }

    /**
     * Apply consumer action for all listeners. Method is used for notifying listeners about event.
     */
    public void generateEvent(Entity entity, @NonNull OnRemoteConsumer<T> c) {
        mHandler.post(
                () -> {
                    int listenersNumber = mRemoteListener.beginBroadcast();
                    for (int i = 0; i < listenersNumber; i++) {
                        EntityQuery query = (EntityQuery) mRemoteListener.getBroadcastCookie(i);
                        if (entity == null || query == null || query.eval(entity)) {
                            try {
                                c.apply(mRemoteListener.getBroadcastItem(i));
                            } catch (RemoteException e) {
                                String errorMsg = "error generateEvent remote exception";
                                mLogger.e(errorMsg, e);
                                mLogWrapper.i(GENERATE_EVENT, errorMsg).write();
                            } catch (Exception e) {
                                String errorMsg = "error generateEvent non-remote exception";
                                mLogger.e(errorMsg, e);
                                mLogWrapper.i(GENERATE_EVENT, errorMsg).write();
                            }
                        }
                    }
                    mRemoteListener.finishBroadcast();
                });
    }
}
