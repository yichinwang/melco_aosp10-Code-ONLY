/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.CategoriesAdapter;
import com.mitsubishielectric.ahu.appdrawer.data.CategoryDataHolder;
import com.mitsubishielectric.ahu.appdrawer.utils.VerticalItemDivider;
import com.mitsubishielectric.ahu.appdrawer.data.view.AppsLinearLayoutManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.CategoryItemsIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.IteratorConfig;

import java.util.Arrays;

import static com.mitsubishielectric.ahu.appdrawer.fragments.CategoryBaseFragment.CATEGORY_TAG;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class CategoryOnePanelFragment extends com.mitsubishielectric.ahu.appdrawer.fragments.BaseTabFragment implements CategoriesAdapter.OnCategoryClickListener {

    private static final String TAG = CategoryOnePanelFragment.class.getSimpleName();

    private VerticalItemDivider mItemDecoration;
    private CategoriesAdapter mCategoriesAdapter;

    private View mProgressBar;
    private View mProgressText;
    private View mProgressSubtext;

    private CategoryDataHolder mCategoryDataHolder;
    private CategoryDataHolder.CategoryListener mCategoryListener;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;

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
    }

    private void initCategoryDataHolder() {
        String[] categoriesList = getResources().getStringArray(
                hmi.common.resources.R.array.appdrawer_categories);
        mCategoryDataHolder = new CategoryDataHolder(Arrays.asList(categoriesList));
        mCategoryListener = () -> {
            if (mCategoryDataHolder.isEmpty()) {
                setProgressVisibility(View.VISIBLE);
            } else {
                if (mCategoriesAdapter != null) {
                    mCategoriesAdapter.setCategories(mCategoryDataHolder.getActualCategories());
                    mCategoriesAdapter.notifyDataSetChanged();
                }
                setProgressVisibility(View.GONE);
                getItemIteratorController().setItemIteratorConfig(
                        IteratorConfig.createCategoryIteratorConfig(
                                mCategoryDataHolder.getActualCategories()));
            }
        };
    }


    @Override
    protected int getRecyclerViewId() {
        return R.id.category_recycler_view;
    }

    @Override
    public void onStop() {
        super.onStop();
        if (getItemIteratorController() != null) {
            getItemIteratorController().unSelectAndUnsubscribe();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View mRootView = inflater.inflate(R.layout.category_one_panel_fragment, container, false);
        initRecyclerView(mRootView, savedInstanceState);

        mProgressBar = mRootView.findViewById(R.id.tab_progress);
        mProgressText = mRootView.findViewById(R.id.tab_progress_text);
        mProgressSubtext = mRootView.findViewById(R.id.tab_progress_subtext);
        GLog.w(TAG, "onCreateView");
        return mRootView;
    }


    @Override
    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        super.initRecyclerView(view, savedInstanceState);
        initDecorator();
    }

    private void setProgressVisibility(int visibility) {
        if (mProgressBar != null && mProgressText != null && mProgressSubtext != null) {
            mProgressBar.setVisibility(visibility);
            mProgressText.setVisibility(visibility);
            mProgressSubtext.setVisibility(visibility);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mCategoryDataHolder.add(mCategoryListener);
    }

    private void initDecorator() {
        if (mItemDecoration == null) {
            mItemDecoration = new VerticalItemDivider(getContext(),
                    getContext().getResources().getDimensionPixelSize(
                            hmi.common.resources.R.dimen.apps_categories_item_divider_height));
            mItemDecoration.setDrawable(new ColorDrawable(getContext().getResources()
                    .getColor(hmi.common.resources.R.color.color_master_transparent, getContext().getTheme())));
            getRecyclerView().addItemDecoration(mItemDecoration);
        }

    }

    @Override
    protected void initAdapter(View view) {
        GLog.w(TAG, "initAdapter()");
        if (mCategoriesAdapter == null) {
            mCategoriesAdapter = new CategoriesAdapter();
            mCategoriesAdapter.setOnCategoryClickListener(this);
            mCategoriesAdapter.setCategories(mCategoryDataHolder.getActualCategories());
            mCategoriesAdapter.setItemIteratorController(getItemIteratorController());
        }
        getRecyclerView().setAdapter(mCategoriesAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mCategoriesAdapter != null) {
            mCategoriesAdapter.setItemIteratorController(getItemIteratorController());
        }
    }

    @Override
    protected RecyclerView.LayoutManager createLayoutManager() {
        AppsLinearLayoutManager appsLinearLayoutManager = new AppsLinearLayoutManager(getContext());
        setDisableScrollLayoutManager(appsLinearLayoutManager);
        return appsLinearLayoutManager;
    }

    @Override
    protected int getMaxAppForPageResId() {
        return R.integer.max_category_per_page;
    }

    @Override
    public void onDestroyView() {
        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.removeItemDecoration(mItemDecoration);
        }
        mCategoryDataHolder.remove(mCategoryListener);
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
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

    public void onCategoryClick(int position, String category) {
        openFragment(category);
    }

    private void openFragment(String stringIdName) {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            GLog.d(TAG, "activity == null");
            return;
        }
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        CategoryPageFragment fragment = (CategoryPageFragment) fragmentManager.findFragmentByTag(CATEGORY_TAG);
        if (fragment == null) {
            fragment = CategoryPageFragment.newInstance(stringIdName);
        } else {
            fragment.setIdName(stringIdName);
        }
        if (mDisplayType.equals(Constants.DISPLAY_TYPE_7_INCH) ||
                mDisplayType.equals(Constants.DISPLAY_TYPE_10_1_INCH_PORT)) {
            View placeholder = activity.findViewById(R.id.content_container);
            if (placeholder == null) {
                GLog.d(TAG, "No view with id R.id.content_container," +
                        " possibly fragment opened from another activity");
                return;
            }
            fragmentTransaction.replace(R.id.content_container, fragment, CATEGORY_TAG);
        } else {
            View placeholder = activity.findViewById(R.id.container_category_content);
            if (placeholder == null) {
                GLog.d(TAG, "No view with id R.id.container_category_content," +
                        " possibly fragment opened from another activity");
                return;
            }
            fragmentManager.registerFragmentLifecycleCallbacks(new FragmentManager.FragmentLifecycleCallbacks() {
                @Override
                public void onFragmentViewDestroyed(FragmentManager fm, Fragment f) {
                    super.onFragmentViewDestroyed(fm, f);
                    if (f instanceof CategoryPageFragment) {
                        RecyclerView recyclerView = getRecyclerView();
                        if (recyclerView != null && recyclerView.getVisibility() == View.GONE) {
                            recyclerView.setVisibility(View.VISIBLE);
                            fragmentManager.unregisterFragmentLifecycleCallbacks(this);
                        }
                    }
                }
            }, false);
            fragmentTransaction.replace(R.id.container_category_content, fragment, CATEGORY_TAG);
            getRecyclerView().setVisibility(View.GONE);
        }
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }

    public interface OnCategoryChosenListener {
        void openCategory(String category);
    }
}
