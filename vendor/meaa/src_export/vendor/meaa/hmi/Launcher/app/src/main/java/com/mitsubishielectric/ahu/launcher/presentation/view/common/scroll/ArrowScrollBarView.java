/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import android.content.Context;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;

import com.mitsubishielectric.ahu.launcher.R;


/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 16/03/20.
 */
public class ArrowScrollBarView extends ConstraintLayout
        implements ArrowScrollView {

    private ConstraintLayout mArrowScrollBarContainer;
    private ImageView mArrowUp;
    private ImageView mArrowDown;
    private VerticalScrollBar mScrollBar;
    private ScrollController mScrollController;

    public ArrowScrollBarView(Context context) {
        super(context);
        init(context);
    }

    public ArrowScrollBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ArrowScrollBarView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        inflater.inflate(R.layout.scroll_bar_layout, this, true);

        mArrowScrollBarContainer = findViewById(R.id.arrows_scroll_bar_layout);
        mArrowUp = findViewById(R.id.scroll_arrow_up);
        mArrowDown = findViewById(R.id.scroll_arrow_down);
        mScrollBar = findViewById(R.id.scroll_bar_external);
    }


    @Override
    public void init(RecyclerView recyclerView) {
        mScrollController = new ScrollController();
        mScrollController.setRecyclerView(recyclerView);
        mScrollController.setScrollView(this);
    }

    @Override
    public void useInternalScrollBar(boolean isInternalScrollBar) {
        mScrollBar.setVisibility(GONE);
        mScrollBar = isInternalScrollBar ?
                findViewById(R.id.scroll_bar_internal) : findViewById(R.id.scroll_bar_external);
        mScrollBar.setVisibility(VISIBLE);
    }

    @Override
    public ImageView getArrowDown() {
        return mArrowDown;
    }

    @Override
    public ImageView getArrowUp() {
        return mArrowUp;
    }

    @Override
    public VerticalScrollBar getScrollBar() {
        return mScrollBar;
    }

    @Override
    public void setItemRVItemParams(int numberOfVisibleItems, int itemHeight, int itemMargin) {
        mScrollController.setRVItemParams(numberOfVisibleItems, itemHeight, itemMargin);
    }

    @Override
    public void clear() {
        mScrollController.clear();
    }

    @Override
    public void updateScrollVisibility(boolean isListScrolled) {
        mArrowScrollBarContainer.setVisibility(isListScrolled ? VISIBLE : GONE);
    }
}
