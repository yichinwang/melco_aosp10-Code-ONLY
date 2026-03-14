/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import com.google.android.material.tabs.TabLayout;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.TabsPagerAdapter;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;

import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import static com.mitsubishielectric.ahu.appdrawer.fragments.CategoryBaseFragment.CATEGORY_TAG;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class TabsFragment extends Fragment {
    private static final String TAG = TabsFragment.class.getSimpleName();
    private static final String TABS_DATA_PREFERENCES = "tabs_data";
    private static final String LAST_TAB_NUMBER_KEY = "last_tab_number";
    private static final String LOCALE_KEY = "previous_locale";
    private static final String ARABIC_LANGUAGE_CODE = "ar";
    private static final int TOTAL_NUMBER_OF_TABS = 4;

    private ViewPager mViewPager;
    private TabLayout mTabLayout;
    private View mRootView;
    private TabsPagerAdapter mAdapter;
    private SearchFragment mSearchFragment;
    private AllAppsFragment.AllAppsSearchInterface mAllAppsSearchInterface;
    private SearchFragmentControl mSearchFragmentControl;
    private TabLayout.TabLayoutOnPageChangeListener mOnTabChangeListener;
    private TabLayout.OnTabSelectedListener mOnTabSelectedListener;
    private SharedPreferences mSharedPreferences;
    private Locale mPreviousLocale;
    private boolean mIsReceiverRegistered;
    private final BroadcastReceiver mResetCategoryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            GLog.d(TAG, "onReceive(); context = " + context + ", intent = " + intent.getAction());
            int favoritesTabNumber = context.getResources()
                    .getInteger(R.integer.position_favorite_apps);
            if (mViewPager != null) {
                GLog.d(TAG, "mViewPager != null");
                mViewPager.setCurrentItem(favoritesTabNumber);
            } else {
                mSharedPreferences.edit()
                        .putInt(LAST_TAB_NUMBER_KEY, favoritesTabNumber)
                        .apply();
            }
            FragmentManager fragmentManager = getFragmentManager();
            if (fragmentManager != null) {
                Fragment fragment = fragmentManager.findFragmentByTag(CATEGORY_TAG);
                if (fragment instanceof CategoryPageFragment) {
                    fragmentManager.popBackStack();
                }
            }
        }
    };

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreate()");
        super.onCreate(savedInstanceState);
        mSharedPreferences = getContext()
                .getSharedPreferences(TABS_DATA_PREFERENCES, Context.MODE_PRIVATE);
        registerReceiver();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView: ");
        mRootView = inflater.inflate(R.layout.tabs_fragment_layout, container, false);
        return mRootView;
    }

    private void registerReceiver() {
        GLog.d(TAG, "registerReceiver()");
        mIsReceiverRegistered = true;
        requireContext().registerReceiver(mResetCategoryReceiver,
                new IntentFilter(Constants.APP_DRAWER_RESET_TAB));
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onViewCreated: ");
        super.onViewCreated(view, savedInstanceState);
        initializePreviousLocale(savedInstanceState);
        initializeView(view);
    }

    @Override
    public void onPause() {
        super.onPause();
        ServiceConnectionManager.getInstance().unsubscribeCallback();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateCallback();
    }

    @Override
    public void onStop() {
        super.onStop();
        GLog.d(TAG, "onStop");
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        GLog.d(TAG, "onSaveInstanceState(); mPreviousLocale = " + mPreviousLocale);
        if (mPreviousLocale != null) {
            outState.putSerializable(LOCALE_KEY, mPreviousLocale);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy: ");
        if (mAdapter != null) {
            mAdapter.clear();
            mAdapter = null;
        }
        mOnTabChangeListener = null;
        mOnTabSelectedListener = null;
        mSearchFragmentControl = null;
        mAllAppsSearchInterface = null;
        unregisterReceiver();
        super.onDestroy();
    }

    private void unregisterReceiver() {
        if (mIsReceiverRegistered) {
            try {
                GLog.d(TAG, "try to unregister receiver");
                requireContext().unregisterReceiver(mResetCategoryReceiver);
                mIsReceiverRegistered = false;
            } catch (IllegalArgumentException exception) {
                GLog.w(TAG, "IllegalArgumentException: mResetCategoryReceiver");
            }
        }
    }

    public void updateCallback() {
        GLog.d(TAG, "updateCallback()");
        if(isResumed()) {
            if (mAdapter != null) {
                BaseTabFragment fragment = mAdapter.getCurrentItem();
                if (fragment != null) {
                    GLog.d(TAG, "fragment != null");
                    ServiceConnectionManager serviceConnectionManager = ServiceConnectionManager
                            .getInstance();
                    serviceConnectionManager.subscribeCallback(fragment.getExternalKnobInputCallback());
                } else {
                    GLog.d(TAG, "fragment == null");
                }
            } else {
                GLog.d(TAG, "mAdapter == null");
            }
        } else {
            GLog.d(TAG, "fragment is not in resume state");
        }
    }

    private void initializePreviousLocale(Bundle savedInstanceState) {
        GLog.d(TAG, "initializePreviousLocale(); savedInstanceState = " + savedInstanceState);
        if (savedInstanceState != null) {
            mPreviousLocale = (Locale) savedInstanceState.getSerializable(LOCALE_KEY);
        }
    }

    private void initializeView(View view) {
        GLog.d(TAG, "initializeView()");
        mViewPager = view.findViewById(R.id.viewpager);
        mViewPager.setSaveEnabled(false);
        mTabLayout = view.findViewById(R.id.sliding_tabs);

        Locale currentLocale = view.getContext().getResources().getConfiguration().getLocales().get(0);
        if (mPreviousLocale == null) {
            mPreviousLocale = currentLocale;
        }

        initSearchController(view.findViewById(R.id.container_search));

        mAdapter = new TabsPagerAdapter(this, mSearchFragmentControl);
        mViewPager.setOffscreenPageLimit(mAdapter.getCount());
        mViewPager.setAdapter(mAdapter);

        mTabLayout.setupWithViewPager(mViewPager);
        for (int i = 0; i < mTabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = mTabLayout.getTabAt(i);
            tab.setCustomView(mAdapter.getTabView(i, getContext()));
        }

        int lastTabNumber = mSharedPreferences.getInt(LAST_TAB_NUMBER_KEY, mAdapter.getDefaultTab());
        GLog.i(TAG, "saved lastTabNumber = " + lastTabNumber);

        if (shouldRevertTab(mPreviousLocale, currentLocale)) {
            GLog.d(TAG, "need to revert tab numbers");
            lastTabNumber = TOTAL_NUMBER_OF_TABS - lastTabNumber - 1;
        }

        GLog.d(TAG, "initializeView: set tab number = " + lastTabNumber);
        TabLayout.Tab tab = mTabLayout.getTabAt(lastTabNumber);
        if (tab != null) {
            tab.select();
        }

        initOnPageChangeListener();
        mViewPager.addOnPageChangeListener(mOnTabChangeListener);
        mOnTabChangeListener.onPageSelected(lastTabNumber);
        initOnTabSelectedListener();
        mTabLayout.addOnTabSelectedListener(mOnTabSelectedListener);
    }

    private boolean shouldRevertTab(Locale previousLocale, Locale currentLocale) {
        GLog.d(TAG, String.format(Locale.US,
                "should revert tab(); previousLocale [%s], currentLocale[%s]",
                previousLocale, currentLocale));
        String prevLanguage = previousLocale.getLanguage();
        String currLanguage = currentLocale.getLanguage();

        if (!prevLanguage.equals(currLanguage)) {
            return prevLanguage.equals(ARABIC_LANGUAGE_CODE) ||
                    currLanguage.equals(ARABIC_LANGUAGE_CODE);
        }
        return false;
    }

    private void initSearchController(View searchContainer) {
        GLog.d(TAG, "initSearchController()");
        mSearchFragmentControl = new SearchFragmentControl() {
            @Override
            public void openSearchFragment() {
                if (mSearchFragment == null && mAllAppsSearchInterface != null) {
                    mSearchFragment = new SearchFragment();
                    mSearchFragment.setSearchInterface(mAllAppsSearchInterface);
                    mSearchFragment.setSearchFragmentControl(this);
                }
                if (mSearchFragment != null && mSearchFragment.isAdded()) {
                    return;
                }
                searchContainer.setVisibility(View.VISIBLE);
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                fragmentTransaction.add(R.id.container_search, mSearchFragment);
                fragmentTransaction.commit();
            }

            @Override
            public void closeSearchFragment() {
                if (mSearchFragment != null) {
                    searchContainer.setVisibility(View.GONE);
                    FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                    fragmentTransaction.remove(mSearchFragment);
                    fragmentTransaction.commit();
                    if (mSearchFragment != null) {
                        mSearchFragment.setSearchInterface(null);
                        mSearchFragment.setSearchFragmentControl(null);
                        mSearchFragment = null;
                    }
                }
            }
        };
    }

    private void initOnTabSelectedListener() {
        GLog.d(TAG, "initOnTabSelectedListener()");
        if (mOnTabSelectedListener != null) {
            return;
        }
        mOnTabSelectedListener = new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                GLog.d(TAG, "onTabSelected: " + tab.getText());
                if (mSearchFragmentControl != null) {
                    mSearchFragmentControl.closeSearchFragment();
                }
                updateCallback();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                GLog.d(TAG, "onTabUnselected: " + tab.getText());

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                GLog.d(TAG, "onTabReselected: " + tab.getText());

            }
        };
    }

    private void initOnPageChangeListener() {
        GLog.i(TAG, "initOnPageChangeListener()");
        if (mOnTabChangeListener != null) {
            return;
        }
        mOnTabChangeListener = new TabLayout.TabLayoutOnPageChangeListener(mTabLayout) {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                GLog.d(TAG, "onPageSelected(); position = " + position);
                updateCallback();
                mPreviousLocale = getContext().getResources().getConfiguration().getLocales().get(0);
                GLog.d(TAG, "update previous locale value = " + mPreviousLocale.getLanguage());
                GLog.d(TAG, "Save current tab number = " + position);
                mSharedPreferences.edit()
                        .putInt(LAST_TAB_NUMBER_KEY, position)
                        .apply();
            }
        };
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView: ");
        if (mViewPager != null) {
            mViewPager.removeOnPageChangeListener(mOnTabChangeListener);
            mViewPager.setAdapter(null);
            mViewPager = null;
        }
        if (mTabLayout != null) {
            mTabLayout.removeOnTabSelectedListener(mOnTabSelectedListener);
            mTabLayout = null;
        }

        super.onDestroyView();
    }

    public void setAllAppsSearchInterface(AllAppsFragment.AllAppsSearchInterface allAppsSearchInterface) {
        mAllAppsSearchInterface = allAppsSearchInterface;
    }
}