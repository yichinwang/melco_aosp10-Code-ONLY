/**
 * @file       DealerModeMainPresenterTest.java
 * @brief      This file contains test implementation of DealerModeMainPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeMainModel;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.DealerModeMainFragment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;


import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DealerModeMainPresenter class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeMainPresenterTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * variable to store mock object of DealerModeMainPresenter.
     */
    @InjectMocks
    DealerModeMainPresenter mDealerModeMainPresenter;

    /**
     * variable to store mock object of DealerModeMainModel.
     */
    @Mock
    DealerModeMainModel mDealerModeMainModel;

    /**
     * variable to store mock object of DealerModeMainFragment.
     */
    @Mock
    DealerModeMainFragment mDealerModeMainFragment;

    /**
     * Variable to hold invalid DealerMode view id
     */
    private static final int INVALID_DEALER_MODE_VIEW_ID = -1;

    /**
     * Variable to hold DealerModeMainView Context value
     */
    @Mock
    private Context mContext ;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test loadDealerModeListView for invalidView.
     */
    @Test
    public void test_loadDealerModeListView_invalidView() {
        when(mDealerModeMainModel.getActiveDealerModeView()).thenReturn(INVALID_DEALER_MODE_VIEW_ID);
        mDealerModeMainPresenter.loadDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).
                updateDealerModeDetailsView();
    }

    /**
     * Method to test loadDealerModeListView for listView.
     */
    @Test
    public void test_loadDealerModeListView_listView() {
        when(mDealerModeMainModel.getActiveDealerModeView()).thenReturn(DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW);
        mDealerModeMainPresenter.loadDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ONE)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).
                updateDealerModeDetailsView();
    }

    /**
     * Method to test loadDealerModeListView for detailView.
     */
    @Test
    public void test_loadDealerModeListView_detailView() {
        when(mDealerModeMainModel.getActiveDealerModeView()).thenReturn(DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeMainPresenter.loadDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ONE)).
                updateDealerModeDetailsView();
    }

    /**
     * Method to test startObserver
     */
    @Test
    public void test_startObserver() {
        mDealerModeMainPresenter.startObserver();
        verify(mDealerModeMainModel, times(DATA_VALUE_ONE)).startObserving();
    }

    /**
     * Method to test stopObserver
     */
    @Test
    public void test_stopObserver() {
        mDealerModeMainPresenter.stopObserver();
        verify(mDealerModeMainModel, times(DATA_VALUE_ONE)).stopObserving();
    }

    /**
     * Method to test onViewChanged for listView
     */
    @Test
    public void test_onViewChanged_listView() {
        mDealerModeMainPresenter.onViewChanged(
                DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW);
        verify(mDealerModeMainFragment, times(DATA_VALUE_ONE)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).
                updateDealerModeDetailsView();

    }

    /**
     * Method to test onViewChanged for detailView
     */
    @Test
    public void test_onViewChanged_detailView() {
        mDealerModeMainPresenter.onViewChanged(
                DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ONE)).
                updateDealerModeDetailsView();

    }

    /**
     * Method to test onViewChanged for invalidView
     */
    @Test
    public void test_onViewChanged_invalidView() {
        mDealerModeMainPresenter.onViewChanged(INVALID_DEALER_MODE_VIEW_ID);
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).
                updateDealerModeDetailsView();

    }

    /**
     * Method to test initialize the Presenter class
     */
    @Test
    public void test_initialize(){
        mDealerModeMainPresenter.initialize(mContext);
        mDealerModeMainPresenter.resetScreenToMainList();
        verify(mDealerModeMainModel,times(DATA_VALUE_ONE)).initializeService(mContext);
    }

    /**
     * Method to test resetScreenToMainList
     */
    @Test
    public void test_resetScreenToMainList(){
        mDealerModeMainPresenter.resetScreenToMainList();
        verify(mDealerModeMainModel,times(DATA_VALUE_ONE)).setActiveDealerModeId();
    }

    /**
     * Method to test onDealerModeServiceConnected
     */
    @Test
    public void test_onDealerModeServiceConnected(){
        when(mDealerModeMainModel.getActiveDealerModeView()).thenReturn(DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeMainPresenter.onDealerModeServiceConnected();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ZERO)).updateDealerModeListView();
        verify(mDealerModeMainFragment, times(DATA_VALUE_ONE)).
                updateDealerModeDetailsView();
    }

    /**
     * Method to test unBindService
     */
    @Test
    public void test_unBindService(){
        mDealerModeMainPresenter.unBindService(mContext);
    }

    /**
     * Method to test exitDealerMode
     */
    @Test
    public void test_exitDealerMode(){
        mDealerModeMainPresenter.exitDealerMode();
    }

}