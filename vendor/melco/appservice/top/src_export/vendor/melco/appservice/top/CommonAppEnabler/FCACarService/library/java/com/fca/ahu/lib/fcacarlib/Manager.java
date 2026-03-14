/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import android.os.RemoteException;
import android.util.SparseArray;

import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class Manager {
    private IFcaCarServiceInterface mService = null;

    private final SparseArray<List<ManagerIntChangeCallback>> mIntChangeCallbacks = new SparseArray<>();
    private final SparseArray<List<ManagerLongChangeCallback>> mLongChangeCallbacks = new SparseArray<>();
    private final SparseArray<List<ManagerFloatChangeCallback>> mFloatChangeCallbacks = new SparseArray<>();
    private final SparseArray<ManagerSetFailedCallback> mSetFailedCallbacks = new SparseArray<>();

    private final IFcaCarServiceCallback mFcaCarServiceCallback = new IFcaCarServiceCallback.Stub() {
        @Override
        public void onSetFailed(int lid) {
            synchronized (Manager.this) {
                ManagerSetFailedCallback callback = mSetFailedCallbacks.get(lid);
                if (callback != null) {
                    callback.callOnSetFailed(lid);
                    // replace by stub
                    mSetFailedCallbacks.put(lid, new ManagerSetFailedCallback<Object>(null) {
                        @Override
                        public void onSetFailed(Object callback, int lid) {
                        }
                    });
                }
            }
        }

        @Override
        public void onIntChange(int lid, int value, ErrNo errno) {
            if (errno.code == ErrNo.ERR_INVALID) {
                if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                    value = InvalidSpecialValues.VALUES[lid].intValue();
                } else {
                    value = Integer.MAX_VALUE;
                }
            }

            synchronized (Manager.this) {
                List<ManagerIntChangeCallback> callbackList = mIntChangeCallbacks.get(lid);
                if (callbackList != null) {
                    Iterator<ManagerIntChangeCallback> it = callbackList.iterator();
                    while (it.hasNext()) {
                        it.next().callOnIntChange(lid, value);
                    }
                }
            }
        }

        @Override
        public void onLongChange(int lid, long value, ErrNo errno) {
            if (errno.code == ErrNo.ERR_INVALID) {
                if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                    value = InvalidSpecialValues.VALUES[lid].intValue();
                } else {
                    value = Long.MAX_VALUE;
                }
            }

            synchronized (Manager.this) {
                List<ManagerLongChangeCallback> callbackList = mLongChangeCallbacks.get(lid);
                if (callbackList != null) {
                    Iterator<ManagerLongChangeCallback> it = callbackList.iterator();
                    while (it.hasNext()) {
                        it.next().callOnLongChange(lid, value);
                    }
                }
            }
        }

        @Override
        public void onFloatChange(int lid, float value, ErrNo errno) {
            if (errno.code == ErrNo.ERR_INVALID) {
                if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                    value = InvalidSpecialValues.VALUES[lid].floatValue();
                } else {
                    value = Float.MAX_VALUE;
                }
            }

            synchronized (Manager.this) {
                List<ManagerFloatChangeCallback> callbackList = mFloatChangeCallbacks.get(lid);
                if (callbackList != null) {
                    Iterator<ManagerFloatChangeCallback> it = callbackList.iterator();
                    while (it.hasNext()) {
                        it.next().callOnFloatChange(lid, value);
                    }
                }
            }
        }
    };

    public Manager(IFcaCarServiceInterface serviceConnection) {
        mService = serviceConnection;
    }

    protected synchronized void setInt(int lid, int value, ManagerSetFailedCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        ManagerSetFailedCallback callbackPrew = mSetFailedCallbacks.get(lid);
        boolean first = (callbackPrew == null);
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            mSetFailedCallbacks.put(lid, callback);
        }

        try {
            mService.setInt(lid, value, !first ? null : mFcaCarServiceCallback, errno);
        } catch (RemoteException e) {
            exeption = true;
            errno.code = ErrNo.ERR_GENERIC;
        }

        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mSetFailedCallbacks.remove(lid);
            } else {
                if (callbackPrew == null) {
                    // stub
                    callbackPrew = new ManagerSetFailedCallback<Object>(null) {
                        @Override
                        public void onSetFailed(Object callback, int lid) {
                        }
                    };
                }
                mSetFailedCallbacks.put(lid, callbackPrew);
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK && callback != null) {
            callback.callOnSetFailed(lid);
        }
    }

    protected synchronized void setLong(int lid, long value, ManagerSetFailedCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        ManagerSetFailedCallback callbackPrew = mSetFailedCallbacks.get(lid);
        boolean first = (callbackPrew == null);
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            mSetFailedCallbacks.put(lid, callback);
        }

        try {
            mService.setLong(lid, value, !first ? null : mFcaCarServiceCallback, errno);
        } catch (RemoteException e) {
            exeption = true;
            errno.code = ErrNo.ERR_GENERIC;
        }

        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mSetFailedCallbacks.remove(lid);
            } else {
                if (callbackPrew == null) {
                    // stub
                    callbackPrew = new ManagerSetFailedCallback<Object>(null) {
                        @Override
                        public void onSetFailed(Object callback, int lid) {
                        }
                    };
                }
                mSetFailedCallbacks.put(lid, callbackPrew);
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK && callback != null) {
            callback.callOnSetFailed(lid);
        }
    }

    protected synchronized void setFloat(int lid, float value, ManagerSetFailedCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        ManagerSetFailedCallback callbackPrew = mSetFailedCallbacks.get(lid);
        boolean first = (callbackPrew == null);
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            mSetFailedCallbacks.put(lid, callback);
        }

        try {
            mService.setFloat(lid, value, !first ? null : mFcaCarServiceCallback, errno);
        } catch (RemoteException e) {
            exeption = true;
            errno.code = ErrNo.ERR_GENERIC;
        }

        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mSetFailedCallbacks.remove(lid);
            } else {
                if (callbackPrew == null) {
                    // stub
                    callbackPrew = new ManagerSetFailedCallback<Object>(null) {
                        @Override
                        public void onSetFailed(Object callback, int lid) {
                        }
                    };
                }
                mSetFailedCallbacks.put(lid, callbackPrew);
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK && callback != null) {
            callback.callOnSetFailed(lid);
        }
    }

    protected synchronized int getInt(int lid) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        int result = 0;

        try {
            result = mService.getInt(lid, errno);
        } catch (RemoteException e) {
            errno.code = ErrNo.ERR_GENERIC;
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: Invalid
        if (errno.code == ErrNo.ERR_INVALID) {
            if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                result = InvalidSpecialValues.VALUES[lid].intValue();
            } else {
                result = Integer.MAX_VALUE;
            }
            errno.code = ErrNo.ERR_OK;
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            /// TODO: how to inform about other errors? generic Exeception ???
            //throw new Exception();
        }

        return result;
    }

    protected synchronized long getLong(int lid) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        long result = 0;

        try {
            result = mService.getLong(lid, errno);
        } catch (RemoteException e) {
            errno.code = ErrNo.ERR_GENERIC;
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: Invalid
        if (errno.code == ErrNo.ERR_INVALID) {
            if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                result = InvalidSpecialValues.VALUES[lid].longValue();
            } else {
                result = Long.MAX_VALUE;
            }
            errno.code = ErrNo.ERR_OK;
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            /// TODO: how to inform about other errors? generic Exeception ???
            //throw new Exception();
        }

        return result;
    }

    protected synchronized float getFloat(int lid) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        float result = 0.0f;

        try {
            result = mService.getFloat(lid, errno);
        } catch (RemoteException e) {
            errno.code = ErrNo.ERR_GENERIC;
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: Invalid
        if (errno.code == ErrNo.ERR_INVALID) {
            if (lid >= 0 && lid < InvalidSpecialValues.COUNT && InvalidSpecialValues.VALUES[lid] != null) {
                result = InvalidSpecialValues.VALUES[lid].floatValue();
            } else {
                result = Float.MAX_VALUE;
            }
            errno.code = ErrNo.ERR_OK;
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            /// TODO: how to inform about other errors? generic Exeception ???
            //throw new Exception();
        }

        return result;
    }

    protected synchronized boolean registerLongChange(int lid, ManagerLongChangeCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        boolean result = true;
        boolean first = false;
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            List<ManagerLongChangeCallback> callbackList = mLongChangeCallbacks.get(lid);
            if (callbackList == null) {
                callbackList = new LinkedList<>();
                mLongChangeCallbacks.put(lid, callbackList);
            }

            first = callbackList.isEmpty();
            callbackList.add(callback);
        }

        if (first) {
            try {
                mService.registerChange(lid, mFcaCarServiceCallback, errno);
            } catch (RemoteException e) {
                exeption = true;
                errno.code = ErrNo.ERR_GENERIC;
            }
        }

        // error -> clean callbackList
        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mLongChangeCallbacks.remove(lid);
            } else {
                if (callback != null) {
                    List<ManagerLongChangeCallback> callbackList = mLongChangeCallbacks.get(lid);
                    if (callbackList != null) {
                        callbackList.remove(callback);
                    }
                }
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            //
            result = false;
        }
        return result;
    }

    protected synchronized boolean registerIntChange(int lid, ManagerIntChangeCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        boolean result = true;
        boolean first = false;
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            List<ManagerIntChangeCallback> callbackList = mIntChangeCallbacks.get(lid);
            if (callbackList == null) {
                callbackList = new LinkedList<>();
                mIntChangeCallbacks.put(lid, callbackList);
            }

            first = callbackList.isEmpty();
            callbackList.add(callback);
        }

        if (first) {
            try {
                mService.registerChange(lid, mFcaCarServiceCallback, errno);
            } catch (RemoteException e) {
                exeption = true;
                errno.code = ErrNo.ERR_GENERIC;
            }
        }

        // error -> clean callbackList
        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mIntChangeCallbacks.remove(lid);
            } else {
                if (callback != null) {
                    List<ManagerIntChangeCallback> callbackList = mIntChangeCallbacks.get(lid);
                    if (callbackList != null) {
                        callbackList.remove(callback);
                    }
                }
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            //
            result = false;
        }
        return result;
    }

    protected synchronized boolean registerFloatChange(int lid, ManagerFloatChangeCallback callback) throws PropertyNotSupported {
        ErrNo errno = new ErrNo();
        boolean result = true;
        boolean first = false;
        boolean exeption = false;

        /// INFO: register callback before mFcaCarServiceCallback
        if (callback != null) {
            List<ManagerFloatChangeCallback> callbackList = mFloatChangeCallbacks.get(lid);
            if (callbackList == null) {
                callbackList = new LinkedList<>();
                mFloatChangeCallbacks.put(lid, callbackList);
            }

            first = callbackList.isEmpty();
            callbackList.add(callback);
        }

        if (first) {
            try {
                mService.registerChange(lid, mFcaCarServiceCallback, errno);
            } catch (RemoteException e) {
                exeption = true;
                errno.code = ErrNo.ERR_GENERIC;
            }
        }

        // error -> clean callbackList
        if (errno.code != ErrNo.ERR_OK) {
            if (exeption && first) {
                mFloatChangeCallbacks.remove(lid);
            } else {
                if (callback != null) {
                    List<ManagerFloatChangeCallback> callbackList = mFloatChangeCallbacks.get(lid);
                    if (callbackList != null) {
                        callbackList.remove(callback);
                    }
                }
            }
        }

        // error: PropertyNotSupported
        if (errno.code == ErrNo.ERR_NOSUPPORT) {
            throw new PropertyNotSupported();
        }

        // error: All others
        if (errno.code != ErrNo.ERR_OK) {
            //
            result = false;
        }
        return result;
    }

    protected synchronized boolean unregisterIntChange(int lid, Object/* ManagerIntChangeCallback.T */ tcallback) {
        ErrNo errno = new ErrNo();
        boolean result = true;
        List<ManagerIntChangeCallback> callbackList = mIntChangeCallbacks.get(lid);
        if (callbackList != null) {
            result = callbackList.removeIf(x -> x.mCallback == tcallback);

            // last
            if (callbackList.isEmpty()) {
                try {
                    if (!mService.unregisterChange(lid, mFcaCarServiceCallback, errno)) {
                        result = false;
                    }
                } catch (RemoteException e) {
                    errno.code = ErrNo.ERR_GENERIC;
                    result = false;
                }
                mIntChangeCallbacks.remove(lid);
            }
        }
        return result;
    }

    protected synchronized boolean unregisterLongChange(int lid, Object/* ManagerIntChangeCallback.T */ tcallback) {
        ErrNo errno = new ErrNo();
        boolean result = true;
        List<ManagerLongChangeCallback> callbackList = mLongChangeCallbacks.get(lid);
        if (callbackList != null) {
            result = callbackList.removeIf(x -> x.mCallback == tcallback);

            // last
            if (callbackList.isEmpty()) {
                try {
                    if (!mService.unregisterChange(lid, mFcaCarServiceCallback, errno)) {
                        result = false;
                    }
                } catch (RemoteException e) {
                    errno.code = ErrNo.ERR_GENERIC;
                    result = false;
                }
                mLongChangeCallbacks.remove(lid);
            }
        }
        return result;
    }

    protected synchronized boolean unregisterFloatChange(int lid, Object/* ManagerFloatChangeCallback.T */ tcallback) {
        ErrNo errno = new ErrNo();
        boolean result = true;
        List<ManagerFloatChangeCallback> callbackList = mFloatChangeCallbacks.get(lid);
        if (callbackList != null) {
            result = callbackList.removeIf(x -> x.mCallback == tcallback);

            // last
            if (callbackList.isEmpty()) {
                try {
                    if (!mService.unregisterChange(lid, mFcaCarServiceCallback, errno)) {
                        result = false;
                    }
                } catch (RemoteException e) {
                    errno.code = ErrNo.ERR_GENERIC;
                    result = false;
                }
                mFloatChangeCallbacks.remove(lid);
            }
        }
        return result;
    }

    protected abstract class ManagerSetFailedCallback<T> {
        protected T mCallback;

        public ManagerSetFailedCallback(T callback) {
            mCallback = callback;
        }

        protected void callOnSetFailed(int lid) {
            onSetFailed(mCallback, lid);
        }

        public abstract void onSetFailed(T callback, int lid);
    }

    protected abstract class ManagerIntChangeCallback<T> {
        protected T mCallback;

        public ManagerIntChangeCallback(T callback) {
            mCallback = callback;
        }

        protected void callOnIntChange(int lid, int value) {
            onIntChange(mCallback, lid, value);
        }

        public abstract void onIntChange(T callback, int lid, int value);
    }

    protected abstract class ManagerLongChangeCallback<T> {
        protected T mCallback;

        public ManagerLongChangeCallback(T callback) {
            mCallback = callback;
        }

        protected void callOnLongChange(int lid, long value) {
            onLongChange(mCallback, lid, value);
        }

        public abstract void onLongChange(T callback, int lid, long value);
    }

    protected abstract class ManagerFloatChangeCallback<T> {
        protected T mCallback;

        public ManagerFloatChangeCallback(T callback) {
            mCallback = callback;
        }

        protected void callOnFloatChange(int lid, float value) {
            onFloatChange(mCallback, lid, value);
        }

        public abstract void onFloatChange(T callback, int lid, float value);
    }
}
