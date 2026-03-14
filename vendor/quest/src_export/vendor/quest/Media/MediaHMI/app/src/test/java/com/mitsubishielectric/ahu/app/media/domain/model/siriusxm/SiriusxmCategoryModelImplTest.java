/**
 * @file        SiriusxmCategoryModelImplTest.java
 * @brief       This file contains test implementation of SiriusxmCategoryModelImpl class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal
 */
package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.net.Uri;
import android.os.Parcelable;


import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmCategoryPresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Test for SiriusxmCategoryModelImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class, LogUtility.class})
public class SiriusxmCategoryModelImplTest {

    /**
     * Variable to store object of ISiriusxmCategoryPresenter.
     */
    @Mock
    ISiriusxmCategoryPresenter mSiriusxmCategoryPresenter;

    /**
     * Variable to store object of IMediaBasePresenter.
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryModel.
     */
    @Mock
    ArrayList<Integer> mEventList;

    /**
     * Variable to store object of SiriusxmCategoryModelImpl.
     */
    SiriusxmCategoryModelImpl siriusxmCategoryModelImpl;

    /**
     * Variable to store object of SiriusxmHmiData.
     */
    @Mock
    SiriusxmHmiData siriusxmHmiData;

    /**
     * Variable to store object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setUp() throws Exception {

        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.whenNew(LogUtility.class).withAnyArguments().thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl = new SiriusxmCategoryModelImpl(mSiriusxmCategoryPresenter);
        Whitebox.setInternalState(siriusxmCategoryModelImpl, "mLogUtility", logUtility);
    }

    /**
     * @brief Method to test get notifyEvent returns non null value .
     */
    @Test
    public void test_NotifyEvent_LiveSportslist() throws Exception {
        List<MetadataInfo> data = new ArrayList<>();
        siriusxmCategoryModelImpl.notifyEvent(56, data);
    }

    /**
     * @brief Method to test get notifyEvent returns non null value .
     */
    @Test
    public void test_NotifyEvent_CategoryList() throws Exception {
        CategoryInfoList data = new CategoryInfoList();
        siriusxmCategoryModelImpl.notifyEvent(59, data);
    }

    /**
     * @brief Method to test get notifyEvent returns non null value .
     */
    @Test
    public void test_NotifyEvent_UnKnown() throws Exception {
        CategoryInfoList data = new CategoryInfoList();
        siriusxmCategoryModelImpl.notifyEvent(0, data);
    }

    /**
     * @brief Method to test get getFilteredCategoryHashList returns non null value .
     */
    @Test
    public void testGetFilteredCategoryHashList() throws Exception {
        List<CategoryInfo> info = new ArrayList<>();
        when(siriusxmHmiData.getCategoryList(anyString())).thenReturn(info);
        List<CategoryInfo> result = siriusxmCategoryModelImpl.getFilteredCategoryHashList("superCategoryName");
        Assert.assertEquals(info, result);
    }

    /**
     * @brief Method to test get getFilteredCategoryList returns non null value .
     */
    @Test
    public void testGetFilteredCategoryList() throws Exception {
        siriusxmCategoryModelImpl.getFilteredCategoryList("superCategoryName");
    }

    /**
     * @brief Method to test get getImageUriString returns non null value .
     */
    @Test
    public void testGetImageUriString() throws Exception {
        Uri result = siriusxmCategoryModelImpl.getImageUriString(0, "superCategoryName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get getCategoryRecyclerState returns non null value .
     */
    @Test
    public void testGetCategoryRecyclerState() throws Exception {
        Parcelable result = siriusxmCategoryModelImpl.getCategoryRecyclerState("type");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test get setCategoryRecyclerState returns non null value .
     */
    @Test
    public void testSetCategoryRecyclerState() throws Exception {
        siriusxmCategoryModelImpl.setCategoryRecyclerState("type", null);
    }

    /**
     * @brief Method to test get live sports channel list .
     */
    @Test
    public void test_get_live_sports_list() throws Exception {
        when(siriusxmCategoryModelImpl.getSiriusxmHmiServiceInterface())
                .thenReturn(siriusxmHmiServiceInterface);
        siriusxmCategoryModelImpl.getLiveSportsChannelList();
    }


    /**
     * @brief Method to test set live sports available to true.
     */
    @Test
    public void test_set_live_sports_available_true() throws Exception {
        when(siriusxmCategoryModelImpl.getSiriusxmHmiData())
                .thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl.setLiveSportsAvailable(true);
    }

    /**
     * @brief Method to test is live sports available  true.
     */
    @Test
    public void test_is_live_sports_available_true() throws Exception {
        when(siriusxmCategoryModelImpl.getSiriusxmHmiData())
                .thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl.isLiveSportsAvailable();
    }

    /**
     * @brief Method to test is live sports available  true.
     */
    @Test
    public void test_is_live_sports_list_size() throws Exception {
        when(siriusxmCategoryModelImpl.getSiriusxmHmiData())
                .thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl.getLiveSportsChannelListSize();
    }

    /**
     * @brief Method to test NotifyEventChannelListChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_channel_list_change_event() throws Exception {
        List<MetadataInfo> metadataInfos = new ArrayList<>();
        when(siriusxmCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANNEL_LIST_CHANGE_EVENT, metadataInfos);
    }

    /**
     * @brief Method to test NotifyEventLiveSportsChange is invoked properly.
     */
    @Test
    public void testNotifyEvent_live_sports_change() throws Exception {
        List<MetadataInfo> metadataInfos = new ArrayList<>();
        when(siriusxmCategoryModelImpl.
                getSiriusxmHmiData()).thenReturn(siriusxmHmiData);
        siriusxmCategoryModelImpl.notifyEvent
                (MediaConstants.ServiceEvent.AIDL_NOTIFY_LIVE_SPORTS_CHANGE, metadataInfos);
    }

}
