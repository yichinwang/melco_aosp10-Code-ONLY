/**
 * @file       BrowsingInfoReqDataManagerTest.java
 * @brief      Test class for BrowsingInfoReqDataManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.browsing;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.IDataNotifier;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicMessageRequest;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief : Testing class for the BrowsingInfoReqDataManager;
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemSettingManager.class,
        Util.class, TelematicMessageRequest.class, Parcel.class})
public class BrowsingInfoReqDataManagerTest {

    /**
     * Variable to store object of BrowsingInfoReqDataManager
     */
    private BrowsingInfoReqDataManager browsingInfoReqDataManager;

    @Mock
    ArrayList<AbstractCommand> mReqDataArrayList;



    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        browsingInfoReqDataManager = BrowsingInfoReqDataManager.getInstance();
        mReqDataArrayList = new ArrayList<>();
        }

    /**
     * @brief Method to test preparePhoneBrowsingData() method.
     */
    @Test
    public void test_preparePhoneBrowsingData() {
        ArrayList<CallListItem> callListItems = new ArrayList<>();
        for(int index = 0; index < 10 ; index++) {
            CallListItem callListItem1 = new CallListItem();
            callListItem1.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
            callListItem1.setCallerId("abcd" + index);
            callListItems.add(callListItem1);
        }

        BrowsingTelematicInfoMessage mBrowsingInfoMessage
                = new BrowsingTelematicInfoMessage(IpcManagerConstants.PhoneBrowsingInfoCode.FULL_LIST_FAVOURITE,
                callListItems);
        mBrowsingInfoMessage.setRequestType(IpcServiceManagerConstants
                .MessageDataType.TELEMATIC_PHONE_BROWSER);
        AbstractCommand cmd = browsingInfoReqDataManager.preparePhoneBrowsingData(mBrowsingInfoMessage);
        Assert.assertNull(cmd);
    }


    /**
     * @brief Method to test processMessageData() method.
     */
    @Test
    public void test_processMessageData() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        ArrayList<CallListItem> callListItems = new ArrayList<>();
        for(int index = 0; index < 10 ; index++) {
            CallListItem callListItem1 = new CallListItem();
            callListItem1.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
            callListItem1.setCallerId("qwertyuiopadsftreyui");
            callListItems.add(callListItem1);
        }
        BrowsingInfoReqDataManager browsingInfoReqDataManager = BrowsingInfoReqDataManager.getInstance();
        browsingInfoReqDataManager.processMessageData((byte) 0, callListItems);
    }

    /**
     * @brief Method to test processMessageData() method for null.
     */
    @Test
    public void test_processMessageData_null() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        BrowsingInfoReqDataManager browsingInfoReqDataManager = BrowsingInfoReqDataManager.getInstance();
        browsingInfoReqDataManager.processMessageData((byte) 0, null);
    }


    /**
     * @brief Method to test processMessageData() method.
     */
    @Test
    public void test_processMessageWithSingleChar() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));
        ArrayList<CallListItem> callListItems = new ArrayList<>();
        for(int index = 0; index < 10 ; index++) {
            CallListItem callListItem1 = new CallListItem();
            callListItem1.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
            callListItem1.setCallerId("qwertyuiopadsftreyui");
            callListItems.add(callListItem1);
        }
        browsingInfoReqDataManager.processMessageData((byte) 0, callListItems);
    }

    /**
     * @brief Method to test processMessageData() method.
     */
    @Test
    public void test_processMessageWithDistortedCharSize() {
        PowerMockito.suppress(PowerMockito.constructor(AbstractCommand.class, Parcel.class));

        ArrayList<CallListItem> callListItems = new ArrayList<>();
        for(int index = 0; index < 5 ; index++) {
            CallListItem callListItem1 = new CallListItem();
            callListItem1.setCallType(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
            if(index == 3) {
                callListItem1.setCallerId("qyevdts");
            } else {
                callListItem1.setCallerId("qwertyuiopadsftreyui");
            }

            callListItems.add(callListItem1);
        }
        BrowsingInfoReqDataManager browsingInfoReqDataManager = BrowsingInfoReqDataManager.getInstance();
        browsingInfoReqDataManager.processMessageData((byte) 0, callListItems);
    }

    @Test
    public  void test_vehicleConfigServiceBinderReceived(){
        browsingInfoReqDataManager.vehicleConfigServiceBinderReceived();
    }

    @Test
    public  void test_getNextDataPart(){
        browsingInfoReqDataManager.getNextDataPart();
    }

    @Test
    public  void test_getDataList() throws Exception {
        Whitebox.invokeMethod(browsingInfoReqDataManager, "getDataList");
    }

    @Test
    public  void test_getDataList_false() throws Exception {
        Whitebox.setInternalState(browsingInfoReqDataManager, "mIsDataPartNull", true);
        Whitebox.invokeMethod(browsingInfoReqDataManager, "getDataList");
    }
    
    @Test
    public  void test_hasMore() throws Exception {
        Whitebox.invokeMethod(browsingInfoReqDataManager, "hasMore");
    }

}
