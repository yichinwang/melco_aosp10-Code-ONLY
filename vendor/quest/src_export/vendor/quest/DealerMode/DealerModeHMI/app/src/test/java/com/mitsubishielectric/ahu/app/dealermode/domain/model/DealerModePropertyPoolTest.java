package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DealerModePropertyPool class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModePropertyPoolTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE FOUR.
     */
    public static final int DATA_VALUE_FOUR = 4;

    /**
     * Instance to store mock object of DealerModePropertyPool.
     */
    @InjectMocks
    DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance to store DealerModePropertyPool.
     */
    @Mock
    DealerModePropertyPool mInstance;

    /**
     * Instance to store DealerModeProperty for mDealerModeView.
     */
    @Mock
    DealerModeProperty mDealerModeView;

    /**
     * Instance to store DealerModeProperty for mPropertyId.
     */
    @Mock
    DealerModeProperty mPropertyId;

    /**
     * Instance to store DealerModeProperty for mChangedpropertyId.
     */
    @Mock
    DealerModeProperty mChangedpropertyId;

    /**
     * Instance to store DealerModeProperty for mDealerModeListItems.
     */
    @Mock
    ArrayList<DealerModeListItem> mDealerModeListItems;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        DealerModePropertyPool result = DealerModePropertyPool.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * Method to test getObservable.
     */
    @Test
    public void test_getObservable() {
        mDealerModeView = new DealerModeProperty(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW);
        DealerModeProperty result = mDealerModePropertyPool.getObservable(DATA_VALUE_ZERO);
        Assert.assertEquals(mDealerModeView.getPropertyData(), result.getPropertyData());
    }

    /**
     * Method to test getDealerModeProperty.
     */
    @Test
    public void test_getDealerModeProperty() {
        DealerModeProperty result = mDealerModePropertyPool.getDealerModeProperty(DATA_VALUE_ZERO);
        Assert.assertEquals(DATA_VALUE_ZERO, result.getPropertyType());
    }

    /**
     * Method to test getDealerModeProperty for Invalid PropertyType.
     */
    @Test
    public void test_getDealerModeProperty_Inavlid_PropertyType() {
        DealerModeProperty result = mDealerModePropertyPool.getDealerModeProperty(DATA_VALUE_FOUR);
        Assert.assertNotSame(new DealerModeProperty(DATA_VALUE_ZERO), result);
    }

    /**
     * Method to test setDealerModeDetailList.
     */
    @Test
    public void test_setDealerModeDetailList() {
        mDealerModePropertyPool.setDealerModeDetailList(new ArrayList<DealerModeListItem>(Arrays
                .asList(new DealerModeListItem(DATA_VALUE_ZERO, "propertyValue"))));
    }

    /**
     * Method to test getDealerModeDetailList.
     */
    @Test
    public void test_getDealerModeDetailList() {
        List<DealerModeListItem> dealerModeListItems = new ArrayList<>();
        DealerModeListItem dealerModeListItem = new DealerModeListItem(DATA_VALUE_ZERO, "propertyValue");
        dealerModeListItems.add(dealerModeListItem);
        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        mDealerModePropertyPool.setDealerModeDetailList(dealerModeListItems);
        List<DealerModeListItem> result = mDealerModePropertyPool.getDealerModeDetailList();
        Assert.assertEquals(dealerModeListItems.get(DATA_VALUE_ZERO).getPropertyId(), result.get(DATA_VALUE_ZERO).getPropertyId());
    }
}