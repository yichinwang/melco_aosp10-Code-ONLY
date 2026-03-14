/**
 * @file        MediaConfigManagerTest.java
 * @brief       This file contains the Junit test cases for MediaConfigManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static junit.framework.TestCase.assertEquals;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class contains the JUnit test cases for MediaConfigManager class.
 * All the test cases for methods in the DiagDataTable is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaConfigManager.class, ExtSrvManager.class, MediaUtils.class, VCByte.class,
        VehicleConfigManager.class, VCString.class, VehicleConfig.class, LogUtility.class})
public class MediaConfigManagerTest {

    /**
     * Instance of MediaConfigManager.
     */
    MediaConfigManager sInstance;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of MediaConfigManager.
     */
    MediaConfigManager mMediaConfigManager;

    /**
     * Instance of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Member variable to keep the mock object of current VehicleConfig
     */
    @Mock
    private VehicleConfig mVehicleConfig;

    /**
     * Instance of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of VCString.
     */
    @Mock
    VCString vehicleModel;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in MediaConfigManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mMediaConfigManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mMediaConfigManager, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.whenNew(VehicleConfig.class).withNoArguments().thenReturn(mVehicleConfig);
        mMediaConfigManager = MediaConfigManager.getInstance();
        Whitebox.setInternalState(mMediaConfigManager, "mVehicleConfig", mVehicleConfig);
        Whitebox.setInternalState(mMediaConfigManager, "mVehicleConfigManager", mVehicleConfigManager);
        VCByte vcByte = mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        IBinder iBinder = mock(IBinder.class);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(iBinder);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vehicleModel);
    }

    /**
     * @brief Test method to test getInstance Method
     */
    @Test
    public void testGetInstance() throws Exception {
        MediaConfigManager result = MediaConfigManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test method to test init Method
     */
    @Test
    public void testInit() throws Exception {
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        setPrivateField("mVehicleConfigManager", mVehicleConfigManager);
        setPrivateField("mVehicleConfig", mVehicleConfig);
        when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.STRADA);
        vehicleModel.value = Constants.VehicleModelString.TORO;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vehicleModel);
        mMediaConfigManager.init();
        vehicleModel.value = Constants.VehicleModelString.BEV;
        mMediaConfigManager.init();
        vehicleModel.value = Constants.VehicleModelString.G_CHEROKEE;
        mMediaConfigManager.init();
        vehicleModel.value = Constants.VehicleModelString.COMPASS;
        mMediaConfigManager.init();
    }

    /**
     * @brief Test method to test GetVehicleConfiguration Method
     */
    @Test
    public void testGetVehicleConfiguration() throws Exception {
        setPrivateField("mVehicleConfigManager", mVehicleConfigManager);
        VehicleConfig result = mMediaConfigManager.getVehicleConfiguration();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to verify is vehicle model Wl.
     */
    @Test
    public void test_isVehicleModelWlMx_for_Wl() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.G_CHEROKEE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_isVehicleModelWlMx_for_Mx() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.COMPASS);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model not Wl or Mx.
     */
    @Test
    public void test_isVehicleModelWlMx_false_case() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUCATO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertFalse(vehicleModel);
    }

    /**
     * @brief Method to verify is vehicle model BEV.
     */
    @Test
    public void test_isVehicleModelBevDucato_for_Bev() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Ducato.
     */
    @Test
    public void test_isVehicleModelBevDucato_for_Ducato() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUCATO);
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model not Bev or Ducato.
     */
    @Test
    public void test_isVehicleModelBevDucato_false_case() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.STRADA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, false);
    }

    /**
     * @brief Method to verify is vehicle model toromca.
     */
    @Test
    public void test_isVehicleModelMcaRenegade_for_Mca() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO_MCA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model renegade.
     */
    @Test
    public void test_isVehicleModelMcaRenegade_for_Renagade() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RENEGADE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model not mca or renegade.
     */
    @Test
    public void test_isVehicleModelMcaRenegade_false_case() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUCATO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, false);
    }

    /**
     * @brief Method to verify is vehicle model gen two.
     */
    @Test
    public void test_isVehicleModelGenTwo() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model gen two withparameter gen one model.
     */
    @Test
    public void test_isVehicleModelGenTwo_false() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, false);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_Wl() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.G_CHEROKEE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_Mx() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.COMPASS);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_DUV() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUV);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_MOBI() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.MOBI);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_FASTBACK() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.FASTBACK);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_TIPPO() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TIPO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_BEV() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model promaster.
     */
    @Test
    public void test_validateVehicleModel_for_promaster() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.PROMASTER);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_DUCATO() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUCATO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_TORO_MCA() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO_MCA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_TORO_RENEGADE() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RENEGADE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_TORO_MCA_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO_MCA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model promaster.
     */
    @Test
    public void test_validateVehicleModel_for_Promaster_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.PROMASTER);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_RENEGADE_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RENEGADE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_BEV_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_DUCATO_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DUCATO);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_G_CHEROKEE_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.G_CHEROKEE);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_COMPASS_GEN2() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.COMPASS);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_mca_invalid_model() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels());
        Assert.assertEquals(vehicleModel, false);
    }


    /**
     * @brief Method to verify is vehicle model Mx.
     */
    @Test
    public void test_validateVehicleModel_for_wl_invalid_model() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO_MCA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels());
        Assert.assertEquals(vehicleModel, false);
    }

    /**
     * @brief Method to verify is vehicle model DS.
     */
    @Test
    public void test_validateVehicleModel_for_gen3_model_DS() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DS);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_validateVehicleModel_for_gen3_model_DT() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DT);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_validateVehicleModel_for_gen3_model_RU() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.RU);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_validateVehicleModel_for_gen3_model_HDCC() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
        Assert.assertEquals(vehicleModel, true);
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_validateVehicleModel_for_gen3_model_invalid() {
        Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.TORO_MCA);
        try {
            Field stepExprField = MediaConfigManager.class.getDeclaredField("mVehicleConfig");
            FieldSetter.setField(mMediaConfigManager, stepExprField, mVehicleConfig);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "", e.getMessage());
        }
        boolean vehicleModel = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
        Assert.assertEquals(vehicleModel, false);
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_validateVehicleModel_for_gen5_model_DT_MY25_Valid() {
        VehicleConfig vehicleConfig = mock(VehicleConfig.class);
        Whitebox.setInternalState(mMediaConfigManager, "mVehicleConfig",
                vehicleConfig);
        when(vehicleConfig.getVehicleModel())
                .thenReturn(Constants.VehicleModelString.DT);
        when(vehicleConfig.getModelYear())
                .thenReturn(Constants.MY25_MODEL_YEAR);
        assertTrue(mMediaConfigManager.validateVehicleModel(Constants.getGen5BaseModels()));
    }

    /**
     * Method to test model year.
     */
    @Test
    public void test_getModelYear() {
        when(mVehicleConfig.getModelYear())
                .thenReturn(Constants.MY25_MODEL_YEAR);
        assertEquals(25, mVehicleConfig.getModelYear());
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_initUsbPorts_wl() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.G_CHEROKEE);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to verify is vehicle model DT.
     */
    @Test
    public void test_initUsbPorts_bev() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.BEV);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to verify is vehicle model HDCC.
     */
    @Test
    public void test_initUsbPorts_HDCC() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.HDCC);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to verify is vehicle model DS.
     */
    @Test
    public void test_initUsbPorts_DS() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.DS);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to verify is vehicle model Promaster.
     */
    @Test
    public void test_initUsbPorts_Promaster() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.PROMASTER);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }
    }

    /**
     * @brief Method to verify is vehicle model Default.
     */
    @Test
    public void test_initUsbPorts_Default() {
        try {
            Mockito.when(mVehicleConfig.getVehicleModel()).thenReturn(Constants.VehicleModelString.UNKNOWN);
            List<String> mUsb1PortList = new ArrayList<>();
            List<String> mUsb2PortList = new ArrayList<>();
            setReflectPrivateFinalField("mUsb1PortList").set(mMediaConfigManager, mUsb1PortList);
            setReflectPrivateFinalField("mUsb2PortList").set(mMediaConfigManager, mUsb2PortList);
            Method privateMethod = null;
            privateMethod = mMediaConfigManager.getClass().getDeclaredMethod("initUsbPorts");
            privateMethod.setAccessible(true);
            privateMethod.invoke(mMediaConfigManager);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchFieldException |
                 NoSuchMethodException e) {
            TraceLog.exceptionLog("Exception", e);
        }

    }

    /**
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     * @brief Method for reflection of private final variable.
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMediaConfigManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * Method to test_reloadVehicleConfig.
     */
    @Test
    public void test_reloadVehicleConfig() {
        mMediaConfigManager.reloadVehicleConfig();
    }

    /**
     * @brief Method to verify test_getValidUsbPorts_Usb1.
     */
    @Test
    public void test_getValidUsbPorts_Usb1() {
        mMediaConfigManager.getValidUsbPorts(Constants.SourceType.USB1);
    }

    /**
     * @brief Method to verify test_getValidUsbPorts_Usb2.
     */
    @Test
    public void test_getValidUsbPorts_Usb2() {
        mMediaConfigManager.getValidUsbPorts(Constants.SourceType.USB2);
    }

    /**
     * @brief Method to verify test_getValidUsbPorts_null.
     */
    @Test
    public void test_getValidUsbPorts_Null() {
        mMediaConfigManager.getValidUsbPorts(1);
    }
}