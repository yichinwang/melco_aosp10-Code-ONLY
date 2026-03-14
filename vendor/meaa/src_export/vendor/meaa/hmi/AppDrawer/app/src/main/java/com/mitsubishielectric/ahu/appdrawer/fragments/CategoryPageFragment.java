/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.controllers.ScrollResetController;
import com.mitsubishielectric.ahu.appdrawer.data.CategoryDataHolder;
import com.mitsubishielectric.ahu.appdrawer.listeners.AdapterItemClickListener;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.GridSpacingItemDecoration;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_LAND;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_PORT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_7_INCH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_8_4_INCH;

public final class CategoryPageFragment extends BaseTabFragment {
    private static final String TAG = CategoryPageFragment.class.getSimpleName();
    private static final String APP_CATEGORY_ADDED_TEXT = "app_category_added_text";
    private static final String CATEGORY_NAME_KEY = "category_name";
    private static final String CATEGORIES_SCROLL_POSITION_KEY = "categories_scroll_position";

    private PageAdapter mAppsAdapter;
    private String mCategoryName;

    private Button mSortButton;
    private View mCategoryAppBackButton;
    private RecyclerView.AdapterDataObserver mDataObserver;
    private CategoryDataHolder mCategoryDataHolder;
    private CategoryDataHolder.CategoryListener mCategoryListener;
    private GridSpacingItemDecoration mDecoration;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private RecyclerView.OnScrollListener mScrollListener;
    private HashMap<String, Integer> mCategoriesScrollPositionMap = new HashMap<>();
    private AdapterItemClickListener mItemClickListener;
    private CategoryTwoPanelFragment.ChildKnobInputInitialized mChildKnobInputInitialized;

    public static CategoryPageFragment newInstance(String categoryName) {
        CategoryPageFragment fragment = new CategoryPageFragment();
        Bundle bundle = new Bundle();
        if (!TextUtils.isEmpty(categoryName)) {
            bundle.putString(CATEGORY_NAME_KEY, categoryName);
        }
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initCategoryDataHolder();
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            mCategoryDataHolder.subscribeOnApplicationsChangeListener(mAppDrawerService);
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
        setIdName(getArguments() != null ? getArguments().getString(CATEGORY_NAME_KEY) : "");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.category_page_fragment, container, false);
        initRecyclerView(view, savedInstanceState);
        GLog.w(TAG, "onCreateView");
        return view;
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.category_page_content_recycler_view;
    }

    @Override
    void onScrollReset() {
        super.onScrollReset();
        mCategoriesScrollPositionMap.replaceAll((s, integer) -> 0);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initHeader(view);
        mCategoryDataHolder.add(mCategoryListener);
    }

    private void initCategoryDataHolder() {
        String[] categoriesList = getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_categories);
        mCategoryDataHolder = new CategoryDataHolder(Arrays.asList(categoriesList));
        initDataChangeListener();
    }

    private void initRecyclerViewScrollListener() {
        if (mScrollListener != null) {
            return;
        }
        mScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int scrollPosition = recyclerView.computeVerticalScrollOffset();
                mCategoriesScrollPositionMap.put(mCategoryName, scrollPosition);
            }
        };
        getRecyclerView().addOnScrollListener(mScrollListener);
    }

    @Override
    protected int getMaxAppForPageResId() {
        return R.integer.max_apps_for_category_per_page;
    }

    @Override
    public void onPause() {
        super.onPause();
        ItemIteratorController iic = getItemIteratorController();
        if (iic != null) {
            iic.unSelectAndUnsubscribe();
        }
        ServiceConnectionManager.getInstance().subscribeBackKeyPressing(null);
        ServiceConnectionManager.getInstance().unsubscribeCallback();
    }

    private void initHeader(@NonNull View view) {
        GLog.d(TAG, "initHeader " + mDisplayType);
        if (mCategoryName != null && view != null) {
            final TextView headerTextView;
            String category = Utils.findCommonStringByName(view.getContext(), mCategoryName);
            switch (mDisplayType) {
                case DISPLAY_TYPE_10_1_INCH_PORT:
                case DISPLAY_TYPE_7_INCH:
                    headerTextView = view.findViewById(R.id.category_page_fragment_header);
                    headerTextView.setText(category);
                    mCategoryAppBackButton = view.findViewById(R.id.category_apps_back_button);
                    mCategoryAppBackButton.setOnClickListener(this::onBackButtonClick);
                    break;
                case DISPLAY_TYPE_10_1_INCH_LAND:
                case DISPLAY_TYPE_8_4_INCH:
                    category = category + " " + Utils.findCommonStringByName(view.getContext(), APP_CATEGORY_ADDED_TEXT);
                    ConstraintLayout include = getView().findViewById(R.id.include_tabs_scroll_layout);
                    ConstraintSet constraintSet = new ConstraintSet();
                    constraintSet.clone(include);
                    constraintSet.setGuidelineEnd(R.id.guideline, 0);
                    constraintSet.applyTo(include);
                    headerTextView = view.findViewById(R.id.category_page_fragment_header);
                    headerTextView.setText(category);
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (DISPLAY_TYPE_7_INCH.equals(mDisplayType)) {
            ServiceConnectionManager.getInstance().subscribeBackKeyPressing(() ->
                    onBackButtonClick(null)
            );
            updateCallback();
        }
        if (mAppsAdapter != null) {
            mAppsAdapter.notifyDataSetChanged();
        }
        recalculateRangeRecyclerView();
    }

    public void updateCallback() {
        GLog.d(TAG, "updateCallback()");
        if (mAppsAdapter != null) {
            GLog.d(TAG, "fragment != null");
            ServiceConnectionManager serviceConnectionManager = ServiceConnectionManager
                    .getInstance();
            serviceConnectionManager.subscribeCallback(getExternalKnobInputCallback());
        } else {
            GLog.d(TAG, "mAdapter == null");
        }
    }

    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        super.initRecyclerView(view, savedInstanceState);
        initRecyclerViewScrollListener();
        initItemDecoration();
        ((SimpleItemAnimator) getRecyclerView().getItemAnimator()).setSupportsChangeAnimations(false);
        if (savedInstanceState != null && ScrollResetController.getInstance().shouldRestoreState()) {
            @SuppressWarnings("unchecked")
            HashMap<String, Integer> categoriesScrollPositionMap =
                    (HashMap<String, Integer>) savedInstanceState
                            .getSerializable(CATEGORIES_SCROLL_POSITION_KEY);
            if (categoriesScrollPositionMap != null) {
                mCategoriesScrollPositionMap = categoriesScrollPositionMap;
            }
        }
    }

    @Override
    protected void initAdapter(View view) {
        if (mAppsAdapter == null) {
            GLog.w(TAG, "initAdapter()");
            mAppsAdapter = new PageAdapter(new Handler(), PageAdapter.AdapterType.CATEGORY);
            setPageAdapter(mAppsAdapter);

            mItemClickListener = new AdapterItemClickListener(
                    getContext(), getItemIteratorController(), mAppsAdapter);
            mAppsAdapter.setClickListener(mItemClickListener);
            if (mCategoryDataHolder != null) {
                updateAdapterDataInternal(mCategoryDataHolder.getApplication(mCategoryName), null);
            }
            mAppsAdapter.setItemIteratorController(getItemIteratorController());
            mDataObserver = new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    super.onChanged();
                    recalculateRangeRecyclerView();
                }

                @Override
                public void onItemRangeChanged(int positionStart, int itemCount) {
                    super.onItemRangeChanged(positionStart, itemCount);
                    recalculateRangeRecyclerView();
                }
            };
            mAppsAdapter.registerAdapterDataObserver(mDataObserver);
            recalculateRangeRecyclerView();
        }
        setPageAdapter(mAppsAdapter);
        mAppsAdapter.setItemIteratorController(getItemIteratorController());
        if (mChildKnobInputInitialized != null) {
            mChildKnobInputInitialized.onItemIteratorReady(getItemIteratorController());
        }
    }

    @Override
    protected int getMaxColumnResId() {
        return R.integer.max_number_of_columns_for_categories;
    }

    private void initItemDecoration() {
        final Resources resources = getResources();
        final int marginEnd = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_end);
        final int marginBottom = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_bottom);
        final int maxNumberOfColumns = resources.getInteger(R.integer.max_number_of_columns_for_categories);
        mDecoration = new GridSpacingItemDecoration(marginEnd, marginBottom, maxNumberOfColumns);
        getRecyclerView().addItemDecoration(mDecoration);
    }

    protected void updateAdapterDataInternal(List<R1LApplication> allApps, String lastItem) {
        allApps.sort(new ApplicationAlphabeticComparator());
        super.updateAdapterDataInternal(allApps, lastItem);
        recalculateRangeRecyclerView();
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy: " + this);
        if (mAppsAdapter != null) {
            mAppsAdapter.unregisterAdapterDataObserver(mDataObserver);
            mAppsAdapter.setClickListener(null);
            mAppsAdapter.setItemIteratorController(null);
            mAppsAdapter = null;
        }

        if (mItemClickListener != null) {
            mItemClickListener.clear();
        }

        mCategoryDataHolder.unsubscribeOnApplicationsChangeListener(mAppDrawerService);

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
        mCategoriesScrollPositionMap = null;
        mChildKnobInputInitialized = null;
        super.onDestroy();
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView: " + this);
        if (mSortButton != null) {
            mSortButton.setOnClickListener(null);
            mSortButton = null;
        }

        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.removeItemDecoration(mDecoration);
            recyclerView.removeOnScrollListener(mScrollListener);
        }
        if (mCategoryAppBackButton != null) {
            mCategoryAppBackButton.setOnClickListener(null);
            mCategoryAppBackButton = null;
        }
        super.onDestroyView();
    }

    @Override
    protected boolean isFragmentScrollable() {
        return true;
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (!isVisibleToUser) {
            ItemIteratorController iic = getItemIteratorController();
            if (iic != null) {
                iic.unSelectAndUnsubscribe();
            }
        }
    }

    private void onBackButtonClick(View v) {
        FragmentManager fm = getFragmentManager();
        if (fm != null) {
            fm.popBackStack();
        }
    }

    public void setIdName(@NonNull String stringIdName) {
        GLog.d(TAG, "setIdName: stringIdName = " + stringIdName);
        if (TextUtils.equals(stringIdName, mCategoryName)) {
            return;
        }
        mCategoryName = stringIdName;
        RecyclerView recyclerView = getRecyclerView();
        if (mAppsAdapter != null) {
            List<R1LApplication> apps = mCategoryDataHolder.getApplication(mCategoryName);
            updateItemIteratorConfig(apps);
            mAppsAdapter.updateDataSet(apps, null);
            mAppsAdapter.notifyDataSetChanged();
            if (recyclerView != null) {
                final int position = mCategoriesScrollPositionMap.containsKey(mCategoryName) ?
                        mCategoriesScrollPositionMap.get(mCategoryName) : 0;
                recyclerView.setAdapter(mAppsAdapter);
                recyclerView.scrollBy(0, position);
            }
        }
        initHeader(getView());
        reInitSelectedPosition();
    }

    private void reInitSelectedPosition() {
        ItemIteratorController iIC = getItemIteratorController();
        if (iIC != null) {
            iIC.unSelectAndUnsubscribe();
        }
    }

    private void initDataChangeListener() {
        if (mCategoryListener != null) {
            return;
        }
        mCategoryListener = () -> {
            if (mCategoryDataHolder != null && mCategoryName != null) {
                List<R1LApplication> application = mCategoryDataHolder.getApplication(mCategoryName);
                updateAdapterDataInternal(application, null);
            }
        };
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(CATEGORIES_SCROLL_POSITION_KEY, mCategoriesScrollPositionMap);
    }

    static class ApplicationAlphabeticComparator implements Comparator<R1LApplication> {
        @Override
        public int compare(R1LApplication o1, R1LApplication o2) {
            if (o1 == o2) {
                return 0;
            }
            if (o1 == null) {
                return 1;
            }
            if (o2 == null) {
                return -1;
            }
            if (o1.getLabel() == null && o2.getLabel() == null) {
                return 0;
            }
            if (o1.getLabel() == null) {
                return 1;
            }
            if (o2.getLabel() == null) {
                return -1;
            }
            return o1.getLabel().compareToIgnoreCase(o2.getLabel());
        }
    }

    public void subscribeChildKnobReady(CategoryTwoPanelFragment.ChildKnobInputInitialized callback) {
        mChildKnobInputInitialized = callback;
        ServiceConnectionManager.ExternalKnobInputCallback externalKnobInputCallback = getExternalKnobInputCallback();
        if (externalKnobInputCallback != null) {
            mChildKnobInputInitialized.onInitialized(externalKnobInputCallback);
        }
    }

    @Override
    protected void initItemIteratorController(@NonNull View view) {
        super.initItemIteratorController(view);
        if (mChildKnobInputInitialized != null) {
            mChildKnobInputInitialized.onInitialized(getExternalKnobInputCallback());
        }
    }
    @Override
    protected int getStartDistanceOffsetId() {
        return R.dimen.category_page_fragment_scroller_offset_start;
    }
}

