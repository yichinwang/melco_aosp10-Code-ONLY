package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.os.Handler;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.CallbackManager;
import com.mitsubishielectric.ahu.efw.cms.IRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.IUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class MockCallbackManager extends CallbackManager {

    private static final CmsContext mContext = new CmsContext() {
        @Override
        public boolean isRejectStateMachineRequest() {
            return false;
        }
    };

    public MockCallbackManager() {
        super(mContext, new EmptyCallbackList(), new EmptyUsbPortChangeCallbackList(),
                Mockito.mock(Handler.class));
    }

    private static class EmptyCallbackList implements IRemoteCallbackList {

        List<IConnectionManagementServiceListener> mListenersStorage = new ArrayList<>();

        @Override
        public void registerListener(@NonNull IConnectionManagementServiceListener listener) {
            mListenersStorage.add(listener);
        }

        @Override
        public void unregisterListener(@NonNull IConnectionManagementServiceListener listener) {
            mListenersStorage.remove(listener);
        }

        @Override
        public void broadcast(@NonNull Consumer c) {
            try {
                for (int i = 0; i < mListenersStorage.size(); ++i) {
                    c.accept(mListenersStorage.get(i));
                }
            } catch (RemoteException e) {
                throw new NumberFormatException();
            }
        }

        @Override
        public int getRegisteredCallbackCount() {
            return mListenersStorage.size();
        }

        @Override
        public void kill() {
            mListenersStorage.clear();
        }
    }

    private static class EmptyUsbPortChangeCallbackList implements IUsbPortChangeCallbackList {

        List<IUsbPortChangeCallback> mListenersStorage = new ArrayList<>();

        @Override
        public boolean registerUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback) {
            return mListenersStorage.add(callback);
        }

        @Override
        public boolean unregisterUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback) {
            return mListenersStorage.remove(callback);
        }

        @Override
        public void broadcast(@NonNull Consumer c) {
            try {
                for (int i = 0; i < mListenersStorage.size(); ++i) {
                    c.accept(mListenersStorage.get(i));
                }
            } catch (RemoteException e) {
                throw new NumberFormatException();
            }
        }
    }

    @Override
    public String toString() {
        return "MockedCallbackManager";
    }
}