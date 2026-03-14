package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.IVehicleInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Vector;


/**
 * @brief SiriusXM testing class file for Alert.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AlertTest.class,LogUtility.class,
        ServiceUtil.class})
@PowerMockListener(AnnotationEnabler.class)
public class DemoVehicleInfoImplTest {

    /**
     * Member variable for keeping the Alert instance
     */
    @InjectMocks
    private DemoVehicleInfoImpl mDemoVehicleInfoImlpl;


    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ServiceUtil.class);
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test position
     */
    @Test
    public void test_Position() {
        mDemoVehicleInfoImlpl.position();
    }

     /**
     * Method to test odometer
     */
    @Test
    public void test_Odometer() {
        mDemoVehicleInfoImlpl.odometer();
    }

     /**
     * Method to test vin
     */
    @Test
    public void test_Vin() {
        mDemoVehicleInfoImlpl.vin();
    }

     /**
     * Method to test iviAudioState
     */
    @Test
    public void test_IviAudioState() {
        mDemoVehicleInfoImlpl.iviAudioState();
    }

     /**
     * Method to test vehicleLockoutState
     */
    @Test
    public void test_VehicleLockoutState() {
        mDemoVehicleInfoImlpl.vehicleLockoutState();
    }

     /**
     * Method to test countryCode
     */
    @Test
    public void test_CountryCode() {
        mDemoVehicleInfoImlpl.countryCode();
    }

     /**
     * Method to test presets
     */
    @Test
    public void test_presets() {
        mDemoVehicleInfoImlpl.presets();
    }

     /**
     * Method to test initPresets
     */
    @Test
    public void test_initPresets() {
        Vector<IVehicleInfo.PresetInfo> presets = new Vector<>();
        mDemoVehicleInfoImlpl.initPresets(presets);
    }

     /**
     * Method to test setPreset
     */
    @Test
    public void test_setPreset() {
        IVehicleInfo.PresetInfo presetInfo= new IVehicleInfo.PresetInfo();
        mDemoVehicleInfoImlpl.setPreset(presetInfo);
    }

     /**
     * Method to test removePreset
     */
    @Test
    public void test_removePreset() {
        IVehicleInfo.PresetInfo presetInfo= new IVehicleInfo.PresetInfo();
        mDemoVehicleInfoImlpl.removePreset(presetInfo);
    }

     /**
     * Method to test getPreset
     */
    @Test
    public void test_getPreset() {
        IVehicleInfo.PresetInfo presetInfo= new IVehicleInfo.PresetInfo();
        mDemoVehicleInfoImlpl.getPreset(presetInfo);
    }

     /**
     * Method to test clearPresets
     */
    @Test
    public void test_clearPresets() {
        mDemoVehicleInfoImlpl.clearPresets();
    }
}
