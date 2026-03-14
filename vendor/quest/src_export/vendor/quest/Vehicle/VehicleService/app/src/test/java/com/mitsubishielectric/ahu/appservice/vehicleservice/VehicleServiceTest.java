package com.mitsubishielectric.ahu.appservice.vehicleservice;

import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static org.mockito.Mockito.mock;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class VehicleServiceTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable contains reference of VehicleService.
     */
    VehicleService mVehicleService;

    /**
     * Mock Variable contains reference of LogUtility.
     */

    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Mock Variable contains reference of FeatureSetServiceManager.
     */
    @Mock
    private  FeatureSetServiceManager mFeatureSetServiceManager ;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleService, value);

    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mVehicleService = new VehicleService();
        setPrivateField("mLoggerInstance", mLoggerInstance);
        setPrivateField("mFeatureSetServiceManager", mFeatureSetServiceManager);

    }

    @Test(expected = Exception.class)
    public void testonServiceConnected() throws Exception{
        Field mServiceConnection=mVehicleService.getClass().getDeclaredField("mSyncConnection");
        mServiceConnection.setAccessible(true);
        Object obj=  mServiceConnection.get(mVehicleService);
        Method onServiceConnected=obj.getClass().getDeclaredMethod("onServiceConnected",ComponentName.class,IBinder.class);
        IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(obj,null,iBinder);
    }
    @Test(expected = Exception.class)
    public void testonServiceDisconnected() throws Exception{
        Method onServiceConnected=mVehicleService.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName=mock(ComponentName.class);
        onServiceConnected.invoke(componentName);
    }


}