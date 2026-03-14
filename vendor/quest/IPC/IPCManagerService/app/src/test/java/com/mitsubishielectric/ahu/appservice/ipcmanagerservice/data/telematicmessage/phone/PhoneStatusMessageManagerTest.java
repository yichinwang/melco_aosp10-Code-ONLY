package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the PhoneStatusMessageManager.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneStatusMessageManager.class,PhoneDetailsMessage.class})
public class PhoneStatusMessageManagerTest {

    /**
     * varible to store the object of PhonePopupSettingMessage.class
     */
    PhoneStatusMessageManager phoneStatusMessageManager;

    /**
     * varible to store the object of IPCRequest class
     */
    @Mock
    IpcRequestData ipcRequestData;

    @Mock
    RequestManager requestManager;
    /**
     * varible to store the object of AbstractCommand.class
     */
    @Mock
    AbstractCommand request;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        phoneStatusMessageManager = PhoneStatusMessageManager.getInstance();
    }

    /**
     * Test Method for getInstance()
     */
    @Test
    public void test_getInstance() {
        phoneStatusMessageManager.getInstance();
    }

    /**
     * Test Method for preparePhoneDetailRequest()
     */
    @Test
    public void test_preparePhoneDetailRequest() {
        ipcRequestData = null;
        phoneStatusMessageManager.preparePhoneDetailRequest(ipcRequestData);
    }

    /**
     * Test Method for preparePhoneDetailRequest()
     */
    @Test
    public void test_preparePhoneDetailRequest_else() {

        phoneStatusMessageManager.preparePhoneDetailRequest(ipcRequestData);
    }

    /**
     * Test Method for setTelematicRequest(()
     */
    @Test
    public void test_setTelematicRequest() {
        AbstractCommand abstractCommand = mock(AbstractCommand.class);
        phoneStatusMessageManager.setTelematicRequest(abstractCommand);
    }

    /**
     * Test Method for getTelematicRequest(()
     */
    @Test
    public void test_getTelematicRequest() {
        phoneStatusMessageManager.getTelematicRequest();
    }

    /**
     * Test Method for preparePhoneBrowsingDetailRequest(()
     */
    @Test
    public void test_preparePhoneBrowsingDetailRequest() {
        ipcRequestData=null;

        phoneStatusMessageManager.preparePhoneBrowsingDetailRequest(ipcRequestData);
    }


    /**
     * Test Method for preparePhoneBrowsingDetailRequest(()
     */
    @Test
    public void test_preparePhoneBrowsingDetailRequest_else() {

        phoneStatusMessageManager.preparePhoneBrowsingDetailRequest(ipcRequestData);
    }

    /**
     * Test Method for vehicleConfigServiceBinderReceived(()
     */
    @Test
    public void test_vehicleConfigServiceBinderReceived() {
         phoneStatusMessageManager.vehicleConfigServiceBinderReceived();
    }

    /**
     * Test Method for prepareTelematicRequest(()
     */
    @Test
    public void test_prepareTelematicRequest() throws Exception {
        PhoneDetailsMessage message = mock(PhoneDetailsMessage.class);
        Whitebox.invokeMethod(phoneStatusMessageManager,"prepareTelematicRequest",message);
    }

    /**
     * Test Method for prepareTelematicRequest(()
     */
    @Test
    public void test_prepareTelematicRequest_else() throws Exception {
        PhoneDetailsMessage message = mock(PhoneDetailsMessage.class);
        Whitebox.invokeMethod(phoneStatusMessageManager,"prepareTelematicRequest",message);
    }



    /**
     * Test Method for preparePhoneStatusRequest(()
     */
    @Test
    public void test_preparePhoneStatusRequest() throws Exception {
        PhoneDetailsMessage message = mock(PhoneDetailsMessage.class);
        Whitebox.invokeMethod(phoneStatusMessageManager,"preparePhoneStatusRequest",1,1,1,1,1);
    }
}
