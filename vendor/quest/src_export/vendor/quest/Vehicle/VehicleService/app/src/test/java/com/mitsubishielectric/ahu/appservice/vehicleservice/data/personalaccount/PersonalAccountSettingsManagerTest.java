package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.IComfortSeatsFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.IVehicleControlsFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IVsmFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicProfileData;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountSettingsManager.class})
public class PersonalAccountSettingsManagerTest {

    /**
     * Instance of the class.
     */
    @Mock
    PersonalAccountCloudDataManager PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER;

    /**
     * Instance of the class.
     */
    static PersonalAccountSettingsManager sPersonalAccountSettingsManager;

    /**
     * Instance of the class.
     */
    @Mock
    Timer mTelematic2SettingTimer;

    /**
     * Instance of the class.
     */
    @Mock
    Timer mTelematic3SettingTimer;

    /**
     * Instance of the class.
     */
    @Mock
    Timer mTelematic4SettingTimer;

    /**
     * Instance of the class.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of the class.
     */
    @Mock
    IPersonalAccountListenerService mIPersonalAccountListenerService;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mMap;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mPropertyValueMap;

    /**
     * Instance of the class.
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Instance of the class.
     */
    @Mock
    IVsmFormatter mVsmFormatter;

    /**
     * Instance of the class.
     */
    @Mock
    IVehicleControlsFormatter mVehicleControlsFormatter;

    /**
     * Instance of the class.
     */
    @Mock
    IComfortSeatsFormatter mComfortSeatFormatter;

    /**
     * Instance of the class.
     */
    @Mock
    IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Instance of the class.
     */
    @Mock
    TelematicProfileData mTelematicProfileData;

    /**
     * Instance of the class.
     */
    @Mock
    IPersonalAccountVehicleInterface mIPersonalAccountVehicleInterface;

    /**
     * Instance of the class.
     */
    @Mock
    ConcurrentHashMap<Integer, Integer> mComfortFunctionValueMap;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mSubCmdMap;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mCfgFeatureIdMap;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mSubCmdProfileMapPnet;

    /**
     * Instance of the class.
     */
    @Mock
    HashMap<Integer, Integer> mSubCmdMapPnet;

    /**
     * Instance of the class.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of the class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the class.
     */
    @Mock
    IPersonalAccountUtilInterface mPersonalAccUtilServiceInterface;

    /**
     * Instance of the class.
     */
    @Mock
    IPersonalAccountVehicleListener mPersonalAccountVehicleListener;

    /**
     * Instance of the class.
     */
    @InjectMocks
    PersonalAccountSettingsManager personalAccountSettingsManager;

    /**
     * Instance of the class.
     */
    @Mock
    IVsmFormatter iVsmFormatter;

    /**
     * @brief First method called
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        sPersonalAccountSettingsManager=personalAccountSettingsManager;
    }

    /**
     * @brief Method to get instance
     */
    public static PersonalAccountSettingsManager getPersonalAccountSettingsManager(){
        return sPersonalAccountSettingsManager;
    }

    /**
     * @brief Method to get test addPersonalAccountListener()
     */
    @Test
    public void testAddPersonalAccountListener() throws Exception {
        personalAccountSettingsManager.addPersonalAccountListener(iVsmFormatter);
    }
}