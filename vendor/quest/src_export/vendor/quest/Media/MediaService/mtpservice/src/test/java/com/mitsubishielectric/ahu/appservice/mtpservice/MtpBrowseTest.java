/**
 * @file      MtpBrowseTest.java
 * @brief     This file contains the Junit test cases for MtpBrowse class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 
 * @brief Class contains the JUnit test cases for MtpBrowse class.
 * All the test cases for methods in the MtpBrowse is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MtpBrowseTest {

    /**
     * Variable store mock object of MtpBrowse
     */
    private MtpBrowse mMtpBrowse;

    /**
     * Variable store mock object of IMtpServiceNotification
     */
    @Mock
    IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Variable store mock object of mBrowseContext
     */
    @Mock
    BrowseContext mBrowseContext;

    /**
     * Variable store mock object of mBrowseContext
     */
    @Mock
    BrowseFilter mBrowseFilter;

    private MtpServiceClient mMtpServiceClient;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceClient= mock(MtpServiceClient.class);
        mMtpBrowse = new MtpBrowse(mIMtpServiceNotification);
        Whitebox.setInternalState(mMtpBrowse, "mMtpServiceClient", mMtpServiceClient);
    }

    /**
     * Method for testing initBrowse.
     */
    @Test
    public void test_initBrowse(){
        mMtpBrowse.initBrowse();
    }

    /**
     * Method for testing deInitBrowserService.
     */
    @Test
    public void test_deInitBrowserService(){
        mMtpBrowse.deInitBrowserService();
    }

    /**
     * Method for testing searchMedia.
     */
    @Test
    public void test_searchMedia(){
        String keyword = null;
        mMtpBrowse.searchMedia(keyword);
    }

    /**
     * Method for testing getCategoryListSize.
     */
    @Test
    public void test_getCategoryListSize(){
        int listSize = 0;
        listSize = mMtpBrowse.getCategoryListSize(mBrowseContext);
        //TODO: To be implemented
    }

    /**
     * Method for testing getFolderListSize.
     */
    @Test
    public void test_getFolderListSize(){
        int listSize = 0;
        when(mMtpServiceClient.getFolderListSize(mBrowseContext))
                .thenReturn(100);
        listSize = mMtpBrowse.getFolderListSize(mBrowseContext);
        Assert.assertEquals(100,listSize);
    }

    /**
     * Method for testing getFolderItems.
     */
    @Test
    public void test_getFolderItems(){
        mBrowseFilter.setBrowseContext(mBrowseContext);
        when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getListType()).thenReturn(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        mMtpBrowse.getFolderItems(mBrowseFilter);
    }

    /**
     * Method for testing getAbcIndexTable.
     */
    @Test
    public void test_getAbcIndexTable(){
        Assert.assertNotNull(mMtpBrowse.getAbcIndexTable());
    }

    /**
     * Method for testing getCurrentTrackListSize.
     */
    @Test
    public void test_getCurrentTrackListSize(){
        Assert.assertNotNull(mMtpBrowse.getCurrentTrackListSize());
    }

    /**
     * Method for testing getCurrentTrackListItems.
     */
    @Test
    public void test_getCurrentTrackListItems(){
        mMtpBrowse.getCurrentTrackListItems(0,10);
    }

    /**
     * Method for testing getSearchItemSize.
     */
    @Test
    public void test_getSearchItemSize(){
        Assert.assertNotNull(mMtpBrowse.getSearchItemSize("searchString", 1 ));
    }

    /**
     * Method for testing getSearchCharacterCandidates.
     */
    @Test
    public void test_getSearchCharacterCandidates(){
        String value = "test";
        when(mMtpServiceClient.getSearchCharacterCandidates())
                .thenReturn(value);
        assertEquals(value, mMtpBrowse.getSearchCharacterCandidates());
    }

    /**
     * Method for testing isCurrentPlayingList.
     */
    @Test
    public void test_isCurrentPlayingList(){
        Assert.assertFalse(mMtpBrowse.isCurrentPlayingList(mBrowseContext));
    }

    /**
     * Method for testing getCategoryListItems.
     */
    @Test
    public void test_getCategoryListItems(){
        mBrowseContext.setListType(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        mBrowseFilter.setBrowseContext(mBrowseContext);
        when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        when(mBrowseContext.getListType()).thenReturn(Constants.BrowseListType.BROWSE_ORDER_NOT_SORTED);
        mMtpBrowse.getCategoryListItems(mBrowseFilter);
    }
}