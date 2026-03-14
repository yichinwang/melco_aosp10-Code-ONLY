/**
 * @file        SiriusxmBrowseSuperCategoryModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmBrowseSuperCategoryModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */
package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowseSuperCategoryPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmBrowseSuperCategoryPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmBrowseSuperCategoryModelImplTest {

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
     */
    @Mock
    ISiriusxmBrowseSuperCategoryPresenter mSiriusxmBrowsePresenter;

    /**
     * Variable to store object of IMediaBasePresenter.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store object of mEventList.
     */
    @Mock
    ArrayList<Integer> mEventList;

    /**
     * Variable to store object of SiriusxmBrowseSuperCategoryModelImpl.
     */
    @InjectMocks
    SiriusxmBrowseSuperCategoryModelImpl siriusxmBrowseSuperCategoryModelImpl;

    /**
     * Variable to store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
     */
    @Mock
    ISiriusxmBrowseSuperCategoryPresenter mSiriusxmBrowseSuperCategoryPresenter;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
    }

    /**
     * @brief Method to test SuperCategoryList invoked properly.
     */
    @Test
    public void test_NotifyEvent_SuperCategoryList() throws Exception {
        CategoryInfoList data = new CategoryInfoList();
        siriusxmBrowseSuperCategoryModelImpl.notifyEvent(58, data);
    }

    /**
     * @brief Method to test Service is ready.
     */
    @Test
    public void test_NotifyEvent_ServiceReady() throws Exception {
        Integer data = new Integer(1);
        siriusxmBrowseSuperCategoryModelImpl.notifyEvent(61, data);
    }

    /**
     * @brief Method to test deafult case is invoked
     */
    @Test
    public void test_NotifyEvent_default() throws Exception {
        Integer data = new Integer(0);
        siriusxmBrowseSuperCategoryModelImpl.notifyEvent(0, data);
    }

    /**
     * @brief Method to test get GetSuperCategoryList invoked properly.
     */
    @Test
    public void test_GetSuperCategoryList() throws Exception {

        SiriusxmBrowseSuperCategoryModelImpl spyModel = Mockito.spy(new SiriusxmBrowseSuperCategoryModelImpl(
                mSiriusxmBrowseSuperCategoryPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getSuperCategoryList(1);
        verify(spyInterafce, times(1)).initializeSuperCategoryInfoList();
    }

    /**
     * @brief Method to test get GetSuperCategoryList invoked properly.
     */
    @Test
    public void test_GetSuperCategoryList_invocation() throws Exception {

        SiriusxmBrowseSuperCategoryModelImpl spyModel = Mockito.spy(new SiriusxmBrowseSuperCategoryModelImpl(
                mSiriusxmBrowseSuperCategoryPresenter));
        SiriusxmHmiServiceInterface spyInterafce = Mockito.spy(new SiriusxmHmiServiceInterface(siriusxmHmiData));

        when(spyModel.getSiriusxmHmiServiceInterface()).thenReturn(spyInterafce);
        spyModel.getSuperCategoryList(0);
        verify(spyInterafce, times(0)).initializeSuperCategoryInfoList();
    }

    /**
     * @brief Method to test service status state.
     */
    @Test
    public void test_GetServiceStatusState() throws Exception {
        when(siriusxmHmiServiceInterface.getServiceState()).thenReturn(1);
        int result = siriusxmBrowseSuperCategoryModelImpl.getServiceStatusState();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test NotifyEventSuperCategoryList is invoked properly.
     */
    @Test
    public void testNotifyEvent_super_category_list() throws Exception {
        List<CategoryInfo> categoryInfoList = new ArrayList<CategoryInfo>();
        CategoryInfoList categoryInfo = new CategoryInfoList();
        categoryInfo.setSuperCategoryList(categoryInfoList);
        when(siriusxmBrowseSuperCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmBrowseSuperCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_SUPER_CATEGORY_LIST, categoryInfo);
    }

    /**
     * @brief Method to test NotifyEventChannelListChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_channel_list_change_event() throws Exception {
        List<MetadataInfo> metadataInfos = new ArrayList<>();
        when(siriusxmBrowseSuperCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmBrowseSuperCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, metadataInfos);
    }
}
