/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.05.20
 */
public abstract class BaseObservableViewMvc<ListenerType> extends BaseViewMvc
        implements ObservableViewMvc<ListenerType> {

    private Set<ListenerType> mListeners = new HashSet<>();

    @Override
    public final void subscribe(ListenerType listener) {
        mListeners.add(listener);
    }

    @Override
    public final void unsubscribe(ListenerType listener) {
        mListeners.remove(listener);
    }

    protected final Set<ListenerType> getListeners() {
        return Collections.unmodifiableSet(mListeners);
    }
}
