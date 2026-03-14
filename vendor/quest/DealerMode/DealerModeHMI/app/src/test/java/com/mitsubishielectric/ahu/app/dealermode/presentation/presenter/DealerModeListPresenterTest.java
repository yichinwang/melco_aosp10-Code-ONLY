/**
 * @file DealerModeListPresenterTest.java
 * @brief This file contains test implementation of DealerModeListPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.os.Message;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListModel;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.IDealerModeListView;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DealerModeListPresenter class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeListPresenterTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote DATA VALUE EIGHT.
     */
    public static final int DATA_VALUE_EIGHT = 8;

    /**
     * variable to store mock object of DealerModeListPresenter.
     */
    @InjectMocks
    DealerModeListPresenter mDealerModeListPresenter;

    /**
     * variable to store mock object of Context
     */
    @Mock
    FragmentActivity mContext;

    /**
     * variable to store mock object of DealerModeListModel.
     */
    @Mock
    DealerModeListModel mDealerModeListModel;

    /**
     * variable to store mock object of DealerModeListView.
     */
    @Mock
    IDealerModeListView mDealerModeListView;

    /**
     * Variable to hod DealerMode list.
     */
    ArrayList<DealerModeListItem> mDealerModeList;

    /**
     * variable to store DealerMode list item.
     */
    List<DealerModeListItem> dealerModeDetailListItems;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mDealerModeList = new ArrayList<>();
        initDealerModeListData();
    }

    /**
     * Method to be called after a test case to release the resources
     */
    @After
    public void tearDown() {
        mDealerModeList = null;
    }

    /**
     * Method to load DealerMode list data
     */
    public void initDealerModeListData() {
        DealerModeListItem dealerModeListItems;
        dealerModeListItems = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SW_INFORMATION, null);
        mDealerModeList.add(dealerModeListItems);
        dealerModeListItems = new DealerModeListItem( DealerModeHmiConstants
                .DealerModeMainList.SYSTEM_INFORMATION, null);
        mDealerModeList.add(dealerModeListItems);
        dealerModeListItems = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SETTINGS, null);
        mDealerModeList.add(dealerModeListItems);
    }

    /**
     * Method to test loadDealerModeList.
     */
    @Test
    public void test_loadDealerModeList() {
        when(mDealerModeListModel.getDealerModeMainList(mContext)).thenReturn(mDealerModeList);
        mDealerModeListPresenter.loadDealerModeList(mContext);
        verify(mDealerModeListView, times(DATA_VALUE_ONE)).
                updateDealerModeList(mDealerModeListModel.getDealerModeMainList(mContext));
    }

    /**
     * Method to test loadDealerModeList.
     */
    @Test
    public void test_loadDealerModeList_invalid() {
        when(mDealerModeListModel.getDealerModeMainList(mContext)).thenReturn(null);
        mDealerModeListPresenter.loadDealerModeList(mContext);
        verify(mDealerModeListView, times(DATA_VALUE_ZERO)).
                updateDealerModeList(mDealerModeListModel.getDealerModeMainList(mContext));
    }

    /**
     * Method to test loadDealerModeDetails for SW Information.
     */
    @Test
    public void test_loadDealerModeDetails_swInfo() {
        int index = DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION;
        mDealerModeListPresenter.loadDealerModeDetails(index);
        verify(mDealerModeListModel, times(DATA_VALUE_ONE)).
                updateDealerModeDetails(index);
    }

    /**
     * Method to test loadDealerModeDetails for HW Information.
     */
    @Test
    public void test_loadDealerModeDetails_hwInfo() {
        int index = DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION;
        mDealerModeListPresenter.loadDealerModeDetails(index);
        verify(mDealerModeListModel, times(DATA_VALUE_ONE)).
                updateDealerModeDetails(index);
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {
        mDealerModeListPresenter.startObserver();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mDealerModeListPresenter.stopObserver();
    }

    /**
     * Method to test sendDownloadEqCommand.
     */
    @Test
    public void test_sendDownloadEqCommand() {
        when(mDealerModeListModel.getActiveViewId()).thenReturn(DealerModeHmiConstants.DealerModeMainList.
                SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS);
        mDealerModeListPresenter.sendDownloadCmd(mDealerModeListModel.getActiveViewId());
    }

    /**
     * Method to test createFileForUserProfileData.
     */
    @Test
    public void test_createFileForUserProfileData() {
        when(mDealerModeListModel.getActiveViewId()).thenReturn(DealerModeHmiConstants.DealerModeMainList.
                SETTINGS_USERDATA_COPY_USER_DATA);
        mDealerModeListPresenter.sendDownloadCmd(mDealerModeListModel.getActiveViewId());
    }

    /**
     * Method to test restoreUserData.
     */
    @Test
    public void test_restoreUserData() {
        when(mDealerModeListModel.getActiveViewId()).thenReturn(DealerModeHmiConstants.DealerModeMainList.
                SETTINGS_USERDATA_RESTORE_USER_DATA);
        mDealerModeListPresenter.sendDownloadCmd(mDealerModeListModel.getActiveViewId());
    }

    /**
     * Method to test onDealerModePropertyChanged.
     */
    @Test
    public void test_onDealerModePropertyChanged(){
        when(mDealerModeListModel.getActiveViewId()).thenReturn(DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeListPresenter.onDealerModePropertyChanged(dealerModeDetailListItems);
    }

    /**
     * Method to test notifyResult.
     */
    @Test
    public void test_notifyResult(){
        mDealerModeListPresenter.notifyResult(DATA_VALUE_EIGHT,"notifyResult");
    }

    /**
     * Method to test notifyResult_else.
     */
    @Test
    public void test_notifyResult_else(){
        mDealerModeListPresenter.notifyResult(DATA_VALUE_ONE,"notifyResult");
    }
}