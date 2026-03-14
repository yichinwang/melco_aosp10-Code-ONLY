/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage;

import androidx.annotation.NonNull;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.os.Bundle;
import android.view.View;

import com.mitsubishielectric.ahu.launcher.presentation.navigation.VisibleHintSettable;
/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public abstract class BaseHomePageFragment extends Fragment
        implements Comparable<BaseHomePageFragment>, VisibleHintSettable {

    private int mPageIndex;
    private final int mUniqueId = View.generateViewId();
    private HomePageViewListener mListener;

    public int getPageIndex() {
        return mPageIndex;
    }

    public void setPageIndex(final int index) {
        mPageIndex = index;
    }

    public int getUniqueId() {
        return mUniqueId;
    }

    public abstract Bitmap getHomePageContentSnapshot();

    @Override
    public int compareTo(@NonNull BaseHomePageFragment that) {
        return mPageIndex - that.getPageIndex();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof HomePageViewListener) {
            mListener = (HomePageViewListener) context;
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mListener != null) {
            mListener.onHomePageViewCreated();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mListener != null) {
            mListener.onHomePageViewDestroyed();
        }
    }

    public interface HomePageViewListener {
        void onHomePageViewCreated();
        void onHomePageViewDestroyed();
    }
}
