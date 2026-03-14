/**
 * @file       SiriusxmBrowseModelImpl.java
 * @brief      This file contains test implementation of SiriusxmBrowseModelImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import static junit.framework.Assert.assertNotNull;

import android.os.Bundle;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.TestUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm
        .ISiriusxmArtistSongNotificationPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm
        .ISiriusxmBrowsePresenter;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfoList;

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
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test for SiriusxmBrowseModelImpl class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceInterfaceManager.class})
public class SiriusxmBrowseModelImplTest {
    /**
     * Variable to store
     */
    @Mock
    ISiriusxmBrowsePresenter mSiriusxmBrowsePresenter;

    /**
     * Variable to store mock object of SiriusxmHmiServiceInterface.
     */
    @Mock
    SiriusxmHmiServiceInterface siriusxmHmiServiceInterface;

    /**
     * Variable to store mock object of ServiceInterfaceManager.
     */
    @Mock
    ServiceInterfaceManager serviceInterfaceManager;

    /**
     * Variable to store SiriusxmBrowseModelImpl.
     */
    SiriusxmBrowseModelImpl mSiriusxmBrowseModel;

    @Mock
    SiriusxmHmiData mSiriusxmHmiData;

    /**
     * @brief Method to be called before a test case.
     * @exception Exception: Handle unhandled exception.
     */
    @Before
    public void setup() throws Exception {
        mSiriusxmBrowseModel = new SiriusxmBrowseModelImpl(mSiriusxmBrowsePresenter);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        when(ServiceInterfaceManager.getInstance()).thenReturn(serviceInterfaceManager);
        when(ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface()).thenReturn
                (siriusxmHmiServiceInterface);
        when(ServiceInterfaceManager.getInstance().getSiriusHmiData()).thenReturn
                (mSiriusxmHmiData);
    }

    /**
     * @brief Method to test for notifyEvent invoked properly.
     */
    @Test
    public void test_NotifyEvent_ForScreenNavigation() throws Exception {
        Bundle bundle = new Bundle();
        mSiriusxmBrowseModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT, bundle);
    }

    /**
     * @brief Method to test for notifyEvent invoked properly.
     */
    @Test
    public void test_NotifyEvent_ForNavigationEventElse() throws Exception {
        Bundle bundle = new Bundle();
        mSiriusxmBrowseModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION, bundle);
    }

    /**
     * @brief Method to test for notifyEvent invoked properly.
     */
    @Test
    public void test_NotifyEvent_ForNull() throws Exception {
        Bundle bundle = null;
        mSiriusxmBrowseModel.notifyEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_NOTIFICATION, bundle);
    }

    /**
     * @brief Method to test for getSuperCategoryList.
     */
    @Test
    public void test_getSuperCategoryList() throws Exception {
        mSiriusxmBrowseModel.getSuperCategoryList(1);
    }

    /**
     * @brief Method to test for setSuperCategoryName.
     */
    @Test
    public void test_setSuperCategoryName() throws Exception {
        mSiriusxmBrowseModel.setSuperCategoryName("setSuperCategoryName");
    }

    /**
     * @brief Method to test for getSuperCategoryName.
     */
    @Test
    public void test_getSuperCategoryName() throws Exception {
        mSiriusxmBrowseModel.getSuperCategoryName();
    }

    /**
     * @brief Method to test for getIsChannelUpdated.
     */
    @Test
    public void test_getIsChannelUpdated() throws Exception {
        mSiriusxmBrowseModel.getIsChannelUpdated();
    }

}
