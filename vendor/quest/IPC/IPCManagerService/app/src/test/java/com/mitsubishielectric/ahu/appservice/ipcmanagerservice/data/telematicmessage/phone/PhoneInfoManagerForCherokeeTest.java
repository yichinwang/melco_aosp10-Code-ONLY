package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager.IpcIsmManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


/**
 * @brief Junit test class for the PhoneInfoManagerForCherokee.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneInfoManagerForCherokee.class, PhoneInfoRequestForCherokee.class, Parcel.class,
        Util.class, VCString.class, IpcIsmManager.class, ISystemStateListener.class})
public class PhoneInfoManagerForCherokeeTest {

    /**
     * Variable to store mock object of PhoneInfoManagerForCherokee
     */
    @InjectMocks
    private PhoneInfoManagerForCherokee mPhoneInfoManagerForCherokee;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        PhoneInfoManagerForCherokee result = PhoneInfoManagerForCherokee.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test preparePhoneMsgForCherokee() method.
     */
    @Test
    public void test_preparePhoneMsgForCherokee() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        mPhoneInfoManagerForCherokee = PhoneInfoManagerForCherokee.getInstance();
        PhoneData phoneData = new PhoneData();
        phoneData.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee.NO_TEXT);
        phoneData.setTextData("");
        PhoneInfoMessageForCherokeeAndMx phoneInfoMessageForCherokeeAndMx = new PhoneInfoMessageForCherokeeAndMx(phoneData,
                null, null);
        AbstractCommand result = mPhoneInfoManagerForCherokee
                .preparePhoneMsgForCherokee(phoneInfoMessageForCherokeeAndMx);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test prepareClusterButtonInfoCode() method.
     */
    @Test
    public void test_prepareClusterButtonInfoCode() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        PowerMockito.suppress(PowerMockito.constructor(IpcIsmManager.class));

        mPhoneInfoManagerForCherokee = PhoneInfoManagerForCherokee.getInstance();
        PhoneData phoneData = new PhoneData();
        phoneData.setInfoCode(IpcManagerConstants.PhoneInfoCodeForCherokee.INCOMING_CALL);
        phoneData.setTextData("");
        PhoneInfoMessageForCherokeeAndMx phoneInfoMessageForCherokeeAndMx = new PhoneInfoMessageForCherokeeAndMx(phoneData,
                null, null);
        IpcRequestData ipcRequestData = phoneInfoMessageForCherokeeAndMx;
        ipcRequestData.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE);
        AbstractCommand result = mPhoneInfoManagerForCherokee
                .prepareClusterButtonInfoCode(ipcRequestData);
        Assert.assertNull(result);
    }

    /**
     * @brief Method to test preparePhoneMsgForCherokee() method for null data.
     */
    @Test
    public void test_preparePhoneMsgForCherokee_null() {
        AbstractCommand result = mPhoneInfoManagerForCherokee.preparePhoneMsgForCherokee(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test vehicleConfigServiceBinderReceived() method.
     */
    @Test
    public void test_onVehicleConfigServiceBinderReceived() throws Exception {
        mPhoneInfoManagerForCherokee.vehicleConfigServiceBinderReceived();
    }
}
