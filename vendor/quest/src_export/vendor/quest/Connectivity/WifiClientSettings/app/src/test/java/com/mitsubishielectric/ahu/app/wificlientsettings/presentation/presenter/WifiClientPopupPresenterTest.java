package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.DriverDistractionModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientPopupModel;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test class for WifiClientPopupPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class,WifiClientPopupModel.class,ExtSrvManager.class, LogUtility.class, PopupManager.class})
public class WifiClientPopupPresenterTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;


    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    PopupManager popupManager;

    @Mock
    IWifiClientPopupPresenter iWifiClientPopupPresenter;

    @Mock
    WifiClientPopupModel wifiClientPopupModel;

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = iWifiClientPopupPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(iWifiClientPopupPresenter, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(WifiClientPopupModel.class);
        Mockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        Mockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        iWifiClientPopupPresenter = WifiClientPopupPresenter.getInstance();
    }

    /**
     * @brief Test Method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        iWifiClientPopupPresenter.initialize(mock(Context.class));
    }

    /**
     * @brief Test Method used to show popup.
     */
    @Test
    public void testShowPopup() throws Exception {
        setPrivateField("mWifiClientPopupModel", mock(WifiClientPopupModel.class));
        int result = iWifiClientPopupPresenter.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testUnBindPopupService() throws Exception{
        iWifiClientPopupPresenter.unbindPopupService(mock(Context.class));
    }


    /**
     * @brief Test Method used to dismiss current showing popup.
     */
    @Test
    public void testDismissPopup() throws Exception {
        boolean result = iWifiClientPopupPresenter.dismissPopup(0);
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Test Method used to dismiss all popups.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        iWifiClientPopupPresenter.dismissAllPopup();
    }


    /**
     * @brief Test Method used ti register intents for receiver.
     */
    @Test
    public void testRegisterIntent() throws Exception {
        List<Intent> intentList = new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_AIRPLANE_MODE_CHANGED));
        iWifiClientPopupPresenter.registerIntent(intentList, 0);
    }

    @Test
    public void testIsShowing() throws Exception{
        boolean result = iWifiClientPopupPresenter.isShowing(0);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testGetReceiptNumber() throws Exception{
        wifiClientPopupModel = mock(WifiClientPopupModel.class);
        setPrivateField("mWifiClientPopupModel", wifiClientPopupModel);
        when(wifiClientPopupModel.isShowing(anyInt())).thenReturn(true);
        int result = iWifiClientPopupPresenter.getReceiptNumber(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testRemovePopupFromList() throws Exception{
        iWifiClientPopupPresenter.removePopupFromList(1);
    }
}
