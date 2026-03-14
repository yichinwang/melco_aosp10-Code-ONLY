package com.mitsubishielectric.ahu.app.engmode;

import android.app.Service;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.engmode.data.IEngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.data.cpucom.IEngModeCpuComManager;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.IDdControlManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

import static android.content.Intent.FLAG_ACTIVITY_NEW_TASK;


/**
 * @brief Test for EngModeService class.
 */
@RunWith(PowerMockRunner.class)
public class EngModeServiceTest {

    /**
     * variable to store mock object of EngModeService.
     */
    @InjectMocks
    EngModeService mEngModeService;

    /**
     * instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager = null;

    /**
     * instance of Intent
     */
    @Mock
    private Intent mIntent;

    /**
     * instance of EngModeServiceManager
     */
    @Mock
    private IEngModeServiceManager mEngModeServiceManager;

    /**
     * Member variable to hold the instance of IEngModeCpuComManager
     */
    @Mock
    private IEngModeCpuComManager mEngModeCpuComManager;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    @Mock
    private IVehicleCfgManager mVehicleCfgManager;

    /**
     * Variable contains reference of IDdControlManager.
     */
    @Mock
    private IDdControlManager mDdControlManager;

    /**
     * instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test onStartCommand method.
     */
    @Test
    public void test_onStartCommand() {
        int value = Service.START_STICKY;
        int result = mEngModeService.onStartCommand(mIntent, FLAG_ACTIVITY_NEW_TASK, value);
        Assert.assertNotNull(mEngModeService.onStartCommand(mIntent, FLAG_ACTIVITY_NEW_TASK, value));
        Assert.assertEquals(result, Service.START_STICKY);
    }

    /**
     * Method to test onBind method.
     */
    @Test
    public void test_onBind() {
        Intent mIntent = new Intent();
        mEngModeService.onBind(mIntent);
        Assert.assertNotNull(mEngModeService.onBind(mIntent));
    }

    /**
     * Method to test bindExtSrvMngService method.
     */
    @Test
    public void test_bindExtendedService() {
        Assert.assertNull(mExtSrvManager);
        Intent extSrvMngIntent = new Intent();
        extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        extSrvMngIntent.putExtra(EngModeServiceConstants.VEHICLE_BINDER_TYPE,
                EngModeServiceConstants.DEFAULT_INT_VALUE);

    }
}