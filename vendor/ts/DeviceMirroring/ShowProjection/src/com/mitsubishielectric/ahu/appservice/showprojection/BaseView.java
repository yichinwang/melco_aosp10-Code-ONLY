/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    BaseView.java
/// @brief   BaseView.
/// @details BaseView.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection;

/**
 * Base view set presenter.
 */
public interface BaseView<T> {

    /**
     * Set presenter for current view.
     *
     * @param presenter set presenter for view.
     */
    void setPresenter(T presenter);
}
