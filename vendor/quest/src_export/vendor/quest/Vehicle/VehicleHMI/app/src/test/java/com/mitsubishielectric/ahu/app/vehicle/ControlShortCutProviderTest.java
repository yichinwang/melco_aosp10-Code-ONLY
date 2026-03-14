package com.mitsubishielectric.ahu.app.vehicle;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import junit.framework.Assert;

import org.bouncycastle.asn1.cmp.POPODecKeyChallContent;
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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for ControlShortCutProvider class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, Util.class, VsmServiceInterfaceManager.class,
        VehicleControlsInterfaceManager.class,ISystemSettingServiceListener.Stub.class, SystemSettingsInterfaceManager.class,SharedPreferences.class})
public class ControlShortCutProviderTest {

    @Mock
    LogUtility mLoggerInstance;
    @Mock
    Context mContext;
    @Mock
    Intent mIntent;

    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    ArrayList<ShortcutControlListItem> mShortcutControlListItem
            = new ArrayList<>();

    @Mock
    ArrayList<VehicleControlShortcutOption> mControlShortcutOptions;

    @Mock
    Map<String, ShortcutControlListItem> mShortcutControlMap;

    ControlShortCutProvider mControlShortCutProvider;
    @Mock
    AppWidgetManager mAppWidgetManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        when(mContext.getApplicationContext()).thenReturn(mContext);
        mControlShortCutProvider = new ControlShortCutProvider();
        suppress(constructor(Util.class));
        suppress(constructor(VsmServiceInterfaceManager.class));
        suppress(constructor(SystemSettingsInterfaceManager.class));
        when(mContext.getSharedPreferences(
            VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        SharedPreferences.Editor editor=PowerMockito.mock(SharedPreferences.Editor.class);
        when(sharedPreferences.edit()).thenReturn(editor);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);
    }

    /**
     * @brief Private Method used to initialize the data members in
     * ControlShortCutProvider class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mControlShortCutProvider.getClass()
                .getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mControlShortCutProvider, value);
    }

    /**
     * @param name           ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     * @brief Method for reflection of private method with parameter
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mControlShortCutProvider.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ControlShortCutProvider result = ControlShortCutProvider.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test onDeleted() method.
     */
    @Test
    public void test_onDeleted() throws Exception {
        SharedPreferences sharedPreferences = Mockito.mock(SharedPreferences.class);
        when(mContext.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE))
                .thenReturn(sharedPreferences);

        when(sharedPreferences.edit()).thenReturn(editor);
        when(editor.remove(anyString())).thenReturn(editor);
        setPrivateMethod("onDeleted", Context.class, int[].class)
                .invoke(mControlShortCutProvider, mContext, new int[]{1});
    }

    /**
     * @brief Method to test onReceive() method.
     */
    @Test
    public void test_onReceive() throws Exception {
        setPrivateMethod("onReceive", Context.class, Intent.class)
                .invoke(mControlShortCutProvider, mContext, mIntent);
    }

    /**
     * @brief Method to test handleShortCutClick() method with control id rear camera.
     */
    @Test
    public void test_handleShortCutClick_rearCamera() throws Exception {
        mControlShortCutProvider.handleShortCutClick(mContext,
                VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA, 5, true);
    }

    /**
     * @brief Method to test handleShortCutClick() method with control id surround camera.
     */
    @Test
    public void test_handleShortCutClick_surroundCamera() throws Exception {
        mControlShortCutProvider.handleShortCutClick(mContext,
                VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA, 3,true);
    }

    /**
     * @brief Method to test handleShortCutClick() method with control id vehicle
     * forward facing camera.
     */
    @Test
    public void testHandleShortCutClickFwdFacingCamera() throws Exception {
        mControlShortCutProvider.handleShortCutClick(mContext,
                VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA, 2, true);
    }

    /**
     * @brief Method to test updateShortcut.
     */
    @Test
    public void testUpdateShortcut() {
        Icon icon = null;
        mControlShortCutProvider.updateShortcut(mContext, 123,
                "title", icon, 22, false);
    }


    @Test
    public void testLoadRearCamera() throws Exception {
        mControlShortCutProvider.loadCamera(mContext, VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA);
    }

    @Test
    public void testLoadSurroundCamera() throws Exception {
        mControlShortCutProvider.loadCamera(mContext, VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA);
    }

    @Test
    public void testLoadFwdFacingCamera() throws Exception {
        mControlShortCutProvider.filterValidShortcuts(
                mContext,mShortcutControlListItem);
        mControlShortCutProvider.loadCamera(mContext, VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA);
    }

    @Test
    public void testUpdateShortcutViews() throws Exception {
        Class controlShortCutProvider = ControlShortCutProvider.class;
        Method method = controlShortCutProvider.getDeclaredMethod("updateShortcutViews", Context.class, int[].class, ArrayList.class);
        method.setAccessible(true);

    }

    /**
     * @brief Method to test filterValidShortcuts.
     */
    @Test
    public void test_filterValidShortcuts() {
        mShortcutControlListItem.add(new ShortcutControlListItem(122, 2,
                UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS,
                UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                false,
                34));


//        AppWidgetManager appWidgetManager=AppWidgetManager.getInstance(mContext.getApplicationContext());
//        when(context.getSystemService(Context.APPWIDGET_SERVICE)).thenReturn(appWidgetManager);
        mControlShortCutProvider.filterValidShortcuts(mContext,
                mShortcutControlListItem);
    }

    /**
     * @brief Method to test isInEditMode.
     */
    @Test
    public void test_isInEditMode() {
        AppWidgetManager appWidgetManager = Mockito.mock(AppWidgetManager.class);
        mControlShortCutProvider.isInEditMode(12,
                appWidgetManager);
    }

    /**
     * @brief Method to test launchCameraApp() method.
     */
    @Test
    public void test_launchCameraApp() throws Exception {
        PackageManager packageManager = Mockito.mock(PackageManager.class);
        when(mContext.getPackageManager())
                .thenReturn(packageManager);
        setPrivateMethod("launchCameraApp", Context.class)
                .invoke(mControlShortCutProvider, mContext);
    }

    /**
     * @brief Method to test updateShortcutEnableStatus.
     */
    @Test
    public void test_updateShortcutEnableStatus() {
        mControlShortCutProvider.updateShortcutEnableStatus(mContext,
                mControlShortcutOptions);
    }

    /**
     * @brief Method to test getThirdRowHeadRestWorkingCondition.
     */
    @Test
    public void test_getThirdRowHeadRestWorkingCondition() {
        mControlShortCutProvider.getThirdRowHeadRestWorkingCondition();
    }

    /**
     * @brief Method to test getActualControlShortcutStatus.
     */
    @Test
    public void test_getActualControlShortcutStatus() {
        mControlShortCutProvider.getActualControlShortcutStatus(22);
    }

    /**
     * @brief Method to test getControlShortcutStatus.
     */
    @Test
    public void test_getControlShortcutStatus() {
        mControlShortCutProvider.getControlShortcutStatus(22);
    }

    /**
     * @brief Method to test sendBroadCastData() method.
     */
    @Test
    public void test_sendBroadCastData() throws Exception {
        setPrivateMethod("sendBroadCastData", Context.class, int.class, int.class)
                .invoke(mControlShortCutProvider, mContext, 1, 2);
    }


    /**
     * @brief Method to test updateControlView() method.
     */
    @Test
    public void test_updateControlView() throws Exception {
        int controlId[] = {VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                VsmServiceInterfaceConstants.Kind.VEHICLE_ECO};
        for (int i = 0; i < controlId.length; i++) {
            setPrivateMethod("updateControlView", int.class, int.class, Context.class)
                    .invoke(mControlShortCutProvider, controlId[i], 2, mContext);
        }
    }


    /**
     * @brief Method to test updateShortcuts() method.
     */
    @Test
    public void test_updateShortcuts() throws Exception {
        when(mAppWidgetManager.getAppWidgetInfo(1)).thenReturn(null);

//        SharedPreferences sharedPreferences=Mockito.mock(SharedPreferences.class);
//        SharedPreferences.Editor editor=sharedPreferences.edit();
//        when(sharedPreferences.edit()).thenReturn(editor);
//        when(editor.remove(anyString())).thenReturn(editor);

      //  PowerMockito.when(SharedPreferences.Editor)

        when(context.getSharedPreferences(
            VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(editor);

        when(editor.remove(anyString())).thenReturn(editor);

        setPrivateMethod("updateShortcuts", Context.class, int[].class, AppWidgetManager.class)
                .invoke(mControlShortCutProvider, mContext, new int[]{1, 2}, mAppWidgetManager);
    }

    /**
     * @brief Method to test updateShortcutOnDdChanges.
     */
    @Test
    public void test_updateShortcutOnDdChanges() {
        mControlShortCutProvider.updateShortcutOnDdChanges(mContext, mShortcutControlMap);
    }

    /**
     * @brief Method to test updateShortcutOnDriverDistraction.
     */
    @Test
    public void test_updateShortcutOnDriverDistraction() {
        mControlShortCutProvider.updateShortcutOnDriverDistraction(mContext, mShortcutControlMap);
    }

    /**
     * @brief Method to test updateShortcutViewStatus.
     */
    @Test
    public void test_updateShortcutViewStatus() {
        mControlShortCutProvider.updateShortcutViewStatus(mContext, mShortcutControlMap);
    }

    /**
     * @brief Method to test showUserActionOnRemoteUi() method.
     */
    @Test
    public void test_showUserActionOnRemoteUi() throws Exception {
        setPrivateMethod("showUserActionOnRemoteUi", Context.class, int.class, int.class)
                .invoke(mControlShortCutProvider, mContext, 1, 2);
    }

    /**
     * @brief Method to test onAppWidgetOptionsChanged() method.
     */
    @Test
    public void test_onAppWidgetOptionsChanged() {
        Bundle bundle = new Bundle();
        bundle.putBoolean(VehicleHmiConstants.EXTRA_EXTERNAL_UPDATE, false);
        when(mAppWidgetManager.getAppWidgetOptions(2)).thenReturn(bundle);
        mControlShortCutProvider.onAppWidgetOptionsChanged(mContext, mAppWidgetManager,
                2, bundle);
    }

    /**
     * @brief Method to test onUpdate.
     */

    @Mock
    SharedPreferences.Editor editor;

    @Mock
    SharedPreferences sharedPreferences;

    @Mock
    Context context;
    @Test
    public void test_onUpdate() {
       when(context.getSharedPreferences(
           VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE)).thenReturn(sharedPreferences);
       when(sharedPreferences.edit()).thenReturn(editor);

       when(editor.remove(anyString())).thenReturn(editor);

        mControlShortCutProvider.onUpdate(mContext, mAppWidgetManager, new int[] {1, 2});


    }

    /**
     * @brief Method to test resetCustomShortcuts.
     */
    @Test
    public void test_resetCustomShortcuts() {
        mControlShortCutProvider.resetCustomShortcuts(mContext);
    }

    /**
     * @brief Method to test resetCustomShortcuts with context null.
     */
    @Test
    public void test_resetCustomShortcuts_contextNull() {
        mControlShortCutProvider.resetCustomShortcuts(null);
    }

    /**
     * @brief Method to test filterValidShortcuts with context null.
     */
    @Test
    public void test_filterValidShortcuts_contextNull() {
        mControlShortCutProvider.filterValidShortcuts(null,
                mShortcutControlListItem);
    }
}