/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 02.07.20
 * <p>
 * Links indexes of
 * currentPage in ViewPager(mPageIndex) with
 * currentPage in RecyclerView (mPagePreviewIndex)
 */
public class CurrentPageIndex {

    private final int mPageIndex;
    private final int mPagePreviewIndex;

    public CurrentPageIndex(final int pageIndex, final int pagePreviewIndex) {
        mPageIndex = pageIndex;
        mPagePreviewIndex = pagePreviewIndex;
    }

    public int getPageIndex() {
        return mPageIndex;
    }

    public int getPagePreviewIndex() {
        return mPagePreviewIndex;
    }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "CurrentPageIndex{ mPageIndex(%d) -> mPagePreviewIndex(%d) }",
                mPageIndex, mPagePreviewIndex);
    }
}
