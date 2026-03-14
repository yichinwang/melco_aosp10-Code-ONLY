/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.remote;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.remote.drag.RemoteDragEvent;

/**
 * Created by kluzan on 10/8/15.
 *
 * @Modified by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class DragEventService extends Service {

    private final RemoteCallbackList <IDragEventConsumer> mConsumers = new RemoteCallbackList<>();

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    private final IDragEventService.Stub mBinder = new IDragEventService.Stub() {

        @Override
        public void onAppDrag(RemoteDragEvent event) {
            int broadcastCount = mConsumers.beginBroadcast();
            for (int i = 0; i < broadcastCount; i++) {
                try {
                    mConsumers.getBroadcastItem(i).onAppDrag(event);
                } catch (RemoteException e) {
                    // The RemoteCallbackList will take care of removing
                    // the dead object for us.
                }
            }
            mConsumers.finishBroadcast();
        }

        @Override
        public void registerConsumer(IDragEventConsumer iAppConsumer) throws RemoteException {
            mConsumers.register(iAppConsumer);
        }

        @Override
        public void unRegisterConsumer(IDragEventConsumer iAppConsumer) throws RemoteException {
            if (iAppConsumer != null) {
                mConsumers.unregister(iAppConsumer);
            } else {
                mConsumers.kill();
            }
        }

        @Override
        public void addFragmentToServiceDisplay(final int applicationId) throws RemoteException {
        }

        @Override
        public void removeFragmentFromServiceDisplay() {
        }

        @Override
        public void moveToNextFragmentOnServiceDisplay() throws RemoteException {
        }

        @Override
        public void moveToPrevFragmentOnServiceDisplay() throws RemoteException  {
        }
    };

}
