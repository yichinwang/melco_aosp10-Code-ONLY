/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.data;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEFAULT_LOCALE;

/**
 * Created by sergii.muzychuk@globallogic.com on 16.09.20.
 */
public class CategoryDataHolder {

    private static final String TAG = CategoryDataHolder.class.getSimpleName();

    private final List<String> mAllCategories;
    private final Map<String, List<R1LApplication>> mMapCategory;
    private final List<String> mActualCategories;
    private IOnAllApplicationsChangeListener mOnApplicationChangeListener;
    private List<CategoryListener> mCategoryListeners;
    private final Handler mH = new Handler(Looper.getMainLooper());
    private BiConsumer<List<R1LApplication>, String> mOnAllAppChangeRemoteListener;

    public CategoryDataHolder(List<String> allCategories) {
        mAllCategories = allCategories;//NOSONAR
        mMapCategory = new ConcurrentHashMap<>();
        mCategoryListeners = new CopyOnWriteArrayList<>();
        mActualCategories = new CopyOnWriteArrayList<>();
        initOnApplicationChangeListener();
    }

    private void initOnApplicationChangeListener() {
        if (mOnApplicationChangeListener != null) {
            return;
        }
        mOnAllAppChangeRemoteListener = (applications, lastModified) -> mH.post(() -> {
            GLog.v(TAG, "onAllApplicationSetChanged: " +
                    (applications == null ? null : applications.size()));
            reset(applications);
            notifyListener();
        });
        mOnApplicationChangeListener = new RemoteOnAllApplicationChangeListener(
                mOnAllAppChangeRemoteListener);
    }

    private void notifyListener() {
        for (CategoryListener listener : mCategoryListeners) {
            listener.onDataUpdate();
        }
    }

    public void add(CategoryListener listener) {
        mCategoryListeners.add(listener);
        listener.onDataUpdate();
    }

    public void remove(CategoryListener listener) {
        mCategoryListeners.remove(listener);
    }

    private void reset(List<R1LApplication> list) {
        buildApp(list);
        buildActualCategories();
    }

    private void buildActualCategories() {
        mActualCategories.clear();
        for (String category : mAllCategories) {
            List<R1LApplication> applications = mMapCategory.get(category);
            if (applications == null || applications.isEmpty()) {
                continue;
            }
            mActualCategories.add(category);
        }
        GLog.d(TAG, "buildCategories: " + mActualCategories);
    }

    private void buildApp(List<R1LApplication> list) {
        mMapCategory.clear();
        if (list == null) {
            return;
        }
        Comparator<R1LApplication> comparator = getComparator();
        for (R1LApplication item : list) {
            if (item.isAvailable()) {
                for (String categories : mAllCategories) {
                    List<String> itemCategories = item.getCategories();
                    if (itemCategories != null && itemCategories.contains(categories)) {
                        List<R1LApplication> mappedApp = mMapCategory.get(categories);
                        if (mappedApp == null) {
                            mappedApp = new CopyOnWriteArrayList<>();
                            mappedApp.add(item);
                            mMapCategory.put(categories, mappedApp);
                        } else {
                            sortedInsert(item, mappedApp, comparator);
                        }
                    }
                }
            }
        }
        GLog.d(TAG, "buildApp: " + mMapCategory);
    }

    private void sortedInsert(R1LApplication item, List<R1LApplication> mappedApp,
                              Comparator<R1LApplication> comparator) {
        int index = Collections.binarySearch(mappedApp, item, comparator);
        if (index < 0) {
            index = -index - 1;
        }
        mappedApp.add(index, item);
    }

    public boolean isEmpty() {
        return mMapCategory.isEmpty();
    }

    public void subscribeOnApplicationsChangeListener(IAppDrawerService appDrawerService) {
        if (appDrawerService != null) {
            try {
                initOnApplicationChangeListener();
                appDrawerService.subscribeOnAllApplicationsChanged(mOnApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in subscribeOnApplicationsChangeListener()");
            }
        }
    }

    public void unsubscribeOnApplicationsChangeListener(IAppDrawerService appDrawerService) {
        if (appDrawerService != null) {
            try {
                appDrawerService.unsubscribeOnAllApplicationsChanged(mOnApplicationChangeListener);
                mOnApplicationChangeListener = null;
                mOnAllAppChangeRemoteListener = null;
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in unsubscribeOnApplicationsChangeListener()");
            }
        }
    }

    @NonNull
    public List<R1LApplication> getApplication(String category) {
        List<R1LApplication> apps = mMapCategory.get(category);
        List<R1LApplication> result;
        if (apps != null) {
            result = new LinkedList<>(apps);
        } else {
            result = new LinkedList<>();
        }
        return result;
    }

    private Comparator<R1LApplication> getComparator() {
        return (applicationLeft, applicationRight) -> {
            if (applicationLeft == null || applicationLeft.getLabel() == null) {
                return -1;
            } else if (applicationRight == null || applicationRight.getLabel() == null) {
                return 1;
            } else {
                return Collator.getInstance(DEFAULT_LOCALE).compare(applicationLeft.getLabel(),
                        applicationRight.getLabel());
            }
        };
    }

    public List<String> getActualCategories() {
        return new LinkedList<>(mActualCategories);
    }

    public List<String> getAllCategories() {
        return new LinkedList<>(mAllCategories);
    }

    public interface CategoryListener {
        void onDataUpdate();
    }
}
