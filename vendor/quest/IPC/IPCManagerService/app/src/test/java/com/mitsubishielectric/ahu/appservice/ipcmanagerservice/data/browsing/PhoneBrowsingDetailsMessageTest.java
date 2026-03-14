package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

/**
 * @brief Junit test class for the PhoneBrowsingDetailsMessage.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneBrowsingDetailsMessage.class})
public class PhoneBrowsingDetailsMessageTest {

    /**
     * Variable to store instance of PhoneBrowsingDetailsMessage.
     */
    PhoneBrowsingDetailsMessage phoneBrowsingDetailsMessage;

    /**
     * Variable to store instance of PhoneStatus.
     */
    @Mock
    PhoneStatus mPhoneStatus;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mPhoneStatus.setBatteryLevel(10);
        mPhoneStatus.setConnectedPhoneId(2);
        mPhoneStatus.setFavourite(1);
        mPhoneStatus.setNetworkId(1);
        mPhoneStatus.setPowerSignal(10);
        ArrayList<CallListItem> callListItems = new ArrayList<>();
        for(int index = 0; index < 10 ; index++) {
            CallListItem callListItem1 = new CallListItem();
            callListItem1.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
            callListItem1.setCallerId("abcd" + index);
            callListItems.add(callListItem1);
        }
        phoneBrowsingDetailsMessage = new PhoneBrowsingDetailsMessage(mPhoneStatus,1,callListItems);
    }

    /**
     * @brief Method to test the constructor.
     */
    @Test
    public void test_PhoneBrowsingDetailsMessage() throws Exception {
        Assert.assertNotNull(phoneBrowsingDetailsMessage);
    }

    /**
     * @brief Method to getBatteryLevel
     */
    @Test
    public void test_getBatteryLevel() throws Exception {
       int result = phoneBrowsingDetailsMessage.getBatteryLevel();
       Assert.assertEquals(result, mPhoneStatus.getBatteryLevel());
    }

    /**
     * @brief Method to getConnectedPhoneId
     */
    @Test
    public void test_getConnectedPhoneId() throws Exception {
        int result = phoneBrowsingDetailsMessage.getConnectedPhoneId();
        Assert.assertEquals(result, mPhoneStatus.getConnectedPhoneId());
    }

    /**
     * @brief Method to getIsFavorite
     */
    @Test
    public void test_getIsFavorite() throws Exception {
        int result = phoneBrowsingDetailsMessage.getIsFavorite();
        Assert.assertEquals(result, mPhoneStatus.getFavourite());
    }

    /**
     * @brief Method to getNetworkId
     */
    @Test
    public void test_getNetworkId() throws Exception {
        int result = phoneBrowsingDetailsMessage.getNetworkId();
        Assert.assertEquals(result, mPhoneStatus.getNetworkId());
    }

    /**
     * @brief Method to getPowerSignal
     */
    @Test
    public void test_getPowerSignal() throws Exception {
        int result = phoneBrowsingDetailsMessage.getPowerSignal();
        Assert.assertEquals(result, mPhoneStatus.getPowerSignal());
    }

}