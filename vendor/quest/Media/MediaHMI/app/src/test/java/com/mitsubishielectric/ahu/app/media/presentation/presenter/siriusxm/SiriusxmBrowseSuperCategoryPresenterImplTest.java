/**
 * @file        SiriusxmBrowseSuperCategoryPresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmBrowseSuperCategoryPresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmBrowseSuperCategoryModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusxmBrowseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSuperCategoryFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmBrowseSuperCategoryPresenterImplTest class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SiriusxmBrowseSuperCategoryPresenterImplTest {

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryModel.
     */
    @Mock
    ISiriusxmBrowseSuperCategoryModel mSiriusxmBrowseModel;

    /**
     * Mock object of sirius super category adapter.
     */
   @Mock
    SiriusxmSuperCategoryFragment.SuperCategoryListAdapter.SuperCategoryListViewHolder viewHolder;

    /**
     * Mock object of sirius iSiriusxmBrowseView.
     */
    @Mock
    ISiriusxmBrowseView iSiriusxmBrowseView;

    /**
     * Variable to store object of SiriusxmBrowseSuperCategoryPresenterImpl.
     */
    @InjectMocks
    SiriusxmBrowseSuperCategoryPresenterImpl siriusxmBrowseSuperCategoryPresenterImpl;

    @Mock
    List<CategoryInfo> mSuperCategoryAdapterList;

    @Mock
    CategoryInfo mCategoryInfo;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns non null value .
     */
    @Test
    public void test_GetSuperCategoryList_NotNull() throws Exception {
        when(mSiriusxmBrowseModel.getSuperCategoryList(anyInt())).thenReturn(Arrays.<CategoryInfo>asList(new CategoryInfo()));
        List<CategoryInfo> result = siriusxmBrowseSuperCategoryPresenterImpl.getSuperCategoryList(1);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test get GetSuperCategoryList returns null.
     */
    @Test
    public void test_GetSuperCategoryList() throws Exception {
        ArrayList<CategoryInfo> info = new ArrayList<>();
        when(mSiriusxmBrowseModel.getSuperCategoryList(anyInt())).thenReturn(info);
        List<CategoryInfo> result = siriusxmBrowseSuperCategoryPresenterImpl.getSuperCategoryList(1);
        Assert.assertEquals(info,result);
    }

    /**
     * @brief Method to test service is ready.
     */
    @Test
    public void test_GetServiceStatusState_ready() throws Exception {
        Mockito.when(mSiriusxmBrowseModel.getServiceStatusState()).thenReturn(1);
        int result = siriusxmBrowseSuperCategoryPresenterImpl.getServiceStatusState();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to testSiriusxmSuperCategoryModelImpl service is not ready.
     */
    @Test
    public void test_GetServiceStatusState_NoReady() throws Exception {
        Mockito.when(mSiriusxmBrowseModel.getServiceStatusState()).thenReturn(0);
        int result = siriusxmBrowseSuperCategoryPresenterImpl.getServiceStatusState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test onNotifyBrowseSuperCategoryList.
     * @throws Exception : Exception thrown
     */
    @Test
    public void testOnNotifyBrowseSuperCategoryList() throws Exception {
        siriusxmBrowseSuperCategoryPresenterImpl.onNotifyBrowseSuperCategoryList(new ArrayList<CategoryInfo>());
    }

    /**
     * @brief Method to test onNotifyServiceReady.
     * @throws Exception : Exception thrown
     */
    @Test
    public void testOnNotifyServiceReady() throws Exception {
        siriusxmBrowseSuperCategoryPresenterImpl.onNotifyServiceReady(0);
    }

    /**
     * @brief Method to test setSuperCategoryList.
     * @throws Exception : Exception thrown
     */
    @Test
    public void testSetCategoryList() throws Exception {
        List<CategoryInfo> superCategoryList = new ArrayList<>();
        siriusxmBrowseSuperCategoryPresenterImpl.setSuperCategoryList(superCategoryList);
    }

    /**
     * @brief Method to test getRowCount.
     * @throws Exception : Exception thrown
     */
    @Test
    public void testGetRowCount() throws Exception {
        int result = siriusxmBrowseSuperCategoryPresenterImpl.getRowCount();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test onBindRepositoryRowViewAtPosition.
     * @throws Exception : Exception thrown
     */
    @Test
    public void test_OnBindRepositoryRowViewAtPosition_ForZero() throws Exception {
        List<CategoryInfo> superCategoryAdapterList = new ArrayList<>();
        superCategoryAdapterList.add(new CategoryInfo());
        siriusxmBrowseSuperCategoryPresenterImpl.setSuperCategoryList(superCategoryAdapterList);

    }

    /**
     * @brief Method to test onBindRepositoryRowViewAtPosition.
     * @throws Exception : Exception thrown
     */
    @Test
    public void test_OnBindRepositoryRowViewAtPosition_NonZeroValues() throws Exception {
        List<CategoryInfo> superCategoryAdapterList = new ArrayList<>();
        superCategoryAdapterList.add(new CategoryInfo());
        superCategoryAdapterList.add(new CategoryInfo());
        siriusxmBrowseSuperCategoryPresenterImpl.setSuperCategoryList(superCategoryAdapterList);
    }

    /**
     * @brief Method to be invoked after running all the test cases.
     * All cleanup should be done here.
     */
    @After
    public void cleanUp(){
        List<CategoryInfo> superCategoryAdapterList = new ArrayList<>();
        siriusxmBrowseSuperCategoryPresenterImpl.setSuperCategoryList(superCategoryAdapterList);
    }

    /**
     * @brief Method to test onNotifyLogoUpdateEvent.
     * @throws Exception : Exception thrown
     */
    @Test
    public void test_onNotifyLogoUpdateEvent() throws Exception {
        siriusxmBrowseSuperCategoryPresenterImpl.onNotifyLogoUpdateEvent();
    }

    /**
     * @brief Method to test onBindRepositoryRowViewAtPosition.
     * @throws Exception : Exception thrown
     */
    @Test
    public void test_onBindRepositoryRowViewAtPosition() throws Exception {
        when(mSuperCategoryAdapterList.get(1)).thenReturn(mCategoryInfo);
        siriusxmBrowseSuperCategoryPresenterImpl.onBindRepositoryRowViewAtPosition(viewHolder,
                1,1,true);
    }

}

