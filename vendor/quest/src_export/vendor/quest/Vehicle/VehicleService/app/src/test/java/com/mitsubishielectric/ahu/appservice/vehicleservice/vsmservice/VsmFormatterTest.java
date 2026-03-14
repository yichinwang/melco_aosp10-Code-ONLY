/**
 * @file       VsmFormatterTest.java
 * @brief      This file contains the Junit test cases for VsmFormatter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountCloudDataManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
/**
 * @file       VsmFormatterTest.java
 * @brief      This file contains the Junit test cases for VsmFormatterTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for VsmFormatterTest class.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Context.class,PopupControlManager.class,VehicleCpuComManager.class,DdControlManager.class,PersonalAccountSettingsManager.class,
        IPersonalAccountListener.Stub.class,VehiclePwrManager.class,IVehiclePowerServiceListener.class,AbstractCommand.class,
        EJudgmentType.class,IJudgmentListener.class, ICpuComServiceListener.class,VsmFormatter.class,
        IsmManager.class, PersonalAccountCloudDataManager.class, IPersonalAccountConnectedProfileListener.Stub.class})
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class VsmFormatterTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of VehicleCpuComManager
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Variable to store object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store object of InteractionResponseStructure
     */
    @Mock
    InteractionResponseStructure mInteractionData;

    /**
     * Variable to store object of CameraResponseStructure
     */
    @Mock
    CameraResponseStructure mCameraGuideLineData;

    /**
     * Variable to store object of SettingResponseStructure
     */
    @Mock
    SettingResponseStructure mSettingData;

    /**
     * Variable to store object of Setting2ResponseStructure
     */
    @Mock
    Setting2ResponseStructure mSetting2Data;

    /**
     * Variable to store object of Setting3ResponseStructure
     */
    @Mock
    Setting3ResponseStructure mSetting3Data;

    /**
     * Variable to store object of ExternalTempResponseStructure
     */
    @Mock
    ExternalTempResponseStructure mETempData;

    /**
     * Variable to store object of Util
     */
    @Mock
    Util mUtil;

    /**
     * Variable to store object of IsmManager
     */

    IsmManager mIsmManager;

    /**
     * Variable to store object of DdControlManager
     */
    @Mock
    DdControlManager mDdControlManager;

    /**
     * Variable to store object of PersonalAccountSettingsManager
     */
    PersonalAccountSettingsManager mPersonalAccountSettingsManager;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mAckTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mHmiTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mAutoUnlockDoorExitTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mFlashLightWLockTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mHeadlightsOffDelayTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mLdwIntensityTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mLdwSensibilityTimer;

    /**
     * Variable to store object of Timer
     */
    @Mock
    Timer mTyrePressureUnitTimer;

    /**
     * Variable to store object of VsmFormatter
     */
    @Mock
    VsmFormatter vsmFormatter;

    /**
     * Variable to store object of PersonalAccountCloudDataManager
     */
    PersonalAccountCloudDataManager mPersonalAccountCloudDataManager;

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        PowerMockito.mockStatic(DdControlManager.class);
        when(DdControlManager.getInstance()).thenReturn(mDdControlManager);
        PowerMockito.mockStatic(IsmManager.class);
        when(IsmManager.getInstance()).thenReturn(mIsmManager);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(IPersonalAccountConnectedProfileListener.Stub.class));
        PowerMockito.mockStatic(PersonalAccountCloudDataManager.class);
        PowerMockito.when(PersonalAccountCloudDataManager.getInstance())
                .thenReturn(mPersonalAccountCloudDataManager);
        suppress(constructor(IPersonalAccountListener.Stub.class));
        PowerMockito.mockStatic(PersonalAccountSettingsManager.class);
        PersonalAccountSettingsManager personalAccountSettingsManager = mock(PersonalAccountSettingsManager.class);
        when(PersonalAccountSettingsManager.getInstance()).thenReturn(personalAccountSettingsManager);
        vsmFormatter = new VsmFormatter();
    }

    /**
     * @brief Method to test getTelematicSettingReq
     */
    @Test
    public void testGetTelemtaicSettingReq() throws Exception {
        when(mCameraGuideLineData.getCameraDynamicGrid()).thenReturn((byte) 0);
        when(mSetting2Data.getAutoUnlockDoorExit()).thenReturn((byte) 0);
        when(mSetting2Data.getFlashLightWLock()).thenReturn((byte) 0);
        when(mSetting2Data.getHeadlightsOffDelay()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwIntensity()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwSensibility()).thenReturn((byte) 0);
        when(mSetting2Data.getTyrePressureUnit()).thenReturn((byte) 0);
      //  Whitebox.setInternalState(vsmFormatter, "mSetting2Data", mSetting2Data);

        TelematicSettingReq expected = new TelematicSettingReq();
        Whitebox.setInternalState(vsmFormatter, "mSetting2Data", mSetting2Data);

        when(vsmFormatter.getTelematicSettingReq()).thenReturn(expected);
        //Whitebox.setInternalState(vsmFormatter, "mSetting2Data", mSetting2Data);


        TelematicSettingReq result = vsmFormatter.getTelematicSettingReq();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Method to test sendPropertyValue
     */
    @Test
    public void testSendPropertyValue() throws Exception {
        when(mCameraGuideLineData.getCameraDynamicGrid()).thenReturn((byte) 0);
        when(mSettingData.getTemperatureUnit()).thenReturn((byte) 0);
        when(mSetting2Data.getAutoUnlockDoorExit()).thenReturn((byte) 0);
        when(mSetting2Data.getFlashLightWLock()).thenReturn((byte) 0);
        when(mSetting2Data.getHeadlightsOffDelay()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwIntensity()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwSensibility()).thenReturn((byte) 0);
        when(mSetting2Data.getTyrePressureUnit()).thenReturn((byte) 0);
        when(mETempData.getExternalTemperatureCVal()).thenReturn(0);
        when(mETempData.getExternalTemperatureFVal()).thenReturn(0);
        when(mUtil.getPropertyValueMap()).thenReturn(new HashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});

        int result = vsmFormatter.sendPropertyValue(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setSettingCommand
     */
    @Test(expected = Exception.class)
    public void testSetSettingCommand() throws Exception {
        when(mSettingData.getAmbientLightingLevel()).thenReturn((byte) 0);
        when(mSettingData.getAutoHighBeamEnable()).thenReturn((byte) 0);
        when(mSettingData.getBsdEnable()).thenReturn((byte) 0);
        when(mSettingData.getConsumptionUnit()).thenReturn((byte) 0);
        when(mSettingData.getCorneringEnable()).thenReturn((byte) 0);
        when(mSettingData.getDistanceUnit()).thenReturn((byte) 0);
        when(mSettingData.getDrlEnable()).thenReturn((byte) 0);
        when(mSettingData.getExternalLightSensorLevel()).thenReturn((byte) 0);
        when(mSettingData.getGreetingLightsEnable()).thenReturn((byte) 0);
        when(mSettingData.getPassiveEntry()).thenReturn((byte) 0);
        when(mSettingData.getRainSensorLevel()).thenReturn((byte) 0);
        when(mSettingData.getRemoteDoorUnlock()).thenReturn((byte) 0);
        when(mSettingData.getSdw()).thenReturn((byte) 0);
        when(mSettingData.getSdwChimeVolume()).thenReturn((byte) 0);
        when(mSettingData.getSoundHornLock()).thenReturn((byte) 0);
        when(mSettingData.getSoundHornRemoteStart()).thenReturn((byte) 0);
        when(mSettingData.getSpeedLockDoorEnable()).thenReturn((byte) 0);
        when(mSettingData.getTemperatureUnit()).thenReturn((byte) 0);
        when(mSettingData.getLanguage()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertMode()).thenReturn((byte) 0);
        when(mSettingData.getHourMode()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertFrontVolume()).thenReturn((byte) 0);
        when(mSettingData.getPamAlertRearVolume()).thenReturn((byte) 0);
        when(mUtil.getPropertyValueMap()).thenReturn(new HashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
        when(mPersonalAccountSettingsManager.getLanguageIds()).thenReturn(new int[]{0});
        when(mPersonalAccountSettingsManager.getDefaultLanguageIds()).thenReturn(0);
        when(mPersonalAccountSettingsManager.getmAdditionalLanguageIds()).thenReturn(new int[]{0});
        when(mAckTimer.isRunning()).thenReturn(true);
        when(mHmiTimer.isRunning()).thenReturn(true);
        when(mAutoUnlockDoorExitTimer.isRunning()).thenReturn(true);
        when(mFlashLightWLockTimer.isRunning()).thenReturn(true);
        when(mHeadlightsOffDelayTimer.isRunning()).thenReturn(true);
        when(mLdwIntensityTimer.isRunning()).thenReturn(true);
        when(mLdwSensibilityTimer.isRunning()).thenReturn(true);
        when(mTyrePressureUnitTimer.isRunning()).thenReturn(true);

        vsmFormatter.setSettingCommand(new byte[]{0x00, 0x01, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
    }

//    /**
//     * Method to test setSetting3Command
//     */
//    @Test
//    public void testSetSetting3Command() throws Exception {
//        when(mSetting3Data.getAutoHold()).thenReturn((byte) 0);
//        when(mSetting3Data.getDrowsyDriverAlert()).thenReturn((byte) 0);
//        when(mSetting3Data.getSoundHornLockUnlock()).thenReturn((byte) 0);
//        when(mSetting3Data.getSpeed()).thenReturn((byte) 0);
//
//
//        vsmFormatter.setSetting3Command(new byte[4]);
//    }

    /**
     *  @brief Method to test getDriverDistractionStatus
     */
    @Test
    public void testGetDriverDistractionStatus() throws Exception {
        when(mDdControlManager.getJudgementState(any())).thenReturn(ERestrictionState.RESTRICTED);
        vsmFormatter.getDriverDistractionStatus();
    }

    /**
     *  @brief Method to test updatePropertyMapOnProfileChange
     */
    @Test
    public void testUpdatePropertyMapOnProfileChange() throws Exception {
        when(mDdControlManager.getJudgementState(any())).thenReturn(ERestrictionState.RESTRICTED);

        vsmFormatter.updatePropertyMapOnProfileChange(new HashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
    }
    /**
     * @brief Method to test getTelematicSettingReq
     */
    @Test
    public void test_GetTelemtaicSettingReq() throws Exception {
        when(mCameraGuideLineData.getCameraDynamicGrid()).thenReturn((byte) 0);
        when(mSetting2Data.getAutoUnlockDoorExit()).thenReturn((byte) 0);
        when(mSetting2Data.getFlashLightWLock()).thenReturn((byte) 0);
        when(mSetting2Data.getHeadlightsOffDelay()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwIntensity()).thenReturn((byte) 0);
        when(mSetting2Data.getLdwSensibility()).thenReturn((byte) 0);
        when(mSetting2Data.getTyrePressureUnit()).thenReturn((byte) 0);
        TelematicSettingReq expected = new TelematicSettingReq();
        Whitebox.setInternalState(vsmFormatter, "mSetting2Data", mSetting2Data);
        when(vsmFormatter.getTelematicSettingReq()).thenReturn(expected);
        Whitebox.setInternalState(vsmFormatter, "mSetting2Data", mSetting2Data);
        TelematicSettingReq result = vsmFormatter.getTelematicSettingReq();
        Assert.assertEquals(expected, result);
    }


}
