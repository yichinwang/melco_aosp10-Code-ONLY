package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.cms.ConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({ConnectivityInterfaceServiceManager.class, IConnectionManagementServiceCallback.class})
public class ConnectivityInterfaceServiceManagerTest {

    /**
     * variable to store mock object of ConnectivityInterfaceServiceManager.
     */
    @Mock
    ConnectivityInterfaceServiceManager mConnectivityInterfaceServiceManager;

    /**
     * Instance of DealerModePropertyPool.
     */
    @Mock
    DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Variable to hold wifi channel list
     */
    @Mock
    ArrayList<DealerModeListItem> mDealerModeWiFiChannelListItems;


    IConnectionManagementServiceCallback mConnectionManagementServiceCallback;

    /**
     * Variable to hold context
     */
    @Mock
    Context mContext;


    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {

        MockitoAnnotations.initMocks(this);
        PowerMockito.mock(IConnectionManagementServiceCallback.class);
        mConnectionManagementServiceCallback = mock(IConnectionManagementServiceCallback.class);
        initializeDealerModeWiFiChannelListItems();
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
     * @brief Test case to check getSupportedWiFiChannels method
     */
    @Test
    public void test_getSupportedWiFiChannels() {

        mConnectivityInterfaceServiceManager.getSupportedWiFiChannels(0, false);

    }

    /**
     * @brief Test case to check isCommon method
     */
    @Test
    public void test_isCommon() {
        mConnectivityInterfaceServiceManager.isCommon(1);

    }

    /**
     * @brief Test case to check getSelectedChannelPropertyId method
     */
    @Test
    public void test_getSelectedChannelPropertyId() {
        mConnectivityInterfaceServiceManager.getSelectedChannelPropertyId();

    }

    /**
     * @brief Test case to check getSelectedChannelPropertyId method
     */
    @Test
    public void test_getSelectedChannel() {
        mConnectivityInterfaceServiceManager.getSelectedChannel(mContext);

    }
}
