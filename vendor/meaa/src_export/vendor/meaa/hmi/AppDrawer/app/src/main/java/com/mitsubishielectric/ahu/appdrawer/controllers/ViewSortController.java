/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.controllers;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_LAND;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_PORT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_25_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_7_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_8_4_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_A_TO_Z;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SORT_Z_TO_A;
import static hmi.common.resources.R.dimen.app_drawer_tab_all_apps_sort_btn_text_size;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public final class ViewSortController {

    private static final String TAG = ViewSortController.class.getSimpleName();
    private static final String SORTING_TOKEN = "sorting_token";

    private Context mContext;
    private final PageAdapter mAdapter;
    private final String mDisplayDeviceType;
    private final Handler mH = new Handler(Looper.getMainLooper());
    private Button mSortBtnInScrollLayout;
    private SortController mSortController;

    private RadioButton mRadioBtnAtoZ;
    private RadioButton mRadioBtnZtoA;
    private Button mCheckBoxAtoZ;
    private Button mCheckBoxZtoA;
    private final AtomicBoolean mIsPersonalAccountReady = new AtomicBoolean(false);
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;

    public ViewSortController(ViewGroup viewGroup, @Constants.DisplayType String displayDeviceType,
                              PageAdapter adapter) {
        mContext = viewGroup.getContext();
        mAdapter = adapter;
        mDisplayDeviceType = displayDeviceType;
        initViewSortController(viewGroup);
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            subscribeOnPAStatusChanged();
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
    }

    /**
     * Initializes the ViewSortController according to the display type and sort value from PA
     *
     * @param viewGroup - root view fragment
     */
    public final void initViewSortController(ViewGroup viewGroup) {
        mSortController = new SortController(mContext);
        mSortBtnInScrollLayout = viewGroup.findViewById(R.id.sort_btn);
        switch (mDisplayDeviceType) {
            case DISPLAY_TYPE_7_INCH:
            case DISPLAY_TYPE_10_1_INCH_PORT:
                initOneButtons();
                break;
            case DISPLAY_TYPE_8_4_INCH:
            case DISPLAY_TYPE_10_1_INCH_LAND:
                initTwoRadioButtons(viewGroup);
                break;
            case DISPLAY_TYPE_10_25_INCH:
                initTwoCheckButtons(viewGroup);
                break;
            default:
                break;
        }
        mAdapter.sortData(mSortController.sortAlphabetically());
        if (mIsPersonalAccountReady.get()) {
            mSortController.saveSortState();
        } else {
            GLog.d(TAG, "Personal Account not ready yet");
        }
    }

    void refreshSorting() {
        GLog.d(TAG, "refreshSorting()");
        mSortController.refreshSortType();
        switch (mDisplayDeviceType) {
            case DISPLAY_TYPE_7_INCH:
            case DISPLAY_TYPE_10_1_INCH_PORT:
                refreshSortingOneButtons();
                break;
            case DISPLAY_TYPE_8_4_INCH:
            case DISPLAY_TYPE_10_1_INCH_LAND:
                refreshSortingTwoRadioButtons();
                break;
            case DISPLAY_TYPE_10_25_INCH:
                refreshSortingTwoCheckButtons();
                break;
            default:
                break;
        }

        mAdapter.sortData(mSortController.sortAlphabetically());
    }

    /**
     * Returns a filter that filters applications by application label
     *
     * @param s - string to be filtered
     * @return returns {@link Predicate} to filter
     */
    public final Predicate<R1LApplication> getFilterByLabel(String s) {
        return mSortController.getFilterByLabel(s);
    }

    /**
     * Returns a Comparator that is sorted in A-Z or Z-A order, depending on the value set in the SortController.
     *
     * @return Returns {@link Comparator}
     */
    public final Comparator<R1LApplication> sortAlphabetically() {
        return mSortController.sortAlphabetically();
    }

    private void sortForOneButton() {
        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mSortController.setSortType(SORT_Z_TO_A);
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_z_to_a);

        } else if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mSortController.setSortType(SORT_A_TO_Z);
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_a_to_z);
        } else {
            //no-op
        }
        mAdapter.sortData(mSortController.sortAlphabetically());
        mSortController.saveSortState();
    }

    private void initOneButtons() {
        mSortBtnInScrollLayout.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                mContext.getResources().getDimensionPixelSize(app_drawer_tab_all_apps_sort_btn_text_size));
        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_a_to_z);
        } else if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_z_to_a);
        } else {
            //no-op
        }

        mSortBtnInScrollLayout.setVisibility(View.VISIBLE);

        mSortBtnInScrollLayout.setOnClickListener(v -> {
            sortForOneButton();
        });
    }

    private void refreshSortingOneButtons() {
        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_a_to_z);
        }
        if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mSortBtnInScrollLayout.setText(hmi.common.resources.R.string.app_drawer_all_apps_sort_z_to_a);
        }
    }

    private void initTwoRadioButtons(ViewGroup viewGroup) {
        GLog.d(TAG, "initTwoRadioButtons");
        mRadioBtnAtoZ = viewGroup.findViewById(R.id.sort_radio_btn_a_z);
        mRadioBtnZtoA = viewGroup.findViewById(R.id.sort_radio_btn_z_a);

        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mRadioBtnAtoZ.setChecked(true);
            mRadioBtnZtoA.setChecked(false);
        }
        if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mRadioBtnZtoA.setChecked(true);
            mRadioBtnAtoZ.setChecked(false);
        }

        ((RadioGroup) viewGroup.findViewById(R.id.sort_radio_group))
                .setOnCheckedChangeListener((group, checkedId) -> {
                    switch (checkedId) {
                        case R.id.sort_radio_btn_a_z:
                            mSortController.setSortType(SORT_A_TO_Z);
                            break;
                        case R.id.sort_radio_btn_z_a:
                            mSortController.setSortType(SORT_Z_TO_A);
                            break;
                        default:
                            break;
                    }
                    mAdapter.sortData(mSortController.sortAlphabetically());
                    if (mIsPersonalAccountReady.get()) {
                        mSortController.saveSortState();
                    } else {
                        GLog.d(TAG, "Personal Account is not ready");
                    }
                });
    }

    private void refreshSortingTwoRadioButtons() {
        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mRadioBtnAtoZ.setChecked(true);
            mRadioBtnZtoA.setChecked(false);
        }
        if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mRadioBtnZtoA.setChecked(true);
            mRadioBtnAtoZ.setChecked(false);
        }
    }

    private void initTwoCheckButtons(ViewGroup viewGroup) {
        mCheckBoxAtoZ = viewGroup.findViewById(R.id.sort_btn_a_z);
        mCheckBoxZtoA = viewGroup.findViewById(R.id.sort_btn_z_a);

        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mCheckBoxAtoZ.setSelected(true);
            mCheckBoxZtoA.setSelected(false);
        }
        if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mCheckBoxAtoZ.setSelected(false);
            mCheckBoxZtoA.setSelected(true);
        }

        final View.OnClickListener listener = view -> {
            int id = view.getId();
            if (id == R.id.sort_btn_a_z) {
                mCheckBoxAtoZ.setSelected(true);
                mCheckBoxZtoA.setSelected(false);
                mSortController.setSortType(SORT_A_TO_Z);
            }
            if (id == R.id.sort_btn_z_a) {
                mCheckBoxAtoZ.setSelected(false);
                mCheckBoxZtoA.setSelected(true);
                mSortController.setSortType(SORT_Z_TO_A);
            }

            mAdapter.sortData(mSortController.sortAlphabetically());
            mSortController.saveSortState();
        };
        mCheckBoxAtoZ.setOnClickListener(listener);
        mCheckBoxZtoA.setOnClickListener(listener);
    }

    private void refreshSortingTwoCheckButtons() {
        if (TextUtils.equals(mSortController.getSortType(), SORT_A_TO_Z)) {
            mCheckBoxAtoZ.setSelected(true);
            mCheckBoxZtoA.setSelected(false);
        }
        if (TextUtils.equals(mSortController.getSortType(), SORT_Z_TO_A)) {
            mCheckBoxAtoZ.setSelected(false);
            mCheckBoxZtoA.setSelected(true);
        }
    }

    private void subscribeOnPAStatusChanged() {
        GLog.d(TAG, "subscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }
        if (mRemoteOnPAStatusChangeListener != null && mPAStatusChangeListener != null) {
            unsubscribeOnPAStatusChanged();
        }

        mPAStatusChangeListener = new RemoteOnPAStatusChangeListener.PAStatusChangeListener() {
            @Override
            public void onStatusChanged(int status) {
            }

            @Override
            public void onReady(boolean isReady) {
                GLog.d(TAG, "onReady() newStatus: " + isReady +
                        "; oldStatus: " + mIsPersonalAccountReady.get());
                mIsPersonalAccountReady.set(isReady);
                if (mIsPersonalAccountReady.get()) {
                    mH.removeCallbacksAndMessages(SORTING_TOKEN);
                    mH.postDelayed(() -> refreshSorting(), SORTING_TOKEN, 0);
                }
            }
        };

        mRemoteOnPAStatusChangeListener = new RemoteOnPAStatusChangeListener(mPAStatusChangeListener);
        try {
            mAppDrawerService.subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() failed");
        }
    }

    private void unsubscribeOnPAStatusChanged() {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }

        try {
            mAppDrawerService.unsubscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() failed");
        }
        mRemoteOnPAStatusChangeListener = null;
        mPAStatusChangeListener = null;
    }

    public void onDestroy() {
        ServiceConnectionManager.getInstance().unsubscribeCallback();
        unsubscribeOnPAStatusChanged();
        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
        mContext = null;
    }
}
