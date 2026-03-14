package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.audio;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the MetaDataTelematicRequest.java  .
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({MetaDataTelematicRequest.class})
public class MetaDataTelematicRequestTest {

    /**
     * Variable to store mock object of MetaDataTelematicRequestTest
     */

    MetaDataTelematicRequest.Builder builder =  MetaDataTelematicRequest.Builder.newInstance();

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        builder =  MetaDataTelematicRequest.Builder.newInstance();
    }

    @Test
    public void test_Builder() {
        builder.build();
    }

    @Test
    public void test_setCurrentTimeMin() {
        int currentTimeMin = 60;
        builder.setCurrentTimeMin(currentTimeMin);
    }

    @Test
    public void test_setCurrentTimeSec() {
        int currentTimeSec = 3600;
        builder.setCurrentTimeSec(currentTimeSec);
    }

    @Test
    public void test_setDls() {
        int dls = 120;
        builder.setDls(dls);
    }

    @Test
    public void test_setPresetNumber() {
        int presetNumber = 60;
        builder.setPresetNumber(presetNumber);
    }

    @Test
    public void test_setPreset() {
        int preset = 90;
        builder.setPreset(preset);
    }

    @Test
    public void test_setProgressBarPerc() {
        int progressBarPerc = 120;
        builder.setProgressBarPerc(progressBarPerc);
    }

    @Test
    public void test_setPty() {
        int pty = 50;
        builder.setPty(pty);
    }

    @Test
    public void test_setRadioText() {
        int radioText = 50;
        builder.setRadioText(radioText);
    }


    @Test
    public void test_setTotalDurMin() {
        int totalDurMin = 60;
        builder.setTotalDurMin(totalDurMin);
    }

    @Test
    public void test_setTotalDurSec() {
        int totalDurSec = 3600;
        builder.setTotalDurSec(totalDurSec);
    }

    @Test
    public void test_setTrafficAnnouncement() {
        int trafficAnnouncement = 100;
        builder.setTrafficAnnouncement(trafficAnnouncement);
    }

}