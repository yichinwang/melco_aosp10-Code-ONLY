/**
 * @file       BrowseCategoryModelImplAutoTest.java
 * @brief      This file contains test implementation of BrowseCategoryModelImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.model.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.Subject;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceEventManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.radio.RadioHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaBasePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowseCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;

/**
 * @brief Test for BrowseCategoryModelImpl class
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ServiceInterfaceManager.class, MediaBaseModelImpl.class})
public class BrowseCategoryModelImplAutoTest {

    /**
     * Variable to store mock object of IBrowseCategoryPresenter
     */
    @Mock
    IBrowseCategoryPresenter mBrowseCategoryPresenter;
    /**
     * Variable to store mock object of IMediaBasePresenter
     */
    @Mock
    IMediaBasePresenter mMediaBasePresenter;
    /**
     * Variable to store mock object of ArrayList<Integer>
     */
    @Mock
    ArrayList<Integer> mEventList;
    /**
     * Variable to store mock object of BrowseCategoryModelImpl
     */
    BrowseCategoryModelImpl browseCategoryModelImpl;

    /**
     * Variable to store mock object of ServiceInterfaceManager
     */
    @Mock
    ServiceInterfaceManager mServiceInterfaceManager;
    /**
     * Variable to store mock object of MediaHmiServiceInterface
     */
    @Mock
    MediaHmiServiceInterface mMediaHmiServiceInterface;
    /**
     * Variable to store mock object of RadioHmiData
     */
    @Mock
    RadioHmiData mRadioHmiData;
    /**
     * Variable to store mock object of RadioHmiServiceInterface
     */
    @Mock
    RadioHmiServiceInterface mRadioHmiServiceInterface;
    /**
     * Variable to store mock object of ServiceEventManager
     */
    @Mock
    ServiceEventManager mServiceEventManager;
    /**
     * Variable to store mock object of MediaHmiData
     */
    @Mock
    MediaHmiData mMediaHmiData;
    /**
     * Variable to store mock object of MediaHmiSettingsServiceInterface
     */
    @Mock
    MediaHmiSettingsServiceInterface mMediaHmiSettingsServiceInterface;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceInterfaceManager.class);
        PowerMockito.mockStatic(MediaBaseModelImpl.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        PowerMockito.suppress(method(MediaBaseModelImpl.class, "initBaseModel",
                BrowseCategoryPresenterImpl.class));
        MockitoAnnotations.initMocks(this);
        mServiceInterfaceManager = mock(ServiceInterfaceManager.class);
        PowerMockito.when(ServiceInterfaceManager.getInstance())
                .thenReturn(mServiceInterfaceManager);
        mRadioHmiServiceInterface = mock(RadioHmiServiceInterface.class);
        when(mServiceInterfaceManager.getRadioHmiServiceInterface())
                .thenReturn(mRadioHmiServiceInterface);
        mRadioHmiData = mock(RadioHmiData.class);
        when(mServiceInterfaceManager.getRadioHmiData())
                .thenReturn(mRadioHmiData);
        mMediaHmiData = mock(MediaHmiData.class);
        when(mServiceInterfaceManager.getMediaHmiData())
                .thenReturn(mMediaHmiData);
        mMediaHmiServiceInterface = mock(MediaHmiServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiServiceInterface())
                .thenReturn(mMediaHmiServiceInterface);
        mServiceEventManager = mock(ServiceEventManager.class);
        when(mServiceInterfaceManager.getServiceEventManager())
                .thenReturn(mServiceEventManager);
        mMediaHmiSettingsServiceInterface = mock(MediaHmiSettingsServiceInterface.class);
        when(mServiceInterfaceManager.getMediaHmiSettingsServiceInterface())
                .thenReturn(mMediaHmiSettingsServiceInterface);
        browseCategoryModelImpl  = new BrowseCategoryModelImpl(mBrowseCategoryPresenter);
        MediaBaseModelImpl model = browseCategoryModelImpl;
        Whitebox.setInternalState(model, "mLogUtility", logUtility);
    }

    /**
     * @brief Method to test GetCurrentSourceState()
     */
    @Test
    public void testGetCurrentSourceState() throws Exception {
        SourceStateInfo sourceInfo=new SourceStateInfo(0);
        when(mMediaHmiData.getCurrentSourceStateData())
                .thenReturn(sourceInfo);
        SourceStateInfo result = browseCategoryModelImpl.getCurrentSourceState();
        Assert.assertEquals(sourceInfo, result);
    }

    /**
     * @brief Method to test GetIndexingStatus()
     */
    @Test
    public void testGetIndexingStatus() throws Exception {
        MediaIndexingStatus mediaIndexingStatus=new MediaIndexingStatus(0,0);
        when(mMediaHmiData.getIndexingStatus()).thenReturn(mediaIndexingStatus);
        MediaIndexingStatus result = browseCategoryModelImpl.getIndexingStatus();
        Assert.assertEquals(mediaIndexingStatus, result);
    }

    /**
     * @brief Method to test GetRootFolderListSize()
     */
    @Test
    public void testGetRootFolderListSize() throws Exception {
        MediaIndexingStatus mediaIndexingStatus=new MediaIndexingStatus(0,0);
        when(ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface().getRootFolderListSize()).thenReturn(Constants.DEFAULT_INT_VALUE_ONE);
        int result = browseCategoryModelImpl.getRootFolderListSize();
        Assert.assertEquals(Constants.DEFAULT_INT_VALUE_ONE, result);
    }

    /**
     * @brief Method to test ExitBrowse()
     */
    @Test
    public void testExitBrowse() throws Exception {
        browseCategoryModelImpl.exitBrowse();
    }

    /**
     * @brief Method to test SelectRootFolderItem()
     */
    @Test
    public void testSelectRootFolderItem() throws Exception {
        browseCategoryModelImpl.selectRootFolderItem(Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to test NotifyEvent()
     */
    @Test
    public void testNotifyEvent() throws Exception {
        browseCategoryModelImpl.notifyEvent(0, "data");
    }

    /**
     * @brief Method to test GetAvailableBrowsingCategory()
     */
    @Test
    public void testGetAvailableBrowsingCategory() throws Exception {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.NONE);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        List<Integer> result = browseCategoryModelImpl.getAvailableBrowsingCategory();
        Assert.assertEquals(0,result.size());
    }

    /**
     * @brief Method to test GetAvailableBrowsingCategoryUSB1()
     */
    @Test
    public void testGetAvailableBrowsingCategoryUSB1() throws Exception {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.USB1);
        when(mMediaHmiData.getConnectedDeviceType(Constants.SourceType.USB1))
                .thenReturn(Constants.DeviceType.IPOD);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        List<Integer> result = browseCategoryModelImpl.getAvailableBrowsingCategory();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test GetAvailableBrowsingCategoryUSB2()
     */
    @Test
    public void testGetAvailableBrowsingCategoryUSB2() throws Exception {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.USB2);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        List<Integer> result = browseCategoryModelImpl.getAvailableBrowsingCategory();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test GetAvailableBrowsingCategoryBTA()
     */
    @Test
    public void testGetAvailableBrowsingCategoryBTA() throws Exception {
        SourceStateInfo mSourceStateInfo = new SourceStateInfo(Constants.SourceType.BTA);
        when(mMediaHmiData.getCurrentSourceStateData()).thenReturn(mSourceStateInfo);
        List<Integer> result = browseCategoryModelImpl.getAvailableBrowsingCategory();
        Assert.assertNotNull(result);
    }
}