package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.appdrawer.adapters.CategoriesAdapter;
import com.mitsubishielectric.ahu.appdrawer.data.view.AppsLinearLayoutManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.List;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
abstract class CategoryBaseFragment extends BaseTabFragment {
    private static final String TAG = CategoryBaseFragment.class.getSimpleName();
    protected static final String CATEGORY_TAG = "CategoryPageFragment";

    private CategoryOnePanelFragment.OnCategoryChosenListener mCategoryChosenListener;
    private CategoriesAdapter mCategoriesAdapter;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof CategoryOnePanelFragment.OnCategoryChosenListener) {
            mCategoryChosenListener = (CategoryOnePanelFragment.OnCategoryChosenListener) context;
        } else {
            GLog.w(TAG, context.toString() + " must implement OnCategoryChosenListener");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    protected RecyclerView.LayoutManager createLayoutManager() {
        AppsLinearLayoutManager appsLinearLayoutManager = new AppsLinearLayoutManager(getContext());
        setDisableScrollLayoutManager(appsLinearLayoutManager);
        return appsLinearLayoutManager;
    }

    @Override
    public LinearLayoutManager getLayoutManager() {
        return (AppsLinearLayoutManager) super.getLayoutManager();
    }

    protected void onCategoryClick(int position, String category) {
        ItemIteratorController iic = getItemIteratorController();
        if (mCategoryChosenListener != null) {
            mCategoryChosenListener.openCategory(category);
        }
    }

    protected CategoriesAdapter getCategoriesAdapter() {
        return mCategoriesAdapter;
    }

    @Override
    protected void initAdapter(View view) {
        if (mCategoriesAdapter == null) {
            mCategoriesAdapter = new CategoriesAdapter();
            mCategoriesAdapter.setOnCategoryClickListener(this::onCategoryClick);
        }
        getRecyclerView().setAdapter(mCategoriesAdapter);
    }

    protected final void updateAdapter(List<String> data) {
        if (mCategoriesAdapter != null) {
            mCategoriesAdapter.setCategories(data);
            mCategoriesAdapter.notifyDataSetChanged();
        }
    }

    @Override
    protected void initScrollController(@NonNull View view) {
        //no use
    }

    protected final int getSelectedCategoryPosition() {
        return mCategoriesAdapter == null ? 0 : mCategoriesAdapter.getSelectedPosition();
    }

}
