/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.common;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public abstract class BasePresenter<T> {
    private T mView;

    protected T getView() {
        return mView;
    }

    public void setView(T view) {
        mView = view;
    }
}