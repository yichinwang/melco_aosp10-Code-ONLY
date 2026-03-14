package com.mitsubishielectric.ahu.app.dealermode.common.components;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class UtilTest {

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote DATA VALUE FIFTY SIX.
     */
    public static final int DATA_VALUE_FIFTY_SIX = 56;

    /**
     * Constants to denote DATA VALUE FOUR.
     */
    public static final int DATA_VALUE_FOUR = 4;

    /**
     * Constants to denote DATA VALUE MINUS ONE.
     */
    public static final int DATA_VALUE_MINUS_ONE = -1;

    @InjectMocks
    Util mUtil;

    @Mock
    DealerModeProperty mDealerModeProperty;

    @Mock
    Context context;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @After
    public void tearDown() throws Exception {
        mUtil = null;
        mDealerModeProperty = null;
    }

    /**
     * Method to test getButtonType.
     */
    @Test
    public void test_getButtonType() {
        for (int i = DATA_VALUE_ONE; i < DATA_VALUE_FIFTY_SIX; i++) {
            when(mDealerModeProperty.getPropertyData()).thenReturn(i);
            mUtil.getButtonType(mDealerModeProperty.getPropertyData());
        }
    }

    /**
     * Method to test propertyToString.
     */
    @Test
    public void test_propertyToString() {
        mUtil.propertyToString(DATA_VALUE_ONE);
    }

    /**
     * Method to test isPnetArchSupport.
     */
    @Test
    public void test_isPnetArchSupport(){
        when(mDealerModeProperty.toString()).thenReturn(DealerModeServiceConstants
                .VehicleModel.VEHICLE_DJD2);
        String[]  vehicleModels = {DealerModeServiceConstants
                .VehicleModel.VEHICLE_DJD2, DealerModeServiceConstants
                .VehicleModel.VEHICLE_DS, DealerModeServiceConstants
                .VehicleModel.VEHICLE_DT,DealerModeServiceConstants
                .VehicleModel.VEHICLE_RU, DealerModeServiceConstants.VehicleModel.BEV};

        for (String vehicleModel: vehicleModels) {
            when(mDealerModeProperty.toString()).thenReturn(vehicleModel);
            mUtil.isPnetArchSupport(mDealerModeProperty.toString());
        }
    }

    /**
     * Method to test getPropertyUnitName.
     */
    @Test
    public void test_getPropertyUnitName(){
        for(int i = DATA_VALUE_MINUS_ONE;i <= DATA_VALUE_FOUR;i++) {
            when(mDealerModeProperty.getPropertyType()).thenReturn(i);
            mUtil.getPropertyUnitName(context, i);
        }
    }
}