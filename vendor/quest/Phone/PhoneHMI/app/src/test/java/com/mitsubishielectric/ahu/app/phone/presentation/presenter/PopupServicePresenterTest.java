/**
 * @file        PopupServicePresenterTest.java
 * @brief       Test class for PopupServicePresenter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.phone.domain.model.IPopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.*;
@RunWith(PowerMockRunner.class)
@PrepareForTest(PopupServiceModel.class)

/**
 * @brief Test class for PopupServicePresenter
 */
public class PopupServicePresenterTest {

    /**
     * Instance of IPopupServiceModel class.
     */

    IPopupServiceModel mPopupModel;

    /**
     * Instance of DeviceData class.
     */
    IPopupServicePresenter mPopupServicePresenter;

    /**
     * Instance of Context class.
     */
    Context mContext;
    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";
    /**
     * Instance of ConcurrentHashMap class.
     */
    ConcurrentHashMap<Integer, String> mReceiptMap=new ConcurrentHashMap<>();

    /**
     * @brief Method to set value to private fields in PopupServicePresenter
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPopupServicePresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mPopupServicePresenter, value);

    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {

        MockitoAnnotations.initMocks(this);
        mContext = mock(Context.class);
        mPopupModel = mock(IPopupServiceModel.class);
        PowerMockito.mockStatic(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupModel);
        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

    }

    /**
     * @brief Test function used to test GetInstance method.
     */
    @Test
    public void testGetInstance() throws Exception {
        IPopupServicePresenter result = PopupServicePresenter.getInstance(null);
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test function used to test showPopup method.
     */
    @Test
    public void testShowPopup() throws Exception {
        when(mPopupModel.showPopup(any())).thenReturn(0);
        int result = mPopupServicePresenter.showPopup(null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test cancelPopup method.
     */
    @Test
    public void testCancelPopup() throws Exception {

        setPrivateField("mPopupModel",mPopupModel);
        when(mPopupModel.cancelPopup(0)).thenReturn(true);
        boolean result = mPopupServicePresenter.cancelPopup(0);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test updatePopup method.
     */
    @Test
    public void testUpdatePopup() throws Exception {
        setPrivateField("mPopupModel",mPopupModel);
        when(mPopupModel.updatePopup(0, null)).thenReturn(true);
        boolean result = mPopupServicePresenter.updatePopup(0, null);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test cancelAllPairingPopups method.
     */
    @Test
    public void testCancelAllPairingPopups() throws Exception {
        setPrivateField("mPopupModel",mPopupModel);
        when(mPopupModel.cancelAllPairingPopups()).thenReturn(true);
        boolean result = mPopupServicePresenter.cancelAllPairingPopups();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to test clearPairingPopupId method.
     */
    @Test
    public void testClearPairingPopupId() throws Exception {
        mPopupServicePresenter.clearPairingPopupId(0, 0);
    }

    /**
     * @brief Test function used to test cancelAllPopups method.
     */
    @Test
    public void testCancelAllPopups() throws Exception {
        mPopupServicePresenter.cancelAllPopups();
    }

    /**
     * @brief Test function used to test GetReceiptCancelMapList method.
     */
    @Test
    public void testGetReceiptCancelMapList() throws Exception {
        setPrivateField("mPopupModel",mPopupModel);
        when(mPopupModel.getReceiptCancelMapList()).thenReturn(mReceiptMap);
        ConcurrentHashMap<Integer, String> result = mPopupServicePresenter.getReceiptCancelMapList();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test function used to test SetReceiptCancelMapList method.
     */
    @Test
    public void testSetReceiptCancelMapList() throws Exception {
        mPopupServicePresenter.setReceiptCancelMapList(mReceiptMap);
    }
    /**
     * @brief Test function used to test setShownDeviceDataMapList method.
     */
    @Test
    public void testSetShownDeviceDataMapList() throws Exception {
        mPopupServicePresenter.setShownDeviceDataMapList(mDeviceId, "deviceName");
    }

    /**
     * @brief Test function used to test removeShownDeviceDataMapList method.
     */
    @Test
    public void testRemoveShownDeviceDataMapList() throws Exception {
        mPopupServicePresenter.removeShownDeviceDataMapList(mDeviceId);
    }

    /**
     * @brief Test function used to test setPopupServiceBinder method.
     */
    @Test
    public void testSetPopupServiceBinder() throws Exception {
        IBinder binder = mock(IBinder.class);
        mPopupServicePresenter.setPopupServiceBinder(mContext, binder);
    }

    /**
     * @brief Test method used  test isSamePopupShown method .
     */
    @Test
    public void testisSamePopupShown() throws Exception {
        Bundle bundle = new Bundle();
        boolean result = mPopupServicePresenter.isSamePopupShown(bundle);
        assertEquals(false, result);
    }

    /**
     * @brief Test function used to get status of pairing popup.
     */
    @Test
    public void test_getPairingPopupShowStatus() {
        mPopupServicePresenter.getPairingPopupShowStatus();
    }
}