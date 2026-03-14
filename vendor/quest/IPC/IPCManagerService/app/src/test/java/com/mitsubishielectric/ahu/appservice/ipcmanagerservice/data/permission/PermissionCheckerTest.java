package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the PermissionChecker.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PermissionChecker.class})
public class PermissionCheckerTest {

    /**
     * Member variable to hold the instance of Permission checker
     */
    @InjectMocks
    PermissionChecker permissionChecker;

    /**
     * Member variable to hold the instance of PackageManager
     */
    @Mock
    PackageManager packageManager;

    /**
     * Member variable to hold the instance of Application
     */
    @Mock
    Application application;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context context;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        permissionChecker = PermissionChecker.getInstance();

    }

    /**
     * @brief Method to check setApplication.
     */
    @Test
    public void test_setApplication() {
        permissionChecker.setApplication(application);
    }

    /**
     * @brief Method to check setContext.
     */
    @Test
    public void test_setContext() {
        permissionChecker.setContext(context);
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void getInstance() throws Exception{
        permissionChecker = PermissionChecker.getInstance();
    }

    /**
     * @brief Method to check getIsTimeAndDatePermissionAvailable.
     */
    @Test
    public void getIsTimeAndDatePermissionAvailable() throws Exception{
        String[] packages = new String[]{"packageName"};
        when(context.getPackageManager()).thenReturn(packageManager);
        when(application.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getPackagesForUid(1)).thenReturn(packages);
        String pm= packages[0];
        when(packageManager.checkPermission(IpcServiceManagerConstants.TIME_DATE_PERMISSION, pm)).thenReturn(1);
        Whitebox.setInternalState(permissionChecker,"mContext",context);
        Whitebox.setInternalState(permissionChecker,"mApplication",application);
        permissionChecker.getIsTimeAndDatePermissionAvailable(1);
    }

    /**
     * @brief Method to check checkPermission.
     */
    @Test
    public void test_checkPermission() throws Exception {
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.checkPermission(IpcServiceManagerConstants.TIME_DATE_PERMISSION,"checkpermission")).thenReturn(0);
        Whitebox.invokeMethod(permissionChecker, "checkPermission",context,"checkpermission");
    }
}