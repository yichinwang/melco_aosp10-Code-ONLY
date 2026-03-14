/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.05.20
 */
public interface ObservableViewMvc<ListenerType> extends ViewMvc {

    void subscribe(ListenerType listener);

    void unsubscribe(ListenerType listener);
}
