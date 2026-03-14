/**
 * @file EngModeMainPresenterTest.java
 * @brief This file contains test implementation of EngModeMainPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeMainModel;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.EngModeMainFragment;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeMainView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

/**
 * @brief Test for EngModeMainPresenter class.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({EngModeMainPresenter.class, EngModeMainModel.class})
public class EngModeMainPresenterTest {

    /**
     * Variable to hold invalid EngMode view id
     */
    private static final int INVALID_ENGMODE_VIEW_ID = -1;
    /**
     * variable to store mock object of EngModeMainPresenter.
     */
    @InjectMocks
    EngModeMainPresenter mEngModeMainPresenter;
    /**
     * variable to store mock object of EngModeMainModel.
     */
    EngModeMainModel mEngModeMainModel;
    /**
     * variable to store mock object of EngModeMainFragment.
     */
    @Mock
    EngModeMainFragment mEngModeMainFragment;
    /**
     * Variable to hold DealerModeMainView Context value
     */
    @Mock
    Context mContext;

    /**
     * Variable to hold IEngModeMainView Context value
     */
    @Mock
    IEngModeMainView mIEngModeMainView;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        //suppress(constructor(IDeviceManagerMediaCallbacks.class));
        suppress(constructor(EngModeMainModel.class));
        PowerMockito.mock(EngModeMainModel.class);
        PowerMockito.whenNew(EngModeMainModel.class).withNoArguments().thenReturn(mEngModeMainModel);
        mEngModeMainPresenter = new EngModeMainPresenter(mIEngModeMainView);

    }

    /**
     * Method to test loadEngModeListView for invalidView.
     */
    @Test
    public void test_loadEngModeListView() {
        mEngModeMainPresenter.loadEngModeListView();
    }

    /**
     * Method to test loadEngModeListView .
     */
    @Test
    public void test_loadEngModeListView_invalidView() {
        mEngModeMainPresenter.loadEngModeListView();
        verify(mEngModeMainFragment, times(0)).updateEngModeListView();
        verify(mEngModeMainFragment, times(0)).
                updateEngModeDetailsView();
    }

    /**
     * Method to test loadEngModeListView for listView.
     */
    @Test
    public void test_loadEngModeListView_listView() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.loadEngModeListView();
    }

    /**
     * Method to test loadEngModeListView for detailView.
     */
    @Test
    public void test_loadEngModeListView_detailView() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.loadEngModeListView();
    }

    /**
     * Method to test startObserver
     */
    @Test
    public void test_startObserver() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.startObserver();
    }

    /**
     * Method to test stopObserver
     */
    @Test
    public void test_stopObserver() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.stopObserver();
    }

    /**
     * Method to test onViewChanged for listView
     */
    @Test
    public void test_onViewChanged_listView() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.onViewChanged(
                EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW);
    }

    /**
     * Method to test onViewChanged for detailView
     */
    @Test
    public void test_onViewChanged_detailView() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.onViewChanged(
                EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW);
    }

    /**
     * Method to test onViewChanged for invalidView
     */
    @Test
    public void test_onViewChanged_invalidView() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.onViewChanged(INVALID_ENGMODE_VIEW_ID);
    }

    /**
     * Method to test Initializing of Main Presenter
     */
    @Test
    public void test_initialize() {
        mEngModeMainPresenter.initialize(mContext);
        verify(mEngModeMainModel, times(1)).initializeService(mContext);
    }

    /**
     * Method to test resetScreenToMainList
     */
    @Test
    public void test_resetScreenToMainList() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.resetScreenToMainList();
        //verify(mEngModeMainModel, times(1)).setActiveEngModeId();
    }

    /**
     * Method to test exitEngMode
     */
    @Test
    public void test_exitEngMode() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.exitEngMode();
    }

    /**
     * Method to test unBindService
     */
    @Test
    public void test_unBindService() throws NoSuchFieldException, IllegalAccessException {
        mEngModeMainPresenter.unBindService(mContext);
    }

    /**
     * Method to test initializePerAccService
     */
    @Test
    public void test_initializePerAccService() {
        mEngModeMainPresenter.initializePerAccService(mContext);
    }

    /**
     * Method to test deInitializePerAccService
     */
    @Test
    public void test_deInitializePerAccService() {
        mEngModeMainPresenter.deInitializePerAccService(mContext);

    }


}