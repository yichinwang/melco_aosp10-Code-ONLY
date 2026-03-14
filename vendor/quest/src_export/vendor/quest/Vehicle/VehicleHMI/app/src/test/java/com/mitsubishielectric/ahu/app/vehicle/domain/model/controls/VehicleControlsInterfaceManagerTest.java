package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;


import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleControlsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleControlsInterfaceManager.class, IVehicleControlsServiceListener.Stub.class,
        LogUtility.class, SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        IVehicleControlsServiceInterface.Stub.class, TripAWidgetDetailsModel.class,IVehicleControlsServiceInterface.Stub.class})
public class VehicleControlsInterfaceManagerTest {


    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    @Mock
    VehicleControlsModel mVehicleControlsModel;
    /**
     * Instance of IVehicleControlsServiceInterface.
     */
    @Mock
    IVehicleControlsServiceInterface mControlsServiceInterface;
    /**
     * Instance of TirePressureValue.
     */
    @Mock
    TirePressureValue mTirePressureValue;
    /**
     * Variable to store mock object of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of VehicleControlsPresenter.
     */
    @Mock
    private IVehicleControlsPresenter mVehicleControlsPresenter;

    /**
     * Member variable for keeping the instance of ComponentName.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder.
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mImsConnection;

    /**
     * Instance of VehicleSettingsDetailModel.
     */
    @Mock
    private VehicleSettingsDetailModel mVehicleSettingsDetailModel;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance of LogDog
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTirePressureAlertModel
     */
    VehicleTirePressureAlertModel mVehicleTirePressureAlertModel;

    /**
     * Instance of VehicleTirePressureAlertModel
     */
    @Mock
    IVehicleControlsModelNotify mIVehicleControlsModelNotify;


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleControlsInterfaceManager.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }


    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleControlsInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleControlsInterfaceManager, value);
    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        suppress(constructor(TripAWidgetDetailsModel.class));
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mVehicleControlsInterfaceManager = VehicleControlsInterfaceManager.getInstance();
        mVehicleControlsModel = new VehicleControlsModel();
        setPrivateField("mControlsServiceInterface",mControlsServiceInterface);
        Assert.assertNotNull(mControlsServiceInterface);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VehicleControlsInterfaceManager result = VehicleControlsInterfaceManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addMainModelNotifyListener() method.
     */
    @Test
    public void test_addMainModelNotifyListener() {
        mVehicleControlsInterfaceManager.addMainModelNotifyListener(mVehicleControlsModel);
    }
    /**
     * @brief Method to test setStatus() method.
     */
    @Test
    public void test_setStatus() throws Exception{
        int propertyName []  = { 1326, 3045, 3077, 3096, 3391,2344};
        setPrivateField("mControlsServiceInterface",mControlsServiceInterface);
        Assert.assertNotNull(mControlsServiceInterface);
        for (int i=0; i<propertyName.length; i++) {
            mVehicleControlsInterfaceManager.setStatus(propertyName[i], 10);
        }
    }
    /**
     * @brief Method to test getAvailabilityStatus() method.
     */
    @Test
    public void test_getAvailabilityStatus() {
        mVehicleControlsInterfaceManager.getAvailabilityStatus(10);
    }

    /**
     * @brief Method to test setTirePressureValue() method.
     */
    @Test
    public void test_setTirePressureValue() throws Exception{
        setPrivateField("mControlsServiceInterface",mControlsServiceInterface);
        Assert.assertNotNull(mControlsServiceInterface);
        mVehicleControlsInterfaceManager.setTirePressureValue(mTirePressureValue,true);
    }
    /**
     * @brief Method to test deleteTirePressureValue() method.
     */
    @Test
    public void test_deleteTirePressureValue() throws Exception{
        mVehicleControlsInterfaceManager.deleteTirePressureValue(0);
    }
    /**
     * @brief Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() {
        Mockito.when(mVehicleControlsInterfaceManager.getStatus(anyInt())).thenReturn(10);
        int result = mVehicleControlsInterfaceManager.getStatus(10);
        Assert.assertEquals(10, result);
    }

    /**
     * @brief Method to test getAvailableControls() method.
     */
    @Test
    public void test_getAvailableControls() {
        List<VehicleControlOption> vehicleControlOptions = null;
        vehicleControlOptions = mVehicleControlsInterfaceManager.getAvailableControls();
        Assert.assertNotNull(vehicleControlOptions);
    }

    /**
     * @brief Method to test getSavedPlacardTirePressureList() method.
     */
    @Test
    public void test_getSavedPlacardTirePressureList() {
        List<PlacardTirePressure> placardTirePressures = null;
        placardTirePressures = mVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
        Assert.assertNotNull(placardTirePressures);
    }


    /**
     * @brief Method to test getPlacardTirePressure() method.
     */
    @Test
    public void test_getPlacardTirePressure() throws Exception{
        PlacardTirePressure mPlacardTirePressure = null;
        when(mControlsServiceInterface.getPlacardTirePressure()).thenReturn(new PlacardTirePressure(10,10));
        mPlacardTirePressure = mVehicleControlsInterfaceManager.getPlacardTirePressure();
        Assert.assertNotNull(mPlacardTirePressure);
    }
//
//    /**
//     * Method to test bindService service.
//     */
//    @Test
//    public void test_bindService() throws Exception{
//        setPrivateField("mControlsServiceInterface",null);
//        mVehicleControlsInterfaceManager.bindService(mContext);
//    }
//
    /**
     * Method to test onServiceConnected() method.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
      //  suppress(constructor(IVehicleControlsServiceInterface.Stub.class));
//        mVehicleControlsModel.addControlsPresenter(mIVehicleControlsModelNotify,
//                mVehicleControlsPresenter);
//        suppress(constructor(IVehicleControlsServiceInterface.Stub.Stub.class));
//        setPrivateField("mControlsServiceInterface",mControlsServiceInterface);

        mVehicleControlsInterfaceManager.onServiceConnected(mComponentName, mIBinder);//outside scope

    }

    /**
     * Method to test onServiceDisconnected() method.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mVehicleControlsInterfaceManager.onServiceDisconnected(mComponentName);//outside scope

    }
    /**
     * Method to test unbind service.
     */
    @Test
    public void test_unbindService() throws Exception{
        mVehicleControlsInterfaceManager.unbindService(mContext);
    }

    /**
     * Method to test notifyEcMirrorStatus service.
     */
    @Test
    public void test_notifyEcMirrorStatus() throws Exception{
        mVehicleControlsInterfaceManager.notifyEcMirrorStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS);
    }


    /**
     * Method to test notifyEcMirrorWorkingCondition service.
     */
    @Test
    public void test_notifyEcMirrorWorkingCondition() throws Exception{
        mVehicleControlsInterfaceManager.notifyEcMirrorWorkingCondition(false
        );
    }

    /**
     * Method to test notifyCameraWorkingCondition service.
     */
    @Test
    public void test_notifyCameraWorkingCondition() throws Exception{
        mVehicleControlsInterfaceManager.notifyCameraWorkingCondition(3);
    }

    /**
     * Method to test notifyEcMirrorStatusNotNull service.
     */
    @Test
    public void test_notifyWorkingCondition_notNull() throws Exception{
        mVehicleControlsInterfaceManager.notifyWorkingCondition(5,5);
    }

    /**
     * Method to test notifyEcMirrorStatusNull service.
     */
    @Test
    public void test_notifyWorkingCondition_Null() throws Exception{
        mVehicleControlsInterfaceManager.notifyWorkingCondition(10,10);
    }

    /**
     * Method to test notifyTirePressureWorkingCondition service.
     */
    @Test
    public void test_notifyTirePressureWorkingCondition() throws Exception{
        mVehicleControlsInterfaceManager.notifyTirePressureWorkingCondition(3);
    }

    /**
     * @brief Method to test notifyStatus_null() method.
     */
    @Test
    public void test_notifyStatus_Not_Null() {
        try {
            int kind[] = {3078, 3077, 3390, 3391, 2334};
            for (int i = 0; i < kind.length; i++) {
                mVehicleControlsInterfaceManager.notifyStatus(kind[i],
                        5);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test isControlTabAvailable() method.
     */
    @Test
    public void test_isControlTabAvailable() {
       // mVehicleControlsInterfaceManager.isControlTabAvailable();
    }

    /**
     * @brief Method to test notifyPropertyStatus() method.
     */
    @Test
    public void test_notifyPropertyStatus() throws Exception {
        setPrivateMethod("notifyPropertyStatus", int.class, int.class)
                .invoke(mVehicleControlsInterfaceManager,3078, 1);
    }

    /**
     * @brief Method to test addTirePressureAlertModelNotifyListener() method.
     */
    @Test
    public void test_addTirePressureAlertModelNotifyListener() throws Exception {
        mVehicleControlsInterfaceManager.addTirePressureAlertModelNotifyListener(mVehicleTirePressureAlertModel);
    }

    /**
     * @brief Method to test setCameraFavoriteStatus() method.
     */
    @Test
    public void test_setCameraFavoriteStatus() throws Exception {
        mVehicleControlsInterfaceManager.setCameraFavoriteStatus(2,true);
    }

    /**
     * @brief Method to test getCameraAvailabilityStatus() method.
     */
    @Test
    public void test_getCameraAvailabilityStatus() throws Exception {
        mVehicleControlsInterfaceManager.getCameraAvailabilityStatus();
    }


    /**
     * @brief Method to test getCameraAvailableControls() method.
     */
    @Test
    public void test_getCameraAvailableControls() throws Exception {
        mVehicleControlsInterfaceManager.getCameraAvailableControls(2);
    }

    /**
     * @brief Method to test getAvailableCameras() method.
     */
    @Test
    public void test_getAvailableCameras() throws Exception {
        mVehicleControlsInterfaceManager.getAvailableCameras();
    }

    /**
     * @brief Method to test getCameraTabAvailabilityStatus() method.
     */
    @Test
    public void test_getCameraTabAvailabilityStatus() throws Exception {
        mVehicleControlsInterfaceManager.getCameraTabAvailabilityStatus();
    }

    /**
     * @brief Method to test getAvailableShortcutControls() method.
     */
    @Test
    public void test_getAvailableShortcutControls() throws Exception {
        mVehicleControlsInterfaceManager.getAvailableShortcutControls();
    }

    /**
     * @brief Method to test isControlServiceInterfaceNull() method.
     */
    @Test
    public void test_isControlServiceInterfaceNull() throws Exception {
        mVehicleControlsInterfaceManager.isControlServiceInterfaceNull();
    }

    /**
     * @brief Method to test notifyThirdrowHeadRestStatus() method.
     */
    @Test
    public void test_notifyThirdrowHeadRestStatus() throws Exception {
        mVehicleControlsInterfaceManager.notifyThirdrowHeadRestStatus(1);
    }

    /**
     * @brief Method to test notifyTrailerWorkingCondition() method.
     */
    @Test
    public void test_notifyTrailerWorkingCondition() throws Exception {
        int propertyName[] = {3129, 3130, 3200};
        for (int i = 0; i < propertyName.length; i++) {
            mVehicleControlsInterfaceManager.notifyTrailerWorkingCondition(propertyName[i],
                    1,mContext);
        }
    }

     /**
     *  @brief Method to test notifyPlacardTirePressureInvalid service.
     */
     @Test
     public void test_notifyPlacardTirePressure_Invalid() throws Exception {
         int index[] = {-1, 0, 1, 5};
         for (int i = 0; i < index.length; i++) {
             mVehicleControlsInterfaceManager.notifyPlacardTirePressure(index[i],
                     (new PlacardTirePressure(10, 10)));
         }
     }

    /**
     * @brief Method to test removeShortcut() method.
     */
    @Test
    public void test_removeShortcut() throws Exception {
        mVehicleControlsInterfaceManager.removeShortcut("shortcutId");
    }

    /**
     * @brief Method to test removeShortcut() method with ControlsServiceInterface null.
     */
    @Test
    public void test_removeShortcut_controlsServiceInterfaceNull() throws Exception {
        setPrivateField("mControlsServiceInterface", null);
        mVehicleControlsInterfaceManager.removeShortcut("shortcutId");
    }

    @Test
    public void test_isShortcutSavedForCurrentProfile() throws Exception {
        mVehicleControlsInterfaceManager.isShortcutSavedForCurrentProfile(1025);
    }

}