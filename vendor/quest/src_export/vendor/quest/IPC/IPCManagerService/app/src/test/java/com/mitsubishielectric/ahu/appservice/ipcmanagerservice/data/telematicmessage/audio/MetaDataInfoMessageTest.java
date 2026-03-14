package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.TelematicsIpcSettingRequest;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the MetaDataInfoManager.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MetaDataInfoMessage.class, Util.class})
public class MetaDataInfoMessageTest {

    @Mock
    MetaDataInfoMessage metaDataInfoMessage;

    @Mock
    MetaDataInformation metaDataInformation;

    int infoCode;

    String  text1;

    String text2;

    String  text3;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        metaDataInfoMessage = new MetaDataInfoMessage();
    }

    @Test
    public void test_MetaDataInfoMessage(){
        infoCode = 10;
        text1 = "msg";
        text2 = "new";
        text3 = "msg";
        metaDataInfoMessage = new MetaDataInfoMessage(infoCode,metaDataInformation,text1,text2,text3);
    }

    @Test
    public void test_updateCurrentTimeMetaData(){
        metaDataInfoMessage.updateCurrentTimeMetaData(metaDataInfoMessage);
    }

    @Test
    public void test_getInfoCode(){
        int infoCode = metaDataInfoMessage.getInfoCode();
        Assert.assertNotNull(infoCode);
    }

    @Test
    public void test_getDlsList(){
        metaDataInfoMessage.getDlsList();
    }

    @Test
    public void test_getRadioTextList(){
        metaDataInfoMessage.getRadioTextList();
    }

    @Test
    public void test_getUtfText1(){
        metaDataInfoMessage.getUtfText1();
    }

    @Test
    public void test_getUtfText2(){
        metaDataInfoMessage.getUtfText2();
    }

    @Test
    public void test_getUtfText3(){
        metaDataInfoMessage.getUtfText3();
    }


    @Test
    public void test_toString(){
        metaDataInfoMessage.toString();
    }
}
