/**
 * @file       DealerModeDataSourceTest.java
 * @brief      This file contains test implementation of DealerModeDataSource class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.app.dealermode.data;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.components.Util;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.sam.SamManager;
import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeListItem;
import com.mitsubishielectric.ahu.app.dealermode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeMainPresenter;
import com.mitsubishielectric.ahu.app.dealermode.presentation.view.DealerModeMainFragment;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

/**
 * @brief Test for DealerModeDataSourceTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DealerModeDataSource.class, VCString.class, VCByte.class,
        SamManager.class, VehicleCfgManager.class,Util.class,  ExternalInputKeyServiceInterfaceManager.class})
public class DealerModeDataSourceTest {

    /**
     * variable to store mock object of DealerModeResponseStructure.
     */
    @InjectMocks
    DealerModeDataSource mDealerModeDataSource;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test the getDealerModeMainList method.
     */
    @Test
    public void test_getDealerModeMainList() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        ArrayList<DealerModeListItem> result = mDealerModeDataSource.getDealerModeMainList();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test(expected = NullPointerException.class)
    public void test_getDealerModeDetailList_sysInfo() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(VehicleCfgManager.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        PowerMockito.suppress(PowerMockito.field(DealerModeDataSource.class, "mVehicleCfgManager"));
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getDealerModeSystemInformation");
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test(expected = NullPointerException.class)
    public void test_getDealerModeDetailList_radioPartInfo() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VehicleCfgManager.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        PowerMockito.suppress(PowerMockito.field(DealerModeDataSource.class, "mVehicleCfgManager"));
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getDealerModeRadioPartInformation");
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test
    public void test_getDealerModeDetailList_setting() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SETTINGS, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getDealerModeSettings");
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test(expected = NullPointerException.class)
    public void test_getDealerModeDetailList_sadrInfo() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VehicleCfgManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        PowerMockito.suppress(PowerMockito.field(DealerModeDataSource.class, "mVehicleCfgManager"));
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSadrInfo");
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test
    public void test_getDealerModeDetailList_supplierSpecific() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSupplierSpecific");
    }

    /**
     * Method to test the getDealerModeDetailList method.
     */
    @Test(expected = NullPointerException.class)
    public void test_getDealerModeDetailList_wifiChannelSettings() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(SamManager.class));
        mDealerModeDataSource = new DealerModeDataSource();
        DealerModeDataSource spy = PowerMockito.spy(mDealerModeDataSource);
        FragmentActivity context = new FragmentActivity();
        PowerMockito.suppress(PowerMockito.field(DealerModeDataSource.class, "mUtil"));
        spy.getDealerModeDetailList(DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getWifiChannelSettings",context);
    }

    /**
     * Method to test the getInstance method.
     */
    @Test
    public void testGetInstance() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(DealerModeServiceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));

        DealerModeDataSource result = new DealerModeDataSource();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the AddPresenterListener method.
     */
    @Test
    public void testAddPresenterListener() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(ExternalInputKeyServiceInterfaceManager.class));
        mDealerModeDataSource.addPresenterListener(new DealerModeMainPresenter(new DealerModeMainFragment()));
    }
}

