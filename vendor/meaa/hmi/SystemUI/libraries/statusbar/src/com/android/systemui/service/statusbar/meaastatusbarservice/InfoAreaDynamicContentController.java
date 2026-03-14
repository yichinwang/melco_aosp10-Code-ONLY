/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Pair;
import android.util.SparseArray;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Utils;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Created by artur.menchenko@globallogic.com on 03/01/20.
 */
final class InfoAreaDynamicContentController {

    private static final String LOG_TAG = InfoAreaDynamicContentController.class.getSimpleName();

    private final RemoteCallbackList<IStatusBarDynamicContentListener> mDynamicContentListeners
            = new RemoteCallbackList<>();
    private final RemoteCallbackList<IInfoAreaListener> mIInfoAreaListeners
            = new RemoteCallbackList<>();

    private static final int NO_DYNAMIC_CONTENT = -1;
    private static final int UPDATE_TIME_MS = 1000;

    @SuppressLint("UseSparseArrays")
    private final Map<Integer, String> mDynamicContentIds = new HashMap<>();
    private int mActiveDynamicContent = NO_DYNAMIC_CONTENT;
    private final Handler mH;
    private final Object mLock = new Object();

    private RemoteViews mTargetRemoteView;
    private String mCurrentTemperature;
    private String mVisibleContentId;
    private boolean mContentProcessSkipped;

    @SuppressWarnings("unchecked")
    private final SparseArray<LinkedList<Pair<String, RemoteViews>>> mList = new SparseArray();

    InfoAreaDynamicContentController(Context c) {
        mH = new Handler(Looper.myLooper());
    }

    int setContentFromSPA(RemoteViews rv, int priority) {
        GLog.v(LOG_TAG, "setContentFromSPA()");
        int uniqueId = generateUniqueDynamicContentId();
        mH.post(() -> {
            String key = generateNotificationKey();
            mDynamicContentIds.put(uniqueId, key);
            addContent(key, rv, priority);
        });
        return uniqueId;
    }

    void setContentFromStatusBarSupport(RemoteViews contentView, int priority, String key) {
        GLog.v(LOG_TAG, "setContentFromStatusBarSupport(), contentView " + contentView +
                " priority " + priority + " key " + key);
        addContent(key, contentView, priority);
    }

    void updateTemperature(String text) {
        GLog.v(LOG_TAG, "updateTemperature " + text);
        mCurrentTemperature = text;
        processContent();
    }

    private void addContent(String key, RemoteViews remoteViews, int priority) {
        GLog.v(LOG_TAG, "addContent()");
        int listPosition = priority - 1;
        synchronized (mLock) {
            //check if notification with this key was added before
            for (int i = 0; i < mList.size(); i++) {
                //iterating over all available priorities
                LinkedList<Pair<String, RemoteViews>> list = mList.get(mList.keyAt(i));
                if (list == null) {
                    //no such priority
                    continue;
                }
                for (Pair<String, RemoteViews> pair : list) {
                    if (pair.first.equals(key)) {
                        //notification is already added
                        //check whether the priority is the same
                        if (mList.keyAt(i) == listPosition) {
                            GLog.d(LOG_TAG, "Notification " + key + " already added with" +
                                    " priority " + listPosition + " updating it...");
                            list.remove(pair);
                            list.addFirst(new Pair<>(key, remoteViews));
                        } else {
                            //remove notification with old priority and add new one
                            list.remove(pair);
                            LinkedList<Pair<String, RemoteViews>> candidateList =
                                    mList.get(listPosition);
                            if (candidateList == null) {
                                candidateList = new LinkedList<>();
                                mList.put(listPosition, candidateList);
                            }
                            candidateList.addLast(new Pair<>(key, remoteViews));
                            GLog.d(LOG_TAG, "Notification " + key
                                    + " changed its priority from " + mList.keyAt(i) + 1
                                    + " to " + priority);
                        }
                        // invalidate updated view
                        mVisibleContentId = null;
                        processContent();
                        return;
                    }
                }
            }
            LinkedList<Pair<String, RemoteViews>> list = mList.get(listPosition);
            if (list == null) {
                list = new LinkedList<>();
                mList.put(listPosition, list);
            }
            list.addLast(new Pair<>(key, remoteViews));
            GLog.d(LOG_TAG, "Added notification " + key + " with priority " + priority);
        }
        processContent();
    }

    private boolean areThereAnySubscribers() {
        return mIInfoAreaListeners.getRegisteredCallbackCount() != 0;
    }

    private void processContent() {
        if (!areThereAnySubscribers()) {
            mContentProcessSkipped = true;
            GLog.w(LOG_TAG, "skip processContent, no listener to update results, " +
                    "fragment was not recreated or the issue with subscription");
            return;
        }
        GLog.d(LOG_TAG, "processContent()");
        synchronized (mLock) {
            GLog.d(LOG_TAG, "mList size = " + mList.size());
            LinkedList<Integer> prioritiesIndices = new LinkedList<>();
            for (int i = mList.size() - 1; i >= 0; i--) {
                if (Utils.isDebug(LOG_TAG)) {
                    GLog.d(LOG_TAG, "mList indices = " + mList.keyAt(i));
                }
                prioritiesIndices.add(mList.keyAt(i));
            }
            Collections.sort(prioritiesIndices);
            for (int i = prioritiesIndices.size() - 1; i >= 0; i--) {
                Integer key = prioritiesIndices.get(i);
                if (Utils.isDebug(LOG_TAG)) {
                    GLog.d(LOG_TAG, "Trying index " + key);
                }
                LinkedList<Pair<String, RemoteViews>> candidateList =
                        mList.get(key);
                if (Utils.isDebug(LOG_TAG)) {
                    GLog.d(LOG_TAG, "List size " + candidateList.size());
                }
                Pair<String, RemoteViews> candidate = candidateList.peekFirst();
                if (candidate != null) {
                    GLog.d(LOG_TAG, "Applying notification key: " + key + "; " + candidate.first);
                    if (mVisibleContentId != null && mVisibleContentId.equals(candidate.first)) {
                        GLog.d(LOG_TAG, "Most priority notification is already applied: "
                                + mVisibleContentId);
                        return;
                    }

                    mVisibleContentId = candidate.first;
                    mTargetRemoteView = candidate.second;

                    int newActiveDynamicContent = -1;
                    for (Map.Entry<Integer, String> entry : mDynamicContentIds.entrySet()) {
                        if (entry.getValue().equals(mVisibleContentId)) {
                            newActiveDynamicContent = entry.getKey();
                            break;
                        }
                    }
                    if (mActiveDynamicContent != NO_DYNAMIC_CONTENT && newActiveDynamicContent == -1) {
                        //content from second party apps was removed
                        notifyDynamicContentChanged(mActiveDynamicContent, false);
                        mActiveDynamicContent = NO_DYNAMIC_CONTENT;
                    } else if (mActiveDynamicContent != NO_DYNAMIC_CONTENT &&
                            mActiveDynamicContent != newActiveDynamicContent) {
                        //content from second party apps was changed to another content from second
                        //party apps
                        notifyDynamicContentChanged(mActiveDynamicContent, false);
                        mActiveDynamicContent = newActiveDynamicContent;
                        notifyDynamicContentChanged(mActiveDynamicContent, true);
                    }
                    notifyInfoNotificationViewUpdated();
                    return;
                }
            }
        }
        //in case there are no notifications
        if (mTargetRemoteView != null) {
            mTargetRemoteView = null;
            notifyInfoNotificationViewUpdated();
        }
        notifyShowTemperature(mCurrentTemperature);
    }

    boolean updateDynamicContent(int id, RemoteViews rv, int priority) {
        if (!mDynamicContentIds.containsKey(id)) {
            return false;
        } else {
            mH.post(() -> {
                String key = mDynamicContentIds.get(id);
                addContent(key, rv, priority);
            });
            return true;
        }
    }

    boolean removeDynamicContent(int id) {
        if (!mDynamicContentIds.containsKey(id)) {
            return false;
        } else {
            mH.post(() -> {
                String key = mDynamicContentIds.get(id);
                removeContent(key);
                mDynamicContentIds.remove(id);
            });
            return true;
        }
    }

    boolean removeContent(String key) {
        synchronized (mLock) {
            for (int i = mList.size() - 1; i >= 0; i--) {
                LinkedList<Pair<String, RemoteViews>> candidateList = mList.get(mList.keyAt(i));
                if (candidateList == null) {
                    continue;
                }
                for (Pair<String, RemoteViews> pair : candidateList) {
                    if (pair.first.equals(key)) {
                        candidateList.remove(pair);
                        if (mVisibleContentId != null && mVisibleContentId.equals(key)) {
                            mVisibleContentId = null;
                        }
                        GLog.d(LOG_TAG, "Removed notification " + pair.first);
                        processContent();
                        return true;
                    }
                }

            }
        }
        return false;
    }

    void dynamicContentClicked() {
        if (mActiveDynamicContent != NO_DYNAMIC_CONTENT) {
            notifyDynamicContentClicked(mActiveDynamicContent);
        }
    }

    boolean registerStatusBarDynamicContentListener(IStatusBarDynamicContentListener l) {
        GLog.d(LOG_TAG, "registerStatusBarDynamicContentListener()");
        return mDynamicContentListeners.register(l);
    }

    boolean unregisterStatusBarDynamicContentListener(IStatusBarDynamicContentListener l) {
        GLog.d(LOG_TAG, "unregisterStatusBarDynamicContentListener()");
        return mDynamicContentListeners.unregister(l);
    }

    void registerInfoAreaListener(IInfoAreaListener l) {
        GLog.d(LOG_TAG, "registerInfoAreaListener: " + mTargetRemoteView);
        mIInfoAreaListeners.register(l);
        if (mContentProcessSkipped) {
            mContentProcessSkipped = false;
            GLog.d(LOG_TAG, "processContent was skipped before relaunch it ");
            processContent();
        }
    }

    void unregisterInfoAreaListener(IInfoAreaListener l) {
        mIInfoAreaListeners.unregister(l);
    }

    private void notifyShowTemperature(String temperature) {
        GLog.d(LOG_TAG, "notifyShowTemperature() " + temperature);
        synchronized (mIInfoAreaListeners) {
            int i = mIInfoAreaListeners.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mIInfoAreaListeners.getBroadcastItem(i).showTemperature(temperature);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "showTemperature() failed");
                }
            }
            mIInfoAreaListeners.finishBroadcast();
        }
    }

    private void notifyInfoNotificationViewUpdated() {
        if (Utils.isDebug(LOG_TAG)) {
            GLog.d(LOG_TAG, "notifyInfoNotificationViewUpdated()");
        }
        synchronized (mIInfoAreaListeners) {
            int i = mIInfoAreaListeners.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mIInfoAreaListeners.getBroadcastItem(i)
                            .onInfoViewUpdated(mTargetRemoteView);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "onInfoViewUpdated() failed");
                }
            }
            mIInfoAreaListeners.finishBroadcast();
        }
    }

    private void notifyDynamicContentChanged(int id, boolean shown) {
        GLog.d(LOG_TAG, "notifyDynamicContentChanged()");
        synchronized (mDynamicContentListeners) {
            int i = mDynamicContentListeners.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mDynamicContentListeners.getBroadcastItem(i)
                            .onContentShownChange(id, shown);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "onContentShownChange() failed");
                }
            }
            mDynamicContentListeners.finishBroadcast();
        }
    }

    private void notifyDynamicContentClicked(int id) {
        GLog.d(LOG_TAG, "notifyDynamicContentClicked()");
        synchronized (mDynamicContentListeners) {
            int i = mDynamicContentListeners.beginBroadcast();
            while (i > 0) {
                i--;
                try {
                    mDynamicContentListeners.getBroadcastItem(i).onContentPressed(id);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "onContentPressed() failed");
                }
            }
            mDynamicContentListeners.finishBroadcast();
        }
    }

    private int generateUniqueDynamicContentId() {
        GLog.d(LOG_TAG, "generateUniqueDynamicContentId()");
        int result;
        do {
            result = new Random().nextInt(Integer.MAX_VALUE);//NOSONAR
        } while (mDynamicContentIds.containsKey(result));
        return result;
    }

    private String generateNotificationKey() {
        return UUID.randomUUID().toString();
    }
}
