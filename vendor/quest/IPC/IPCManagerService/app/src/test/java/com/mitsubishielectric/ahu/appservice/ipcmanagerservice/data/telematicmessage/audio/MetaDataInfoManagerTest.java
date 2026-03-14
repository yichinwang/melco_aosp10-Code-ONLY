package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the MetaDataInfoManager.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MetaDataInfoManager.class, Util.class})
public class MetaDataInfoManagerTest {

    MetaDataInfoManager metaDataInfoManager;

    @Mock
    MetaDataInfoMessage metaDataInfoMessage;

    @Mock
    AbstractCommand abstractCommand;

    @Mock
    Util util;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        when(Util.getInstance().isVehicleTipo()).thenReturn(Boolean.valueOf(IpcServiceManagerConstants.VehicleModel.DUCATO));
        metaDataInfoManager = MetaDataInfoManager.getInstance();
    }

    @Test
    public void test_prepareMetaDataRequest() {
       metaDataInfoManager.prepareMetaDataRequest(metaDataInfoMessage);
    }

    @Test
    public void test_resetRequestList() {
        metaDataInfoManager.resetRequestList();
    }

    @Test
    public void test_getLastRecTrafficAnnouncement() {
        int lastRecTrafficAnnouncement = 12;
        metaDataInfoManager.setLastRecTrafficAnnouncement(lastRecTrafficAnnouncement);
        Assert.assertEquals(12, metaDataInfoManager.getLastRecTrafficAnnouncement());
    }

    @Test
    public void test_getLastRecMetadata() {
        metaDataInfoManager.setLastRecMetadata(metaDataInfoMessage);
        Assert.assertNotNull(metaDataInfoManager.getLastRecMetadata());
    }

    @Test
    public void test_getProcessingMetaData() {
        metaDataInfoManager.setProcessingMetaData(abstractCommand);
        Assert.assertNotNull(metaDataInfoManager.getProcessingMetaData());
    }

}
