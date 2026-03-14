/**
 * @file      RadioFrameworkInterfaceStub.java
 * @brief     This is the stub class for Radio Tuner.
 *            This class is keeping to verify features using stub in future.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioFrameworkInterfaceStub.class,
})
@PowerMockListener(AnnotationEnabler.class)

public class RadioFrameworkInterfaceStubTest {

    /**
     * Member variable for keeping the instance of RadioFrameworkInterfaceStub.
     */
    @Mock
    RadioFrameworkInterfaceStub sRadioFrameWorkInstance;

    /**
     * Member variable for keeping the instance of IRadioFrameworkListener.
     */
    @Mock
    IRadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of ArrayList<StationInfo>.
     */
    @Mock
    ArrayList<StationInfo> mStationList;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterfaceStub.
     */
    @InjectMocks
    RadioFrameworkInterfaceStub radioFrameworkInterfaceStub;


    /**
     * @brief  This method is setUp
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test method for GetInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        RadioFrameworkInterfaceStub result = RadioFrameworkInterfaceStub.getInstance();
        Assert.assertEquals(RadioFrameworkInterfaceStub.getInstance(), result);
    }

    /**
     * @brief Stub implementation class for close.
     */
    @Test
    public void test_close() throws Exception {
        radioFrameworkInterfaceStub.close();
    }

    /**
     * @brief Test method for setBand.
     */
    @Test
    public void test_setBand() throws Exception {
        int result = radioFrameworkInterfaceStub.setBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method for tune.
     */
    @Test
    public void test_tune() throws Exception {
        int result = radioFrameworkInterfaceStub.tune(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method for tune.
     */
    @Test
    public void test_tuneValidBand() throws Exception {
        int result = radioFrameworkInterfaceStub.tune(1, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for tune.
     */
   @Test
   public void test_tuneIfBandFm() throws Exception {
       try {
           Field stepExprField = radioFrameworkInterfaceStub.getClass().getDeclaredField("mRadioBand");
           FieldSetter.setField(radioFrameworkInterfaceStub, stepExprField, 1);
       } catch (Exception e) {
           TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
       }
       int result = radioFrameworkInterfaceStub.tune(0, 0);
       Assert.assertEquals(0, result);
   }

    /**
     * @brief Test method  for tune.
     */
    @Test
    public void test_tuneIfBandNull() throws Exception {
        int result = radioFrameworkInterfaceStub.tune((StationIdInfo) null, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for tune.
     */
    @Test
    public void test_tuneWithServiceIdMuteType() throws Exception {
        int result = radioFrameworkInterfaceStub.tune(0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for tune.
     */
    @Test
    public void test_tuneWithSelector() throws Exception {
        int result = radioFrameworkInterfaceStub.tune(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for seek.
     */
    @Test
    public void test_seek() throws Exception {
        int result = radioFrameworkInterfaceStub.seek(0, true, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for scan.
     */
    @Test
    public void test_scan() throws Exception {
        int result = radioFrameworkInterfaceStub.scan(0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for step.
     */
    @Test
    public void test_step() throws Exception {
        int result = radioFrameworkInterfaceStub.step(0, true, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for cancelSeek.
     */
    @Test
    public void test_cancelSeek() throws Exception {
        int result = radioFrameworkInterfaceStub.cancelSeek(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for cancelScan.
     */
    @Test
    public void test_cancelScan() throws Exception {
        int result = radioFrameworkInterfaceStub.cancelScan(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for  GetStationList.
     */
    @Test
    public void test_getStationList() throws Exception {
        ArrayList<StationInfo> mStationList = new ArrayList<>();
        StationInfo mStationInfo = new StationInfo();
        mStationList.add(mStationInfo);
        try {
            Field stepExprField = radioFrameworkInterfaceStub.getClass().getDeclaredField("mStationList");
            FieldSetter.setField(radioFrameworkInterfaceStub, stepExprField, mStationList);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        List result = radioFrameworkInterfaceStub.getStationList(0, 0, 0, false);
        Assert.assertEquals(new ArrayList(), result);
    }

    /**
     * @brief Test method  for getStationList
     */
    @Test
    public void test_getStationListElsePart() throws Exception {
        List result = radioFrameworkInterfaceStub.getStationList(1, 0, 0, false);
        Assert.assertEquals(new ArrayList(), result);
    }

    /**
     * @brief Test method  for startDiagEngineeringMode.
     */
    @Test
    public void test_startDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterfaceStub.startDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for endDiagEngineeringMode.
     */
    @Test
    public void test_endDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterfaceStub.endDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestGetCurrentStation.
     */
    @Test
    public void test_requestGetCurrentStation() throws Exception {
        StationInfoForDiag result = radioFrameworkInterfaceStub.requestGetCurrentStation();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method class for requestGetSignalQualityAm.
     */
    @Test
    public void test_requestGetSignalQualityAm() throws Exception {
        List<DiagAmSignalQuality> result = radioFrameworkInterfaceStub.requestGetSignalQualityAm();
    }

    /**
     * @brief Test method  for requestGetAntennaStatus.
     */
    @Test
    public void test_requestGetAntennaStatus() throws Exception {
        List<DiagAntennaStatus> result = radioFrameworkInterfaceStub.requestGetAntennaStatus();
    }

    /**
     * @brief Test method  for requestGetSignalQualityFm.
     */
    @Test
    public void test_requestGetSignalQualityFm() throws Exception {
        List<DiagFmSignalQuality> result = radioFrameworkInterfaceStub.requestGetSignalQualityFm();
        Assert.assertEquals(new ArrayList<DiagFmSignalQuality>(), result);
    }

    /**
     * @brief Test method  for getAf.
     */
    @Test
    public void test_getAf() throws Exception {
        int result = radioFrameworkInterfaceStub.getAf();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for Radio Framework.
     */
    @Test
    public void test_requestGetRadioHistoricalData() throws Exception {
        List<DiagHistoricalData> result = radioFrameworkInterfaceStub.requestGetRadioHistoricalData();
        Assert.assertEquals(new ArrayList<DiagHistoricalData>(), result);
    }

    /**
     * @brief Test method  for requestTuneFrequency.
     */
    @Test
    public void test_requestTuneFrequency() throws Exception {
        int result = radioFrameworkInterfaceStub.requestTuneFrequency(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestStep.
     */
    @Test
    public void test_requestStep() throws Exception {
        int result = radioFrameworkInterfaceStub.requestStep(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestSeek.
     */
    @Test
    public void test_requestSeek() throws Exception {
        int result = radioFrameworkInterfaceStub.requestSeek(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestCancelSeek.
     */
    @Test
    public void test_requestCancelSeek() throws Exception {
        int result = radioFrameworkInterfaceStub.requestCancelSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestStopSeek.
     */
    @Test
    public void test_requestStopSeek() throws Exception {
        int result = radioFrameworkInterfaceStub.requestStopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestChangeBand.
     */
    @Test
    public void test_requestChangeBand() throws Exception {
        int result = radioFrameworkInterfaceStub.requestChangeBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestWriteDevice
     */
    @Test
    public void test_requestWriteDevice() throws Exception {
        int result = radioFrameworkInterfaceStub.requestWriteDevice(0, "writeData");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief  Test method  for requestReadDevice
     */
    @Test
    public void test_requestReadDevice() throws Exception {
        DeviceReadData result = radioFrameworkInterfaceStub.requestReadDevice(0, "readAddress");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method  for setServiceFollowing.
     */
    @Test
    public void test_setServiceFollowing() throws Exception {
        int result = radioFrameworkInterfaceStub.setServiceFollowing(0);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Test method  for setAnnouncementType.
     */
    @Test
    public void test_setAnnouncementType() throws Exception {
        List<AnnouncementSettingInfo> types = new ArrayList<>();
        int result = radioFrameworkInterfaceStub.setAnnouncementType(types);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for setPhaseDiversity.
     */
    @Test
    public void test_setPhaseDiversity() throws Exception {
        int result = radioFrameworkInterfaceStub.setPhaseDiversity(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for getServiceFollowing.
     */
    @Test
    public void test_getServiceFollowing() throws Exception {
        int result = radioFrameworkInterfaceStub.getServiceFollowing();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for setAf.
     */
    @Test
    public void test_setAf() throws Exception {
        int result = radioFrameworkInterfaceStub.setAf(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method  for requestGetSignalQualityDab.
     */
    @Test
    public void test_requestGetSignalQualityDab() throws Exception {
        List<DiagDabSignalQuality> result = radioFrameworkInterfaceStub.requestGetSignalQualityDab();
        Assert.assertEquals(new ArrayList<DiagDabSignalQuality>(), result);
    }


    /**
     * @brief Test method  for  getAnnouncementType.
     */
    @Test
    public void test_getAnnouncementType() throws Exception {
        List<AnnouncementSettingInfo> result = radioFrameworkInterfaceStub.getAnnouncementType();
        Assert.assertEquals(new ArrayList<AnnouncementSettingInfo>(), result);
    }

    /**
     * @brief Test method  for  getTunerUseState.
     */
    @Test
    public void test_getTunerUseState() throws Exception {
        List<RadioManager.TunerUseStatus> result = radioFrameworkInterfaceStub.getTunerUseState();
        Assert.assertEquals(new ArrayList<RadioManager.TunerUseStatus>(), result);
    }

    /**
     * @brief Test method  for  getCurrentStationEpgList.
     */
    @Test
    public void test_getCurrentStationEpgList() throws Exception {
        List<EpgInfo> result = radioFrameworkInterfaceStub.getCurrentStationEpgList();
        Assert.assertEquals(new ArrayList<EpgInfo>(), result);
    }

    /**
     * @brief Test method  for  getVendorStatus.
     */
    @Test
    public void test_getVendorStatus() throws Exception {
        List<String> result = radioFrameworkInterfaceStub.getVendorStatus(1);
        Assert.assertEquals(new ArrayList<String>(), result);
    }

    /**
     * @brief Test method  for cancelCurrentAnnouncement.
     */
    @Test
    public void test_cancelCurrentAnnouncement() throws Exception {
        radioFrameworkInterfaceStub.cancelCurrentAnnouncement();
    }

    /**
     * @brief Test method  for disableAnnouncement.
     */
    @Test
    public void test_cancelAnnouncement() throws Exception {
        radioFrameworkInterfaceStub.cancelAnnouncement((StationIdInfo) null,  1);
    }

    /**
     * @brief Test method  for cancelAnnouncement.
     */
    @Test
    public void test_disableAnnouncement() throws Exception {
        radioFrameworkInterfaceStub.disableAnnouncement(  1);
    }

    /**
     * @brief Test method  for tuneAnnouncement.
     */
    @Test
    public void test_tuneAnnouncement() throws Exception {
        radioFrameworkInterfaceStub.tuneAnnouncement((StationIdInfo) null, 1);
    }
}

