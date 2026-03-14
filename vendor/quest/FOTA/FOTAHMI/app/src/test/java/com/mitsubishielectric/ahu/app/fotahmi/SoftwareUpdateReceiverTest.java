/**
 * @file      SoftwareUpdateReceiverTest.java
 * @brief     Test class for SoftwareUpdateReceiver
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi;

import static com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DdServiceInterface;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.WifiSoftwareUpdateScheduleConfirmationPopup;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.xmlpull.v1.sax2.Driver;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;

/**
 * @brief test class for SoftwareUpdateReceiver.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, DriverDistractionModel.class})
public class SoftwareUpdateReceiverTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of SoftwareUpdateReceiver.
     */
    @Mock
    SoftwareUpdateReceiver softwareUpdateReceiver;


    @Mock
    Intent intent;

    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter ;

    @Mock
    DriverDistractionModel driverDistractionModel;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionModel.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        softwareUpdateReceiver = new SoftwareUpdateReceiver();
        driverDistractionModel = mock(DriverDistractionModel.class);


        when(intent.getExtras()).thenReturn(mock(Bundle.class));

/*        Field field  = driverDistractionModel.getClass().getDeclaredField("mDdServiceInterface");
        field.setAccessible(true);
        field.set(driverDistractionModel,mock(DdServiceInterface.class));*/


    }

    /**
     * Test method called when the BroadcastReceiver is receiving an Intent
     * broadcast.  During this time you can use the other methods on
     * BroadcastReceiver to view/modify the current result values.
     */
    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_CONFIG() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_CONFIG);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_REQUEST() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REQUEST);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_PROGRESS_MSG_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_PROGRESS_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_INT)).thenReturn(FotaHmiConstants.SOFTWARE_UPDATE_WAITING_PROGRESS_NUMBER);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_PROGRESS_MSG_ifIf() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_PROGRESS_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_PROGRESS_INT)).thenReturn(FotaHmiConstants.TYPE_DRIVER_DISTRACTION_STATUS);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_PROGRESS_MSG_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getExtras()).thenReturn(null);
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_PROGRESS_MSG);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_REBOOT_REQUEST_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_REBOOT_REQUEST);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void testOnReceive_ifIf_ACTION_OTA_REBOOT_REQUEST_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getExtras()).thenReturn(null);
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_REBOOT_REQUEST);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_COMPLETE_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_COMPLETE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_COMPLETE_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getExtras()).thenReturn(null);
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_COMPLETE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_INVALID_PACKAGE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_INVALID_PACKAGE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_SAME_PACKAGE_VERSION() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_SAME_PACKAGE_VERSION);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_LOWER_PACKAGE_VERSION() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_LOWER_PACKAGE_VERSION);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_USB_REMOVED() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_USB_REMOVED);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_NOT_ENOUGH_FREE_SPACE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_UPDATE_FAILED() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_UPDATE_FAILED);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_BRICKED_DEVICE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_BRICKED_DEVICE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_if_ERROR_OTA_VCPU_UPDATE_ERROR() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_VCPU_UPDATE_ERROR);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getExtras()).thenReturn(null);
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ERROR_MSG() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras()).thenReturn(null);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_HAS_INTERRUPTED_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_USB_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_USB_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test(expected = NullPointerException.class)
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_CONFIG() throws Exception {
        IDriverDistractionPresenter iDriverDistractionPresenter = mock(IDriverDistractionPresenter.class);
        DriverDistractionModel driverDistractionModel = new DriverDistractionModel(iDriverDistractionPresenter);
        Field field  = driverDistractionModel.getClass().getDeclaredField("mDdServiceInterface");
        field.setAccessible(true);

        driverDistractionModel.initialize(mock(Context.class));
        field.set(driverDistractionModel,mock(DdServiceInterface.class));

        driverDistractionModel.initialize(mock(Context.class));
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_CONFIG);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test(expected = NullPointerException.class)
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_REQUEST() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REQUEST);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test(expected = NullPointerException.class)
    public void testOnReceive_ifIfElseIf_ACTION_OTA_FORCED_UPDATE_REQUEST() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_FORCED_UPDATE_REQUEST);

        Context context = mock(Context.class);
        when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_PROGRESS_MSG() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_PROGRESS_MSG);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_PROGRESS_MSG_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_PROGRESS_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(-1);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_REBOOT_REQUEST() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_REBOOT_REQUEST);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_COMPLETE_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_COMPLETE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_COMPLETE_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(null);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_COMPLETE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_REMINDER() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL_if() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL_else() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(null);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_WIFI_CLIENT_SETTINGS_WIFI_ENABLE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_ENABLE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_WIFI_CLIENT_SETTINGS_WIFI_DISABLE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_DISABLE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_WIFI_CLIENT_SETTINGS_WIFI_CANCELED() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(FotaHmiConstants.WIFI_CLIENT_SETTINGS_WIFI_CANCELED);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void testOnReceive_ifIfElseIf_WIFI_CLIENT_TIMER_INTENT() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(FotaHmiConstants.WIFI_CLIENT_TIMER_INTENT);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_LOWER_PACKAGE_VERSION() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_LOWER_PACKAGE_VERSION);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_SAME_PACKAGE_VERSION() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_SAME_PACKAGE_VERSION);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_BRICKED_DEVICE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_BRICKED_DEVICE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_NOT_ENOUGH_FREE_SPACE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_NOT_ENOUGH_FREE_SPACE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_INVALID_PACKAGE() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_INVALID_PACKAGE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIfElse_ACTION_OTA_ERROR_MSG_ERROR_OTA_VCPU_UPDATE_ERROR() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(FotaHmiConstants.HU_FOTA_ACTION);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_VCPU_UPDATE_ERROR);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIfElseIf_ACTION_OTA_ERROR_MSG_ERROR_OTA_VCPU_UPDATE_ERROR() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ERROR_MSG);
        when(intent.getExtras().getInt(Const.EXTRA_OTA_ERROR_INT)).thenReturn(Const.ERROR_OTA_VCPU_UPDATE_ERROR);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_ifIf_ACTION_OTA_UPDATE_HAS_INTERRUPTED() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void testOnReceive_ifIf_ACTION_OTA_ROLLBACK_ATTEMPT() throws Exception {
        when(intent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(intent.getCategories()).thenReturn(Collections.singleton(Const.CATEGORY_WIFI_UPDATE));
        when(intent.getAction()).thenReturn(Const.ACTION_OTA_ROLLBACK_ATTEMPT);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void testSendBroadcastToDismissScheduler() throws Exception{
        Method method = SoftwareUpdateReceiver.class.getDeclaredMethod("sendBroadcastToDismissScheduler", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateReceiver,PowerMockito.mock(Context.class));
    }

    @Test(expected = NullPointerException.class)
    public void testOnReceive_elseIf1_ACTION_TYPE_CONFIRMATION_POPUP() throws Exception{
        when(intent.hasCategory(FotaHmiConstants.CATEGORY_CONFIRMATION_POPUP)).thenReturn(true);
        when(intent.getAction()).thenReturn(ACTION_TYPE_CONFIRMATION_POPUP);
        Context context = mock(Context.class);
        WifiSoftwareUpdateScheduleConfirmationPopup wifiSoftwareUpdateScheduleConfirmationPopup = new WifiSoftwareUpdateScheduleConfirmationPopup(context);
        Field field = WifiSoftwareUpdateScheduleConfirmationPopup.class.getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(wifiSoftwareUpdateScheduleConfirmationPopup,mock(Context.class));
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_elseIf_ACTION_USER_INTERACTION_FROM_POPUP() throws Exception{
        when(intent.getAction()).thenReturn(FotaHmiConstants.ACTION_USER_INTERACTION_FROM_POPUP);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_else() throws Exception{
        when(intent.getAction()).thenReturn(FotaHmiConstants.PROXI_CAN_ARCHI_CODE);
        softwareUpdateReceiver.onReceive(mock(Context.class), intent);
    }
}