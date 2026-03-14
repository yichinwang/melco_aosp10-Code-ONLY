package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneInfoManagerForCherokee.class, PhoneInfoRequestForCherokee.class, Parcel.class,
        Util.class, VCString.class})
public class PhoneInfoManagerForMxTest {

    /**
     * Variable to store mock object of PhoneInfoManagerForMx
     */
    @InjectMocks
    private PhoneInfoManagerForMx mPhoneInfoManagerForMx;

    @Mock
    AbstractCommand noTextReq;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void getInstance() {
        PhoneInfoManagerForMx result = PhoneInfoManagerForMx.getInstance();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test preparePhoneMsgForMx() method.
     */
    @Test
    public void preparePhoneMsgForMx() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        mPhoneInfoManagerForMx = PhoneInfoManagerForMx.getInstance();
        PhoneData phoneData = new PhoneData();
        phoneData.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT);
        phoneData.setTextData("");
        PhoneInfoMessageForCherokeeAndMx phoneInfoMessageForMX = new PhoneInfoMessageForCherokeeAndMx(phoneData,
                null, null);
        AbstractCommand result = mPhoneInfoManagerForMx.preparePhoneMsgForMx(phoneInfoMessageForMX);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test prepareClusterButtonInfoCode() method.
     */
    @Test
    public void test_prepareClusterButtonInfoCode() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        mPhoneInfoManagerForMx = PhoneInfoManagerForMx.getInstance();
        PhoneData phoneData = new PhoneData();
        phoneData.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL);
        phoneData.setTextData("");
        PhoneInfoMessageForCherokeeAndMx phoneInfoMessageForCherokeeAndMx = new PhoneInfoMessageForCherokeeAndMx(phoneData,
                null, null);
        IpcRequestData ipcRequestData = phoneInfoMessageForCherokeeAndMx;
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        AbstractCommand result = mPhoneInfoManagerForMx
                .prepareClusterButtonInfoCode(ipcRequestData);
        Assert.assertNull(result);
    }

    /**
     * @brief Method to testonVehicleConfigServiceBinderReceived.
     */
    @Test
    public void test_onVehicleConfigServiceBinderReceived() {
        mPhoneInfoManagerForMx.vehicleConfigServiceBinderReceived();
    }

    /**
     * @brief Method to test preparePhoneMsgForCherokee() method for null data.
     */
    @Test
    public void test_preparePhoneMsgForMx_null() {
        AbstractCommand result = mPhoneInfoManagerForMx.preparePhoneMsgForMx(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test getNoTextReq.
     */
    @Test
    public void test_getNoTextReq() {
       mPhoneInfoManagerForMx.getNoTextReq();
    }

    /**
     * @brief Method to test setNoTextReq.
     */
    @Test
    public void test_setNoTextReq() {
        mPhoneInfoManagerForMx.setNoTextReq(noTextReq);
    }

}