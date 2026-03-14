/**
 * @file      TbmFotaUpdatePopupPresenterTest.java
 * @brief     Test class for TbmFotaUpdatePopupPresenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi.presentation.presenter;

import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.tbmfotahmi.domain.model.TbmFotaUpdatePopupModel;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief test class for TbmFotaUpdatePopupPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PopupManager.class, ExtSrvManager.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmFotaUpdatePopupPresenterTest {

    /**
     * Instance of ITbmFotaUpdatePopupPresenter.
     */
    @Mock
    ITbmFotaUpdatePopupPresenter sInstance;

    /**
     * Instance of TbmFotaUpdatePopupModel.
     */
    @Mock
    TbmFotaUpdatePopupModel mSoftwareUpdatePopupModel;

    /**
     * Instance of TbmFotaUpdatePopupPresenter.
     */
//    @InjectMocks
    TbmFotaUpdatePopupPresenter softwareUpdatePopupPresenter;

    /**
     * Instance of ExtPopupReqInfo.
     */
    @Mock
    ExtPopupReqInfo extPopupReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    @Mock
    ExtPopupNotificationListener extPopupNotificationListener;


    /**
     * Instance of ExtPopupUpdateInfo.
     */
    @Mock
    ExtPopupUpdateInfo extPopupUpdateInfo;

    @Mock
    ExtSrvManager extSrvManager;
    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    PopupManager popupManager;

    @Mock
    ITbmFotaUpdatePopupPresenter iTbmFotaUpdatePopupPresenter;


    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.when(PopupManager.getInstance()).thenReturn(popupManager);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        iTbmFotaUpdatePopupPresenter = TbmFotaUpdatePopupPresenter.getInstance();
        Field field = iTbmFotaUpdatePopupPresenter.getClass().getDeclaredField("mSoftwareUpdatePopupModel");
        field.setAccessible(true);
        field.set(iTbmFotaUpdatePopupPresenter,mSoftwareUpdatePopupModel);
    }

    /**
     * @brief TEst method to get the instance of TbmFotaUpdatePopupPresenter
     */
    @Test
    public void testGetInstance() throws Exception {
        ITbmFotaUpdatePopupPresenter result = TbmFotaUpdatePopupPresenter.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test method used to initialize the services.
     */
    @Test
    public void testInitialize() throws Exception {
        iTbmFotaUpdatePopupPresenter.initialize(null);
    }

    /**
     * @brief Test method used to show popup.
     */
    @Test
    public void testShowPopup() throws Exception {
/*        Field field = mSoftwareUpdatePopupModel.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mSoftwareUpdatePopupModel, mock(Context.class));*/
        //when(mSoftwareUpdatePopupModel.showPopup(anyInt(), extPopupReqInfo, extPopupNotificationListener)).thenReturn(0);
        int result = iTbmFotaUpdatePopupPresenter.showPopup(0, null, null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used to update popup.
     */
    @Test
    public void testUpdatePopup() throws Exception {
        //when(mSoftwareUpdatePopupModel.updatePopup(anyInt(), extPopupUpdateInfo)).thenReturn(true);

        boolean result = iTbmFotaUpdatePopupPresenter.updatePopup(0, null);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test method used to dismiss popup.
     */
    @Test
    public void testDismissPopup() throws Exception {
        when(mSoftwareUpdatePopupModel.dismissPopup(anyInt())).thenReturn(true);

        boolean result = iTbmFotaUpdatePopupPresenter.dismissPopup(0);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test method used to dismiss all popup.
     */
    @Test
    public void testDismissAllPopup() throws Exception {
        iTbmFotaUpdatePopupPresenter.dismissAllPopup();
    }

    /**
     * @brief Test method used to register intent for popup.
     */
    @Test
    public void testRegisterIntent() throws Exception {
        List<Intent> intentList = new ArrayList<>();
        intentList.add(Intent.getIntent(Intent.ACTION_DEFINE));
        iTbmFotaUpdatePopupPresenter.registerIntent(intentList, 0);
    }

    /**
     * @brief Test method used to find popup is showing.
     */
    @Test
    public void testIsShowing() throws Exception {
        when(mSoftwareUpdatePopupModel.isShowing(anyInt())).thenReturn(true);

        boolean result = iTbmFotaUpdatePopupPresenter.isShowing(0);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test method used to get receipt number.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        when(mSoftwareUpdatePopupModel.isShowing(anyInt())).thenReturn(true);
        when(mSoftwareUpdatePopupModel.getReceiptNumber(anyInt())).thenReturn(0);

        int result = iTbmFotaUpdatePopupPresenter.getReceiptNumber(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetPopupBinder() throws Exception {
        IBinder binder = mock(IBinder.class);
        iTbmFotaUpdatePopupPresenter.setPopUpBinder(binder);
    }
}