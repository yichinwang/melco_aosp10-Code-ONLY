/**
 * @file        SiriusxmBrowsePresenterImplTest.java
 * @brief       This file contains test implementation of SiriusxmBrowsePresenterImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abdul Azeez H
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.ISiriusxmBrowseModel;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmProgressBarModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ISiriusBrowseView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, SiriusxmBrowsePresenterImpl.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmBrowsePresenterImplTest {
    /**
     * Variable to store object of SiriusxmBrowsePresenterImpl.
     */
    @InjectMocks
    SiriusxmBrowsePresenterImpl mSiriusxmBrowsePresenterImpl;

    /**
     * Variable store object of ISiriusxmBrowseModel.
     */
    @Mock
    private ISiriusxmBrowseModel mSiriusxmBrowseModel;

    /**
     * Variable store object of ISiriusBrowseView.
     */
    @Mock
    private ISiriusBrowseView mSiriusBrowseView;

    /**
     * @brief Method to test sxmScreenNavigationEvent.
     */
    @Test
    public void test_sxmScreenNavigationEvent() throws Exception {
        mSiriusxmBrowsePresenterImpl.sxmScreenNavigationEvent("screen");
        verify(mSiriusBrowseView, atLeastOnce()).sxmScreenNavigationEvent("screen");
    }

    /**
     * @brief Method to test getSuperCategoryList.
     */
    @Test
    public void test_getSuperCategoryList() throws Exception {
        mSiriusxmBrowsePresenterImpl.getSuperCategoryList(1);
    }

    /**
     * @brief Method to test onNotifyBrowseSuperCategoryList.
     */
    @Test
    public void test_onNotifyBrowseSuperCategoryList() throws Exception {
        List<CategoryInfo> superCategoryInfo = null;
        mSiriusxmBrowsePresenterImpl.onNotifyBrowseSuperCategoryList(superCategoryInfo);
    }

    /**
     * @brief Method to test getSuperCategoryName.
     */
    @Test
    public void test_getSuperCategoryName() throws Exception {
        mSiriusxmBrowsePresenterImpl.getSuperCategoryName();
    }

    /**
     * @brief Method to test setSuperCategoryName.
     */
    @Test
    public void test_setSuperCategoryName() throws Exception {
        mSiriusxmBrowsePresenterImpl.setSuperCategoryName("superCategoryName");
    }

    /**
     * @brief Method to test getIsChannelUpdated.
     */
    @Test
    public void test_getIsChannelUpdated() throws Exception {
        mSiriusxmBrowsePresenterImpl.getIsChannelUpdated();
    }

}
