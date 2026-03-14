/**
 * @file       BrowsePartitionListPresenterImplTest.java
 * @brief      This file contains test implementation of BrowsePartitionListPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author     Jimmy Venattu
 */
package com.mitsubishielectric.ahu.app.media.presentation.presenter.media;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaBaseTest;
import com.mitsubishielectric.ahu.app.media.domain.model.media.IBrowsePartitionListModel;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.IMediaBrowsePartitionListView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for BrowsePartitionListPresenterImplTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class BrowsePartitionListPresenterImplTest {

    /**
     * variable to store mock object of BrowsePartitionListPresenterImpl
     */
    BrowsePartitionListPresenterImpl mBrowsePartitionListPresenterImpl;

    /**
     * variable to store mock object of IBrowsePartitionListModel
     */
    @Mock
    IBrowsePartitionListModel mBrowsePartitionListModel;
    private LogUtility logUtility;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        logUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        IMediaBrowsePartitionListView partitionListView = mock(IMediaBrowsePartitionListView.class);
        mBrowsePartitionListPresenterImpl = new BrowsePartitionListPresenterImpl(partitionListView);
        Whitebox.setInternalState(mBrowsePartitionListPresenterImpl , "mBrowsePartitionListModel",
                mBrowsePartitionListModel);
    }

    /**
     * @brief Method to test selectRootFolderItem()
     */
    @Test
    public void test_selectRootFolderItem() {
        mBrowsePartitionListPresenterImpl.selectRootFolderItem(Constants.DEFAULT_INT_VALUE_ONE);
        verify(mBrowsePartitionListModel,
                times(1)).selectRootFolderItem(Constants.DEFAULT_INT_VALUE_ONE);
    }

}