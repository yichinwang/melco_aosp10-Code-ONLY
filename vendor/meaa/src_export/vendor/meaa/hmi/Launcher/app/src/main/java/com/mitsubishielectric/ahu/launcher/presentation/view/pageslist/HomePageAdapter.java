/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist;

import android.content.Context;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.BaseHomePageFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.HomePageFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.ManagePagesFragment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class HomePageAdapter extends FragmentPagerAdapter {
    private static final String TAG = HomePageAdapter.class.getSimpleName();

    private final List<BaseHomePageFragment> mPageFragments = new ArrayList<>();
    private final Context mContext;

    HomePageAdapter(FragmentManager manager, Context context) {
        super(manager);
        mContext = context;
    }

    public static HomePageFragment create(Context context, int pageIndex, PageLayoutType layoutType,
                                          HomePagesHolder homePagesHolder) {
        HomePageFragment homePageFragment = (HomePageFragment) Fragment.instantiate(context,
                HomePageFragment.class.getName());
        HomePageFragment.setHomePagesHolder(homePagesHolder);
        homePageFragment.setArguments(HomePageFragment.createBundle(pageIndex, layoutType));
        return homePageFragment;
    }

    private void initData(List<Page> pages, HomePagesHolder homePagesHolder) {
        for (int index = 0; index < pages.size(); index++) {
            Page page = pages.get(index);

            String logString = String.format(Locale.US, "initData: page_%d: %s", index, page);
            GLog.d(TAG, logString);

            final HomePageFragment homePageFragment = create(mContext, index, page.getLayoutType(),
                    homePagesHolder);
            mPageFragments.add(index, homePageFragment);
        }
        addManagePageFragmentIfNeeded();
        notifyDataSetChanged();
    }

    void addNewPage(BaseHomePageFragment fragment) {
        String logString = String.format(Locale.US, "addNewPage(%s)", fragment);
        GLog.d(TAG, logString);

        boolean needToAddManagePage =
                mContext.getResources().getBoolean(R.bool.add_manage_page_to_list_of_pages);

        int insertIndex = mPageFragments.size();
        if (needToAddManagePage) {
            insertIndex--;
        }

        mPageFragments.add(insertIndex, fragment);
        updatePageIndexesFrom(mPageFragments.size() - 1);
    }

    void removePage(int pageIndex) {
        String logString = String.format(Locale.US, "removePage(%d)", pageIndex);
        GLog.d(TAG, logString);

        mPageFragments.remove(pageIndex);
        updatePageIndexesFrom(pageIndex);
    }

    void removePages(final List<Integer> pageIndexesToRemove) {
        Iterator<BaseHomePageFragment> iterator = mPageFragments.iterator();

        int pageIndex = 0;
        while (iterator.hasNext()) {
            iterator.next();
            if (pageIndexesToRemove.contains(pageIndex)) {
                iterator.remove();

                String logString = String.format(Locale.US, "removePages(%d)", pageIndex);
                GLog.d(TAG, logString);
            }
            pageIndex++;
        }

        updatePageIndexesFrom(0);
    }

    private void updatePageIndexesFrom(final int pageIndex) {
        if (mPageFragments.isEmpty()) {
            GLog.d(TAG, "updatePageIndexesFrom(" + pageIndex + ") mPageFragments is empty");
            return;
        }
        String logString = String.format(Locale.US, "updatePageIndexesFrom(%d)", pageIndex);
        GLog.d(TAG, logString);

        for (int i = pageIndex; i < mPageFragments.size(); i++) {
            mPageFragments.get(i).setPageIndex(i);
        }

        BaseHomePageFragment lastPage = mPageFragments.get(mPageFragments.size() - 1);
        if (lastPage instanceof ManagePagesFragment) {
            ((ManagePagesFragment) lastPage).refreshButtons();
        }
    }

    private void addManagePageFragmentIfNeeded() {
        boolean needToAddManagePage =
                mContext.getResources().getBoolean(R.bool.add_manage_page_to_list_of_pages);
        if (needToAddManagePage) {
            ManagePagesFragment managePagesFragment = (ManagePagesFragment)
                    Fragment.instantiate(mContext, ManagePagesFragment.class.getName());
            mPageFragments.add(managePagesFragment);
            managePagesFragment.setPageIndex(mPageFragments.size() - 1);
        }

        String logString = String.format(Locale.US, "addManagePageFragmentIfNeeded(%b)", needToAddManagePage);
        GLog.d(TAG, logString);
    }

    @Override
    public BaseHomePageFragment getItem(int position) {
        return mPageFragments.get(position);
    }

    @Override
    public int getCount() {
        return mPageFragments.size();
    }

    public List<BaseHomePageFragment> getData() {
        return mPageFragments;
    }

    void clearData() {
        GLog.d(TAG, "clearData()");
        mPageFragments.clear();
        notifyDataSetChanged();
    }

    void reInitData(List<Page> pages, HomePagesHolder homePagesHolder) {
        String logString = String.format(Locale.US, "reInitData(%s)", pages);
        GLog.d(TAG, logString);

        mPageFragments.clear();
        initData(pages, homePagesHolder);
    }

    void updateIndexes(final List<Integer> newIndexes) {
        for (int i = 0; i < newIndexes.size(); i++) {
            int newIndex = newIndexes.get(i);
            mPageFragments.get(i).setPageIndex(newIndex);

            String logString = String.format(Locale.US, "updateIndexes(%d -> %d)", i, newIndex);
            GLog.d(TAG, logString);
        }
        Collections.sort(mPageFragments);
        notifyDataSetChanged();
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        String logString = String.format(Locale.US, "getItemPosition(%s)", object);
        GLog.d(TAG, logString);

        if (mPageFragments.indexOf(object) == -1) {
            return POSITION_NONE;
        }

        if (object instanceof BaseHomePageFragment) {
            return ((BaseHomePageFragment) object).getPageIndex();
        }

        return POSITION_NONE;
    }

    @Override
    public long getItemId(int position) {
        BaseHomePageFragment fragment = mPageFragments.get(position);
        int result = fragment.getUniqueId();

        String logString = String.format(Locale.US, "getItemId(%d) => %d", position, result);
        GLog.d(TAG, logString);

        return result;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        String logString = String.format(Locale.US, "destroyItem(%d, %s)", position, object);
        GLog.d(TAG, logString);
        super.destroyItem(container, position, object);
        int pageIndex = getItemPosition(object);
        if (pageIndex != POSITION_NONE) {
            removePage(pageIndex);
        }
    }
}
