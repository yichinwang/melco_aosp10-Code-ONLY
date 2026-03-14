/**
 * @file DealerModeDetailPresenterTest.java
 * @brief This file contains test implementation of DealerModeDetailPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.content.res.Resources;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeDetailModel;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.DealerModeDetailsFragment;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.IDealerModeDetailView;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;


import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DealerModeDetailPresenter class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeDetailPresenterTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote DATA VALUE MINUS ONE.
     */
    public static final int DATA_VALUE_MINUS_ONE = -1;

    /**
     * Constants to denote DATA VALUE TWENTY FIVE.
     */
    public static final int DATA_VALUE_TWENTY_FIVE = 25;

    /**
     * Constants to denote DATA VALUE FOUR.
     */
    public static final int DATA_VALUE_FOUR = 4;

    /**
     * Instance of Context
     */
    @Mock
    FragmentActivity mContext;

    /**
     * variable to store mock object of DealerModeDetailPresenter.
     */
    @InjectMocks
    DealerModeDetailPresenter mDealerModeDetailPresenter;

    /**
     * variable to store mock object of DealerModeDetailModel.
     */
    @Mock
    DealerModeDetailModel mDealerModeDetailModel;

    /**
     * variable to store mock object of DealerModeDetailsFragment.
     */
    @Mock
    DealerModeDetailsFragment mDealerModeDetailsFragment;

    @Mock
    IDealerModeDetailView mDealerModeDetailView;

    /**
     * variable to store mock object of DealerModeListItem.
     */
    @Mock
    ArrayList<DealerModeListItem> mDealerModeListItems;

    /**
     * Variable to hold invalid DealerMode view id.
     */
    private static final int INVALID_DEALER_MODE_VIEW_ID = -1;

    /**
     * Variable to hold DealerMode details list for sw information property value
     */
    ArrayList<DealerModeListItem> mDealerModeSwInformation;

    /**
     * Variable to hold DealerMode details list for hw information property value
     */
    ArrayList<DealerModeListItem> mDealerModeHwInformation;

    /**
     * Variable to hold DealerMode details list for settings property value
     */
    ArrayList<DealerModeListItem> mDealerModeSettings;

    /**
     * Variable to hold DealerMode details list for log information property value
     */
    ArrayList<DealerModeListItem> mDealerModeLogInformation;

    /**
     * Variable to hold wifi channel list
     */
    @Mock
    ArrayList<DealerModeListItem> mDealerModeWiFiChannelListItems;

    DealerModeListItem mDealerModeListItem;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        Resources res = PowerMockito.mock(Resources.class);
        PowerMockito.when(mContext.getResources()).thenReturn(res);
        mDealerModeSwInformation = new ArrayList<>();
        mDealerModeHwInformation = new ArrayList<>();
        mDealerModeSettings = new ArrayList<>();
        mDealerModeLogInformation = new ArrayList<>();
        mDealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1, "0");
        initializeDealerModeList();
        initializeDealerModeWiFiChannelListItems();
    }

    /**
     * Method to initialize mDealerModeListItems.
     */
    public void initializeDealerModeList() {
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SWINFO_SWVERSION, null);
        mDealerModeSwInformation.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.HWINFO_HU, null);
        mDealerModeHwInformation.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SYSTEM_INFORMATION, null);
        mDealerModeHwInformation.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SETTINGS_USERDATA, null);
        mDealerModeSettings.add(dealerModeListItem);
    }

    /**
     * Method to initialize mDealerModeWiFiChannelListItems.
     */
    public void initializeDealerModeWiFiChannelListItems() {
        List<DealerModeListItem> dealerModeDetailsList = new ArrayList<>();
        DealerModeListItem dealerModeListItem;
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_6, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_11, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_36, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_40, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_44, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_48, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_149, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_153, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_157, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_161, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
        dealerModeListItem = new DealerModeListItem(DealerModeHmiConstants
                .DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_165, "0");
        mDealerModeWiFiChannelListItems.add(dealerModeListItem);
    }


    /**
     * Method to test loadDealerModeDetailList for sw information.
     */
    @Test
    public void test_loadDealerModeDetailList_swInformation_case() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).
                thenReturn(DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION);
        mDealerModeDetailPresenter.loadDealerModeDetailList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION, mContext);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateDealerModeDetailList(mDealerModeDetailModel
                        .getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION, mContext));
    }


    /**
     * Method to test loadDealerModeDetailList for hw information.
     */
    @Test
    public void test_loadDealerModeDetailList_hwInformation_case() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).
                thenReturn(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION);
        mDealerModeDetailPresenter.loadDealerModeDetailList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, mContext);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateDealerModeDetailList(mDealerModeDetailModel
                        .getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, mContext));
    }

    /**
     * Method to test loadDealerModeDetailList for settings.
     */
    @Test
    public void test_loadDealerModeDetailList_settings_case() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).
                thenReturn(DealerModeHmiConstants.DealerModeMainList.SETTINGS);
        mDealerModeDetailPresenter.loadDealerModeDetailList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SETTINGS, mContext);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateDealerModeDetailList(mDealerModeDetailModel
                        .getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SETTINGS, mContext));
    }


    /**
     * Method to test loadDealerModeDetailList for Invalid view id.
     */
    @Test
    public void test_loadDealerModeDetailList_invalid_case() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).
                thenReturn(INVALID_DEALER_MODE_VIEW_ID);
        mDealerModeDetailPresenter.loadDealerModeDetailList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ZERO)).
                getDealerModeDetailList(INVALID_DEALER_MODE_VIEW_ID, mContext);
        verify(mDealerModeDetailsFragment, times(DATA_VALUE_ZERO)).
                updateChangedDealerModeDetails(mDealerModeDetailModel
                        .getDealerModeDetailList(INVALID_DEALER_MODE_VIEW_ID, mContext));
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {
        mDealerModeDetailPresenter.startObserver();
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).startObserving();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mDealerModeDetailPresenter.stopObserver();
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).stopObserving();
    }

    /**
     * Method to test onDealerModePropertyChanged.
     */
    @Test
    public void test_onDealerModePropertyChanged_swInformation_case() {
        when(mDealerModeDetailModel.getActiveViewId()).thenReturn(DealerModeHmiConstants.DealerModeViewId
                .DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeDetailPresenter.onDealerModePropertyChanged(mDealerModeDetailModel.
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION, mContext));
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateChangedDealerModeDetails(mDealerModeDetailModel.getDealerModeDetailList(
                        DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION, mContext));
    }

    /**
     * Method to test onDealerModePropertyChanged.
     */
    @Test
    public void test_onDealerModePropertyChanged_hwInformation_case() {
        when(mDealerModeDetailModel.getActiveViewId()).thenReturn(DealerModeHmiConstants
                .DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeDetailPresenter.onDealerModePropertyChanged(mDealerModeDetailModel.
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, mContext));
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateChangedDealerModeDetails(mDealerModeDetailModel.getDealerModeDetailList(
                        DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, mContext));
    }

    /**
     * Method to test onDealerModePropertyChanged.
     */
    @Test
    public void test_onDealerModePropertyChanged_settings_case() {
        when(mDealerModeDetailModel.getActiveViewId()).thenReturn(DealerModeHmiConstants
                .DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        mDealerModeDetailPresenter.onDealerModePropertyChanged(mDealerModeDetailModel.
                getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SETTINGS, mContext));
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).
                updateChangedDealerModeDetails(mDealerModeDetailModel.getDealerModeDetailList(
                        DealerModeHmiConstants.DealerModeMainList.SETTINGS, mContext));
    }


    /**
     * Method to test onDealerModePropertyChanged.
     */
    @Test
    public void test_onDealerModePropertyChanged_null() {
        mDealerModeDetailPresenter.onDealerModePropertyChanged(null);
        verify(mDealerModeDetailsFragment, times(DATA_VALUE_ZERO)).
                updateChangedDealerModeDetails(mDealerModeDetailModel
                        .getDealerModeDetailList(DATA_VALUE_MINUS_ONE, mContext));
    }

    /**
     * Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved(){
        mDealerModeDetailPresenter.onExternalInputKeyObserved(DATA_VALUE_ZERO);
    }

    /**
     * Method to test notifyResetIvsm.
     */
    @Test
    public void test_notifyResetIvsm(){
        mDealerModeDetailPresenter.notifyResetIvsm(true);
    }

    /**
     * Method to test notifyBaselineResetComplete.
     */
    @Test
    public void test_notifyBaselineResetComplete(){
        mDealerModeDetailPresenter.notifyBaselineResetComplete(true);
    }

    /**
     * Method to test loadDealerModeDetailSubList.
     */
    @Test
    public void test_loadDealerModeDetailSubList() {
        int position = DATA_VALUE_ZERO;
        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).thenReturn(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION);
        initializeDealerModeList();
        when(mDealerModeDetailModel.getDealerModeDetailList(DATA_VALUE_TWENTY_FIVE, mContext)).thenReturn(mDealerModeSwInformation);
        mDealerModeDetailPresenter.loadDealerModeSubList(mContext);

        mDealerModeDetailPresenter.loadDealerModeDetailSubList(position, mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE))
                .getDealerModeDetailList(mDealerModeSwInformation.get(position).getPropertyId(), mContext);
    }

    /**
     * Method to test notifyResult for eQSettingsEndData.
     */
    @Test
    public void test_notifyResult_eQSettingsEndData() {
        String message = "23";
        mDealerModeDetailPresenter.notifyResult(DealerModeServiceInterfaceConstants
                        .DealerModeKindId.EQ_SETTING_END_DATA,
                message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).dismissProgressBar(message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .notifyResultCountToProgress(Integer.parseInt(message));
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO)).showToastMessage(message);
    }

    /**
     * Method to test notifyResult for eQSettingsDataCount.
     */
    @Test
    public void test_notifyresult_eQSettingsDataCount() {
        String message = "23";
        mDealerModeDetailPresenter.notifyResult(DealerModeServiceInterfaceConstants
                        .DealerModeKindId.EQ_SETTING_DATA_COUNT,
                message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .dismissProgressBar(message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE))
                .notifyResultCountToProgress(Integer.parseInt(message));
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .showToastMessage(message);
    }

    /**
     * Method to test notifyResult for updateProgress.
     */
    @Test
    public void test_notifyresult_updateProgress() {
        String message = "23";
        mDealerModeDetailPresenter.notifyResult(DealerModeServiceInterfaceConstants
                        .DealerModeKindId.EQ_SETTING_DATA,
                message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .notifyResultCountToProgress(Integer.parseInt(message));
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .showToastMessage(message);
    }

    /**
     * Method to test notifyResult for showToast.
     */
    @Test
    public void test_notifyresult_showToast() {
        String message = "23";
        mDealerModeDetailPresenter.notifyResult(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                message);
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .notifyResultCountToProgress(Integer.parseInt(message));
    }

    /**
     * Method to test loadDealerModeSubList.
     */
    @Test
    public void test_loadDealerModeSubList() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId())
                .thenReturn(DealerModeHmiConstants.DealerModeMainList.SETTINGS);
        mDealerModeDetailPresenter.loadDealerModeSubList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE))
                .getDealerModeDetailList(mDealerModeDetailModel.getActiveDealerModeDetailId(), mContext);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE))
                .updateListDetails(mDealerModeDetailModel
                        .getDealerModeDetailList(mDealerModeDetailModel.getActiveDealerModeDetailId(), mContext));

    }

    /**
     * Method to test loadDealerModeSubList with null value.
     */
    @Test
    public void test_loadDealerModeSubList_null() {
        when(mDealerModeDetailModel.getActiveDealerModeDetailId())
                .thenReturn(DATA_VALUE_MINUS_ONE);
        mDealerModeDetailPresenter.loadDealerModeSubList(mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ZERO))
                .getDealerModeDetailList(DATA_VALUE_MINUS_ONE, mContext);
        verify(mDealerModeDetailView, times(DATA_VALUE_ZERO))
                .updateListDetails(null);

    }


    /**
     * Method to test loadDealerModeDetailListToggle
     */
    @Test
    public void test_loadDealerModeDetailListToggle() {

        when(mDealerModeDetailModel.getActiveDealerModeDetailId()).thenReturn(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION);
        initializeDealerModeList();
        when(mDealerModeDetailModel.getDealerModeDetailList(DATA_VALUE_TWENTY_FIVE, mContext)).thenReturn(mDealerModeSwInformation);
        mDealerModeDetailPresenter.loadDealerModeSubList(mContext);

        mDealerModeDetailPresenter.loadDealerModeDetailListToggle(DATA_VALUE_ZERO, mContext);
        verify(mDealerModeDetailModel, times(DATA_VALUE_ONE)).setDealerModeWifiChannelStatus(null, DATA_VALUE_FOUR);
        verify(mDealerModeDetailView, times(DATA_VALUE_ONE)).updateChangedDealerModeDetails(mDealerModeSwInformation);
    }
}