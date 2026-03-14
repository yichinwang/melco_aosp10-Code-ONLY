/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.controllers.ScrollResetController;
import com.mitsubishielectric.ahu.appdrawer.data.CategoryDataHolder;
import com.mitsubishielectric.ahu.appdrawer.data.view.AppsLinearLayoutManager;
import com.mitsubishielectric.ahu.appdrawer.utils.VerticalItemDivider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public class CategoryTwoPanelFragment extends CategoryBaseFragment {

    private static final String TAG = CategoryTwoPanelFragment.class.getSimpleName();
    private static final String CATEGORY_TAG = "CategoryTwoPanelFragment";
    private static final int ONE_STEP_SCROLL = 1;
    public static final String KEY_SELECTED_CATEGORY_POSITION = "selected_category_position";

    private View mButtonDown;
    private View mButtonUp;
    private View mProgressBar;
    private View mProgressText;
    private View mProgressSubtext;
    private ViewGroup.MarginLayoutParams mRecyclerViewLayoutParams;
    private String mCurrentCategory;
    private List<String> mAllCategories = Collections.emptyList();
    private CategoryDataHolder mCategoryDataHolder;
    private CategoryDataHolder.CategoryListener mCategoryListener;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private VerticalItemDivider mItemDecoration;
    private int mMaxCategoryPerPage = 0;
    private int mRecyclerViewMargin;
    private ChildKnobInputInitialized mChildKnobInputInitialized;
    private ItemIteratorController mChildItemIterator;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String[] categoriesList = getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_categories);
        mCategoryDataHolder = new CategoryDataHolder(Arrays.asList(categoriesList));
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            mCategoryDataHolder.subscribeOnApplicationsChangeListener(mAppDrawerService);
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
        mRecyclerViewMargin = getContext().getResources()
                .getDimensionPixelSize(hmi.common.resources.R.dimen.category_two_panel_category_rv_margin_hight);
        mMaxCategoryPerPage = getResources().getInteger(R.integer.max_category_per_page);
        mCategoryListener = () -> {
            if (mCategoryDataHolder.isEmpty()) {
                setProgressVisibility(View.VISIBLE);
            } else {
                List<String> previousCategories = new ArrayList<>(mAllCategories);
                mAllCategories = mCategoryDataHolder.getActualCategories();
                updateAdapter(mAllCategories);
                openDefaultCategory();
                setProgressVisibility(View.GONE);
                updateVisibleCategories(previousCategories, mAllCategories);
            }
        };
        mChildKnobInputInitialized = new ChildKnobInputInitialized() {
            @Override
            public void onInitialized(ServiceConnectionManager.ExternalKnobInputCallback knobInputCallback) {
                setExternalKnobInputCallback(knobInputCallback);
            }

            @Override
            public void onItemIteratorReady(ItemIteratorController itemIteratorController) {
                mChildItemIterator = itemIteratorController;
            }
        };
    }

    @Override
    void onScrollReset() {
        super.onScrollReset();
        resetSelectedPosition();
    }

    private void resetSelectedPosition() {
        getCategoriesAdapter().setSelectedPosition(0);
        getCategoriesAdapter().notifyDataSetChanged();
        openDefaultCategory();
        onClickUp(ONE_STEP_SCROLL);
    }

    private void updateVisibleCategories(List<String> prevCategories, List<String> newCategories) {
        if (prevCategories.size() < newCategories.size()) {
            if (mButtonUp.getVisibility() == View.VISIBLE
                    && mButtonDown.getVisibility() == View.GONE) {
                onClickDown(ONE_STEP_SCROLL);
            }
        }
    }

    private void initDecorator() {
        if (mItemDecoration == null) {
            mItemDecoration = new VerticalItemDivider(getContext(),
                    getContext().getResources().getDimensionPixelSize(R.dimen.apps_categories_item_divider_height));
            mItemDecoration.setDrawable(new ColorDrawable(getContext().getResources()
                    .getColor(hmi.common.resources.R.color.color_master_transparent, getContext().getTheme())));
            getRecyclerView().addItemDecoration(mItemDecoration);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        ViewGroup mRootView = (ViewGroup) inflater.inflate(
                R.layout.category_two_panel_fragment, container, false);
        initRecyclerView(mRootView, savedInstanceState);
        mProgressBar = mRootView.findViewById(R.id.tab_progress);
        mProgressText = mRootView.findViewById(R.id.tab_progress_text);
        mProgressSubtext = mRootView.findViewById(R.id.tab_progress_subtext);
        getCategoriesAdapter().setHighlightSelectedItem(true);

        GLog.w(TAG, "onCreateView");
        return mRootView;
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.category_recycler_view;
    }

    @Override
    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        super.initRecyclerView(view, savedInstanceState);
        initDecorator();
        disableScrollForRecyclerView();
        initOnLayoutCompletedListener();
    }

    private void disableScrollForRecyclerView() {
        if (getLayoutManager() instanceof AppsLinearLayoutManager) {
            GLog.d(TAG, "Scroll disabled for CategoryTwoPanelFragment");
            ((AppsLinearLayoutManager) getLayoutManager()).enableScroll(false);
        }
    }

    private void initOnLayoutCompletedListener() {
        if (getLayoutManager() instanceof AppsLinearLayoutManager) {
            ((AppsLinearLayoutManager) getLayoutManager())
                    .setOnLayoutCompletedListener(this::showHideUpDownButtons);
        }
    }

    private void clearOnLayoutCompletedListener() {
        if (getLayoutManager() instanceof AppsLinearLayoutManager) {
            ((AppsLinearLayoutManager) getLayoutManager())
                    .setOnLayoutCompletedListener(null);
        }
    }

    @Override
    public void onDestroyView() {
        mCategoryDataHolder.remove(mCategoryListener);
        if (mButtonUp != null) {
            mButtonUp.setOnClickListener(null);
            mButtonUp = null;
        }
        if (mButtonDown != null) {
            mButtonDown.setOnClickListener(null);
            mButtonDown = null;
        }
        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.removeItemDecoration(mItemDecoration);
        }
        mRecyclerViewLayoutParams = null;
        clearOnLayoutCompletedListener();
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        mCurrentCategory = null;
        mCategoryDataHolder.unsubscribeOnApplicationsChangeListener(mAppDrawerService);

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }

        super.onDestroy();
    }

    @Override
    protected boolean isFragmentScrollable() {
        return true;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final int step = getContext().getResources().getInteger(R.integer.step_for_category_scroll);
        mButtonUp = view.findViewById(R.id.scroll_button_up);
        mButtonDown = view.findViewById(R.id.scroll_button_down);
        mButtonUp.setOnClickListener(v -> onClickUp(step));
        mButtonDown.setOnClickListener(v -> onClickDown(step));
        mRecyclerViewLayoutParams = (ViewGroup.MarginLayoutParams) getRecyclerView().getLayoutParams();
        mCategoryDataHolder.add(mCategoryListener);

        if (savedInstanceState != null && ScrollResetController.getInstance().shouldRestoreState()) {
            int selectedPosition = savedInstanceState.getInt(KEY_SELECTED_CATEGORY_POSITION, 0);
            getCategoriesAdapter().setSelectedPosition(selectedPosition);
            getCategoriesAdapter().notifyDataSetChanged();
        }
        openDefaultCategory();
    }

    private void showHideUpDownButtons() {
        if (getContext() == null || mCategoryDataHolder.isEmpty()) {
            return;
        }
        final int step = getContext().getResources()
                .getInteger(R.integer.step_for_category_scroll);
        LinearLayoutManager layoutManager = getLayoutManager();
        GLog.d(TAG, "showHideUpDownButtons: mMaxCategoryPerPage " + mMaxCategoryPerPage
                + " step: " + step);
        if (layoutManager.getItemCount() <= mMaxCategoryPerPage) {
            setButtonUpVisible(false);
            setButtonDownVisible(false);
        } else if (layoutManager.findFirstCompletelyVisibleItemPosition() == 0
                && mAllCategories.size() > mMaxCategoryPerPage) {
            setButtonDownVisible(true);
        } else if (layoutManager.findLastCompletelyVisibleItemPosition() + step
                > layoutManager.getItemCount()) {
            layoutManager.scrollToPosition(layoutManager.getItemCount() - 1);
            setButtonUpVisible(true);
            setButtonDownVisible(false);
        } else {
            //no-op
        }
    }

    private void setButtonUpVisible(boolean isVisible) {
        if (isVisible) {
            mButtonUp.setVisibility(View.VISIBLE);
            mRecyclerViewLayoutParams.topMargin = mRecyclerViewMargin;
        } else {
            mButtonUp.setVisibility(View.GONE);
            mRecyclerViewLayoutParams.topMargin = 0;
        }
        getRecyclerView().setLayoutParams(mRecyclerViewLayoutParams);
    }

    private void setButtonDownVisible(boolean isVisible) {
        if (isVisible) {
            mButtonDown.setVisibility(View.VISIBLE);
            mRecyclerViewLayoutParams.bottomMargin = mRecyclerViewMargin;
        } else {
            mButtonDown.setVisibility(View.GONE);
            mRecyclerViewLayoutParams.bottomMargin = 0;
        }
        getRecyclerView().setLayoutParams(mRecyclerViewLayoutParams);
    }

    private void openDefaultCategory() {
        //By default, at the first start, a category with 0 position will open.
        if (!mAllCategories.isEmpty()) {
            openFragment(mAllCategories.get(getSelectedCategoryPosition()));
        }
    }

    private void setProgressVisibility(int visibility) {
        if (mProgressBar != null && mProgressText != null && mProgressSubtext != null) {
            mProgressBar.setVisibility(visibility);
            mProgressText.setVisibility(visibility);
            mProgressSubtext.setVisibility(visibility);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        GLog.d(TAG, "onResume()");
    }

    @Override
    protected void onCategoryClick(int position, String category) {
        openFragment(category);
        getCategoriesAdapter().notifyDataSetChanged();
    }

    private void openFragment(String stringName) {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            GLog.d(TAG, "activity == null");
            return;
        }
        if (stringName.equals(mCurrentCategory)) {
            GLog.d(TAG, "openFragment the same category");
            return;
        }
        mCurrentCategory = stringName;
        View placeholder = activity.findViewById(R.id.category_apps_container);
        if (placeholder == null) {
            GLog.d(TAG, "No view with id R.id.category_apps_container," +
                    " possibly fragment opened from another activity");
            return;
        }
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        CategoryPageFragment fragmentPageFragment = (CategoryPageFragment) fragmentManager.findFragmentByTag(CATEGORY_TAG);
        if (fragmentPageFragment == null) {
            fragmentPageFragment = CategoryPageFragment.newInstance(stringName);
            fragmentTransaction.replace(R.id.category_apps_container, fragmentPageFragment, CATEGORY_TAG);
            fragmentTransaction.addToBackStack(null);
        } else {
            fragmentPageFragment.setIdName(stringName);
            fragmentTransaction.show(fragmentPageFragment);
        }
        fragmentPageFragment.subscribeChildKnobReady(mChildKnobInputInitialized);
        fragmentTransaction.commitAllowingStateLoss();
    }

    private void onClickDown(int step) {
        LinearLayoutManager layoutManager = getLayoutManager();
        final int lastCompletelyVisibleItemPosition = layoutManager.findLastVisibleItemPosition() + step;
        GLog.d(TAG, "onClickDown: lastCompletelyVisibleItemPosition " + lastCompletelyVisibleItemPosition);
        if (lastCompletelyVisibleItemPosition < mAllCategories.size()) {
            layoutManager.scrollToPosition(lastCompletelyVisibleItemPosition);
        } else {
            GLog.d(TAG, "onClickDown: up visible");
            setButtonUpVisible(true);
            setButtonDownVisible(false);
            layoutManager.scrollToPosition(layoutManager.getItemCount() - 1);
        }
    }

    private void onClickUp(int step) {
        LinearLayoutManager layoutManager = getLayoutManager();
        final int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition() - step;
        GLog.d(TAG, "onClickUp: firstVisibleItemPosition " + firstVisibleItemPosition + " Step " + step);
        if (layoutManager.getItemCount() > mMaxCategoryPerPage) {
            if (firstVisibleItemPosition > 0) {
                if (mButtonDown.getVisibility() == View.GONE) {
                    GLog.d(TAG, "onClickUp: mButtonDown visible");
                    setButtonDownVisible(true);
                }
                layoutManager.scrollToPosition(firstVisibleItemPosition);
            } else {
                GLog.d(TAG, "onClickUp: mButtonUp Gone");
                setButtonUpVisible(false);
                setButtonDownVisible(true);
                layoutManager.scrollToPosition(0);
            }
        } else {
            setButtonUpVisible(false);
            setButtonDownVisible(false);
            layoutManager.scrollToPosition(0);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(KEY_SELECTED_CATEGORY_POSITION, getCategoriesAdapter().getSelectedPosition());
        super.onSaveInstanceState(outState);
    }

    @Override
    public ItemIteratorController getItemIteratorController() {
        return mChildItemIterator;
    }


    public interface ChildKnobInputInitialized {
        void onInitialized(ServiceConnectionManager.ExternalKnobInputCallback knobInputCallback);
        void onItemIteratorReady(ItemIteratorController itemIteratorController);
    }
}

