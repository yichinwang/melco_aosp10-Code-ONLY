/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    BasePresenter.java
/// @brief   BasePresenter.
/// @details BasePresenter.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.showprojection.presenter;

/**
 * Base Presenter provide initialization.
 */
public interface BasePresenter {

    /**
     * Init LinkManager.
     *
     */
    public void init();

    /**
     * Release LinkManager and remove LinkListener.
     */
    public void release();

}
