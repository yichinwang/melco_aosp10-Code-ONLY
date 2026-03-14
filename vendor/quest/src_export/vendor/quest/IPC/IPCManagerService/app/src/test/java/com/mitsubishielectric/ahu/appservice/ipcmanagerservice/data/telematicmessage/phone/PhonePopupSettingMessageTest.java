package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.phone;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the PhonePopupSettingMessage.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PhonePopupSettingMessage.class})
public class PhonePopupSettingMessageTest {

    /**
     * varible to store the object of PhonePopupSettingMessage.class
     */
    PhonePopupSettingMessage phonePopupSettingMessage;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        int phonePopUpSetting = 10;
        phonePopupSettingMessage = new PhonePopupSettingMessage(phonePopUpSetting);
    }

    @Test
    public void test_PhonePopupSettingMessage(){
        int phonePopUpSetting = 10;
        phonePopupSettingMessage = new PhonePopupSettingMessage(phonePopUpSetting);
    }

    @Test
    public void test_getPhonePopupSetting(){
        int phonePopupSetting = phonePopupSettingMessage.getPhonePopupSetting();
        Assert.assertNotNull(phonePopupSettingMessage);
    }
}

