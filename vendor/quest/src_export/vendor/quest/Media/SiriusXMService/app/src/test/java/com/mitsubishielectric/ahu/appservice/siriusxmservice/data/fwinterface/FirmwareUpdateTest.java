/*
 * @file      FirmwareUpdateTest.java
 * @brief     SiriusXM testing class file for FirmwareUpdate.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StatusCode;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        FirmwareUpdate.class,
        SiriusxmServiceManager.class,
        FirmwareUpdate.FirmwareUpdateRunnable.class})
@PowerMockListener(AnnotationEnabler.class)
public class FirmwareUpdateTest {
    /**
     * Variable to store the value of ServiceManager
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Variable to store the value of
     */
    @InjectMocks
    FirmwareUpdate firmwareUpdate;

    /**
     * Variable to store the value of
     */
    @Mock
    FirmwareUpdate.FirmwareUpdateRunnable firmwareUpdateRunnable;


    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

    }

    /**
     * Method to test requestSiriusUpdate
     */
    @Test
    public void testRequestSiriusUpdate() throws Exception {
        firmwareUpdate.requestSiriusUpdate("firmwareFilePath");
    }

    /**
     * Method to test unzipFirmwareFile
     */
    @Test
    public void testUnzipFirmwareFile() throws Exception,FileNotFoundException {
        Whitebox.invokeMethod(firmwareUpdateRunnable,"unzipFirmwareFile");
    }

    /**
     * Method to test findFile
     */
    @Test
    public void testfindFile() throws Exception,FileNotFoundException {
        File file = mock(File.class);
        Whitebox.invokeMethod(firmwareUpdateRunnable,"findFile","name",file);
    }

    /**
     * Method to test convertFileToEmmaObject
     */
    @Test
    public void testConvertFileToEmmaObject() throws Exception {
        InputStream fwBin = mock(InputStream.class);
        Whitebox.invokeMethod(firmwareUpdateRunnable,"convertFileToEmmaObject",fwBin);
    }

    /**
     * Method to test startFirmwareUpdate
     */
    @Test
    public void testStartFirmwareUpdate() throws Exception {
        ISMCUService smcuService = mock(ISMCUService.class);
        when(smcuService.startFirmwareUpdate()).thenReturn(mock(StatusCode.class));
        Whitebox.invokeMethod(firmwareUpdateRunnable,"startFirmwareUpdate",smcuService);
    }

}

