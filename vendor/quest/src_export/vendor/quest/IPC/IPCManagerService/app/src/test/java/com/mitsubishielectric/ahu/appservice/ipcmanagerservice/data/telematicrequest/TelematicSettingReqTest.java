package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @breif junit test class for the TelematicSettingReq.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicSettingReq.class})
public class TelematicSettingReqTest {

    TelematicSettingReq telematicSettingReq;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        telematicSettingReq =
                new TelematicSettingReq();
    }
    /**
     * Test class for getAmbientLightingLevel()
     */
    @Test
    public void test_getAmbientLightingLevel() {
       telematicSettingReq.getAmbientLightingLevel();
    }

    /**
     * Test class for setAmbientLightingLevel()
     */
    @Test
    public  void test_setAmbientLightingLevel(){
        byte data = 0;
        telematicSettingReq.setAmbientLightingLevel(data);

    }

    /**
     * Test class for getAutoHighBeamEnable()
     */
    @Test
    public void test_getAutoHighBeamEnable() {
        telematicSettingReq.getAutoHighBeamEnable();
    }

    /**
     * Test class for setAmbientLightingLevel()
     */
    @Test
    public  void test_setAutoHighBeamEnable(){
        byte data = 0;
        telematicSettingReq.setAutoHighBeamEnable(data);

    }

    /**
     * Test class for getBsdEnable()
     */
    @Test
    public void test_getBsdEnable() {
        telematicSettingReq.getBsdEnable();
    }

    /**
     * Test class for setBsdEnable()
     */
    @Test
    public  void test_setBsdEnable(){
        byte data = 0;
        telematicSettingReq.setBsdEnable(data);

    }

    /**
     * Test class for getConsumptionUnit()
     */
    @Test
    public void test_getConsumptionUnit() {
        telematicSettingReq.getConsumptionUnit();
    }

    /**
     * Test class for setConsumptionUnit()
     */
    @Test
    public  void test_setConsumptionUnit(){
        byte data = 0;
        telematicSettingReq.setConsumptionUnit(data);

    }

    /**
     * Test class for getCorneringEnable()
     */
    @Test
    public void test_getCorneringEnable() {
        telematicSettingReq.getCorneringEnable();
    }

    /**
     * Test class for setCorneringEnable()
     */
    @Test
    public  void test_setCorneringEnable(){
        byte data = 0;
        telematicSettingReq.setCorneringEnable(data);

    }

    /**
     * Test class for getDistanceUnit()
     */
    @Test
    public void test_getDistanceUnit() {
        telematicSettingReq.getDistanceUnit();
    }

    /**
     * Test class for setDistanceUnit()
     */
    @Test
    public  void test_setDistanceUnit(){
        byte data = 0;
        telematicSettingReq.setDistanceUnit(data);

    }

    /**
     * Test class for getDrlEnable()
     */
    @Test
    public void test_getDrlEnable() {
        telematicSettingReq.getDrlEnable();
    }

    /**
     * Test class for setDrlEnable()
     */
    @Test
    public  void test_setDrlEnable(){
        byte data = 0;
        telematicSettingReq.setDrlEnable(data);

    }

    /**
     * Test class for getExternalLightSensorLevel()
     */
    @Test
    public void test_getExternalLightSensorLevel() {
        telematicSettingReq.getExternalLightSensorLevel();
    }

    /**
     * Test class for setExternalLightSensorLevel()
     */
    @Test
    public  void test_setExternalLightSensorLevel(){
        byte data = 0;
        telematicSettingReq.setExternalLightSensorLevel(data);

    }

    /**
     * Test class for getGreetingLightsEnable()
     */
    @Test
    public void test_getGreetingLightsEnable() {
        telematicSettingReq.getGreetingLightsEnable();
    }

    /**
     * Test class for setGreetingLightsEnable()
     */
    @Test
    public  void test_setGreetingLightsEnable(){
        byte data = 0;
        telematicSettingReq.setGreetingLightsEnable(data);

    }

    /**
     * Test class for getPassiveEntry()
     */
    @Test
    public void test_getPassiveEntry() {
        telematicSettingReq.getPassiveEntry();
    }

    /**
     * Test class for setPassiveEntry()
     */
    @Test
    public  void test_setPassiveEntry(){
        byte data = 0;
        telematicSettingReq.setPassiveEntry(data);

    }

    /**
     * Test class for getRainSensorLevel()
     */
    @Test
    public void test_getRainSensorLevel() {
        telematicSettingReq.getRainSensorLevel();
    }

    /**
     * Test class for setPassiveEntry()
     */
    @Test
    public  void test_setRainSensorLevel(){
        byte data = 0;
        telematicSettingReq.setRainSensorLevel(data);

    }

    /**
     * Test class for getRemoteDoorUnlock()
     */
    @Test
    public void test_getRemoteDoorUnlock() {
        telematicSettingReq.getRemoteDoorUnlock();
    }

    /**
     * Test class for setRemoteDoorUnlock()
     */
    @Test
    public  void test_setRemoteDoorUnlock(){
        byte data = 0;
        telematicSettingReq.setRemoteDoorUnlock(data);

    }

    /**
     * Test class for getResetTripA()
     */
    @Test
    public void test_getResetTripA() {
        telematicSettingReq.getResetTripA();
    }

    /**
     * Test class for setResetTripA()
     */
    @Test
    public  void test_setResetTripA(){
        byte data = 0;
        telematicSettingReq.setResetTripA(data);

    }

    /**
     * Test class for getResetTripB()
     */
    @Test
    public void test_getResetTripB() {
        telematicSettingReq.getResetTripB();
    }

    /**
     * Test class for setResetTripB()
     */
    @Test
    public  void test_setResetTripB(){
        byte data = 0;
        telematicSettingReq.setResetTripB(data);

    }

    /**
     * Test class for getSdw()
     */
    @Test
    public void test_getSdw() {
        telematicSettingReq.getSdw();
    }

    /**
     * Test class for setSdw()
     */
    @Test
    public  void test_setSdw(){
        byte data = 0;
        telematicSettingReq.setSdw(data);

    }

    /**
     * Test class for getSdwChimeVolume()
     */
    @Test
    public void test_getSdwChimeVolume() {
        telematicSettingReq.getSdwChimeVolume();
    }

    /**
     * Test class for setSdwChimeVolume()
     */
    @Test
    public  void test_setSdwChimeVolume(){
        byte data = 0;
        telematicSettingReq.setSdwChimeVolume(data);

    }

    /**
     * Test class for getSoundHornLock()
     */
    @Test
    public void test_getSoundHornLock() {
        telematicSettingReq.getSoundHornLock();
    }

    /**
     * Test class for setSoundHornLock()
     */
    @Test
    public  void test_setSoundHornLock(){
        byte data = 0;
        telematicSettingReq.setSoundHornLock(data);

    }

    /**
     * Test class for getSoundHornRemoteStart()
     */
    @Test
    public void test_getSoundHornRemoteStart() {
        byte data = 0;
        telematicSettingReq.setSoundHornRemoteStart(data);
        Assert.assertEquals(0,telematicSettingReq.getSoundHornRemoteStart());
    }

    /**
     * Test class for getSpeedLockDoorEnable() and setSpeedLockDoorEnable
     */
    @Test
    public void test_getSpeedLockDoorEnable() {
        byte data = 0;
        telematicSettingReq.setSpeedLockDoorEnable(data);
        Assert.assertEquals(0,telematicSettingReq.getSpeedLockDoorEnable());
    }

    /**
     * Test class for getTemperatureUnit() and setTemperatureUnit()
     */
    @Test
    public void test_getTemperatureUnit() {
        byte data = 0;
        telematicSettingReq.setTemperatureUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getTemperatureUnit());
    }

    /**
     * Test class for getLanguage() and setLanguage()
     */
    @Test
    public void test_getLanguage() {
        byte data = 0;
        telematicSettingReq.setLanguage(data);
        Assert.assertEquals(0,telematicSettingReq.getLanguage());
    }

    /**
     * Test class for getAutoUnlockDoorExit() and setAutoUnlockDoorExit()
     */
    @Test
    public void test_getAutoUnlockDoorExit() {
        byte data = 0;
        telematicSettingReq.setAutoUnlockDoorExit(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoUnlockDoorExit());
    }

    /**
     * Test class for getFlashLightWLock() and setFlashLightWLock()
     */
    @Test
    public void test_getFlashLightWLock() {
        byte data = 0;
        telematicSettingReq.setFlashLightWLock(data);
        Assert.assertEquals(0,telematicSettingReq.getFlashLightWLock());
    }

    /**
     * Test class for getHeadlightsOffDelay() and setHeadlightsOffDelay()
     */
    @Test
    public void test_getHeadlightsOffDelay() {
        byte data = 0;
        telematicSettingReq.setHeadlightsOffDelay(data);
        Assert.assertEquals(0,telematicSettingReq.getHeadlightsOffDelay());
    }

    /**
     * Test class for getLdwIntensity() and setLdwIntensity()
     */
    @Test
    public void test_getLdwIntensity() {
        byte data = 0;
        telematicSettingReq.setLdwIntensity(data);
        Assert.assertEquals(0,telematicSettingReq.getLdwIntensity());
    }

    /**
     * Test class for getLdwSensibility() and setLdwSensibility()
     */
    @Test
    public void test_getLdwSensibility() {
        byte data = 0;
        telematicSettingReq.setLdwSensibility(data);
        Assert.assertEquals(0,telematicSettingReq.getLdwSensibility());
    }

    /**
     * Test class for getTyrePressureUnit() and setTyrePressureUnit()
     */
    @Test
    public void test_getTyrePressureUnit() {
        byte data = 0;
        telematicSettingReq.setTyrePressureUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getTyrePressureUnit());
    }

    /**
     * Test class for getHourMode() and setHourMode()
     */
    @Test
    public void test_getHourMode() {
        byte data = 0;
        telematicSettingReq.setHourMode(data);
        Assert.assertEquals(0,telematicSettingReq.getHourMode());
    }

    /**
     * Test class for getPamAlertMode() and setPamAlertMode()
     */
    @Test
    public void test_getPamAlertMode() {
        byte data = 0;
        telematicSettingReq.setPamAlertMode(data);
        Assert.assertEquals(0,telematicSettingReq.getPamAlertMode());
    }

    /**
     * Test class for getPamChimeVolumeFront() and setPamChimeVolumeFront()
     */
    @Test
    public void test_getPamChimeVolumeFront() {
        byte data = 0;
        telematicSettingReq.setPamChimeVolumeFront(data);
        Assert.assertEquals(0,telematicSettingReq.getPamChimeVolumeFront());
    }

    /**
     * Test class for getPamChimeVolumeRear() and setPamChimeVolumeRear()
     */
    @Test
    public void test_getPamChimeVolumeRear() {
        byte data = 0;
        telematicSettingReq.setPamChimeVolumeRear(data);
        Assert.assertEquals(0,telematicSettingReq.getPamChimeVolumeRear());
    }

    /**
     * Test class for getCameraDynamicGrid() and setCameraDynamicGrid()
     */
    @Test
    public void test_getCameraDynamicGrid() {
        byte data = 0;
        telematicSettingReq.setDynamicGrid(data);
        Assert.assertEquals(0,telematicSettingReq.getCameraDynamicGrid());
    }

    /**
     * Test class for getActLaneMgt() and setActLaneMgt()
     */
    @Test
    public void test_getActLaneMgt() {
        byte data = 0;
        telematicSettingReq.setActLaneMgt(data);
        Assert.assertEquals(0,telematicSettingReq.getActLaneMgt());
    }

    /**
     * Test class for getActLaneMgtStrength() and setActLaneMgtStrength()
     */
    @Test
    public void test_getActLaneMgtStrength() {
        byte data = 0;
        telematicSettingReq.setActLaneMgtStrength(data);
        Assert.assertEquals(0,telematicSettingReq.getActLaneMgtStrength());
    }

    /**
     * Test class for getAutoFoldMirr() and setAutoFoldMirr()
     */
    @Test
    public void test_getAutoFoldMirr() {
        byte data = 0;
        telematicSettingReq.setAutoFoldMirr(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoFoldMirr());
    }

    /**
     * Test class for getAutoShowOffRoad() and setAutoShowOffRoad()
     */
    @Test
    public void test_getAutoShowOffRoad() {
        byte data = 0;
        telematicSettingReq.setAutoShowOffRoad(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoShowOffRoad());
    }

    /**
     * Test class for getBackupCamDelay() and getBackupCamDelay()
     */
    @Test
    public void test_getBackupCamDelay() {
        byte data = 0;
        telematicSettingReq.setBackupCamDelay(data);
        Assert.assertEquals(0,telematicSettingReq.getBackupCamDelay());
    }

    /**
     * Test class for getCallAction() and setCallAction()
     */
    @Test
    public void test_getCallAction() {
        byte data = 0;
        telematicSettingReq.setCallAction(data);
        Assert.assertEquals(0,telematicSettingReq.getCallAction());
    }

    /**
     * Test class for getCallRequest() and setCallRequest()
     */
    @Test
    public void test_getCallRequest() {
        byte data = 0;
        telematicSettingReq.setCallRequest(data);
        Assert.assertEquals(0,telematicSettingReq.getCallRequest());
    }

    /**
     * Test class for getClearPersonalData() and setClearPersonalData()
     */
    @Test
    public void test_getClearPersonalData() {
        byte data = 0;
        telematicSettingReq.setClearPersonalData(data);
        Assert.assertEquals(0,telematicSettingReq.getClearPersonalData());
    }

    /**
     * Test class for getDrowsyDriverAlert() and setDrowsyDriverAlert()
     */
    @Test
    public void test_getDrowsyDriverAlert() {
        byte data = 0;
        telematicSettingReq.setDrowsyDriverAlert(data);
        Assert.assertEquals(0,telematicSettingReq.getDrowsyDriverAlert());
    }
    /**
     * Test class for getEasyExitD() and setEasyExitD()
     */
    @Test
    public void test_getEasyExitD() {
        byte data = 0;
        telematicSettingReq.setEasyExitD(data);
        Assert.assertEquals(0,telematicSettingReq.getEasyExitD());
    }

    /**
     * Test class for getEngOffPwrDelay() and setEngOffPwrDelay()
     */
    @Test
    public void test_getEngOffPwrDelay() {
        byte data = 0;
        telematicSettingReq.setEngOffPwrDelay(data);
        Assert.assertEquals(0,telematicSettingReq.getEngOffPwrDelay());
    }

    /**
     * Test class for getFlHsTlm() and setFlHsTlm()
     */
    @Test
    public void test_getFlHsTlm() {
        byte data = 0;
        telematicSettingReq.setFlHsTlm(data);
        Assert.assertEquals(0,telematicSettingReq.getFlHsTlm());
    }

    /**
     * Test class for getFlVsTlm() and setFlVsTlm()
     */
    @Test
    public void test_getFlVsTlm() {
        byte data = 0;
        telematicSettingReq.setFlVsTlm(data);
        Assert.assertEquals(0,telematicSettingReq.getFlVsTlm());
    }

    /**
     * Test class for getFrHsTlm() and setFrHsTlm()
     */
    @Test
    public void test_getFrHsTlm() {
        byte data = 0;
        telematicSettingReq.setFrHsTlm(data);
        Assert.assertEquals(0,telematicSettingReq.getFrHsTlm());
    }

    /**
     * Test class for getFrVsTlm() and setFrVsTlm()
     */
    @Test
    public void test_getFrVsTlm() {
        byte data = 0;
        telematicSettingReq.setFrVsTlm(data);
        Assert.assertEquals(0,telematicSettingReq.getFrVsTlm());
    }

    /**
     * Test class for getFwrdCamGuidelines() and getFwrdCamGuidelines()
     */
    @Test
    public void test_getFwrdCamGuidelines() {
        byte data = 0;
        telematicSettingReq.setFwrdCamGuidelines(data);
        Assert.assertEquals(0,telematicSettingReq.getFwrdCamGuidelines());
    }

    /**
     * Test class for getHandsfreeLiftgate() and setHandsfreeLiftgate()
     */
    @Test
    public void test_getHandsfreeLiftgate() {
        byte data = 0;
        telematicSettingReq.setHandsfreeLiftgate(data);
        Assert.assertEquals(0,telematicSettingReq.getHandsfreeLiftgate());
    }

    /**
     * Test class for getHeadlightDip() and setHeadlightDip()
     */
    @Test
    public void test_getHeadlightDip() {
        byte data = 0;
        telematicSettingReq.setHeadlightDip(data);
        Assert.assertEquals(0,telematicSettingReq.getHeadlightDip());
    }

    /**
     * Test class for getHeadLightWipers() and setHeadLightWipers()
     */
    @Test
    public void test_getHeadLightWipers() {
        byte data = 0;
        telematicSettingReq.setHeadLightWipers(data);
        Assert.assertEquals(0,telematicSettingReq.getHeadLightWipers());
    }

    /**
     * Test class for getHillStartAssist() and setHillStartAssist()
     */
    @Test
    public void test_getHillStartAssist() {
        byte data = 0;
        telematicSettingReq.setHillStartAssist(data);
        Assert.assertEquals(0,telematicSettingReq.getHillStartAssist());
    }

    /**
     * Test class for getHpUnit() and setHpUnit()
     */
    @Test
    public void test_getHpUnit() {
        byte data = 0;
        telematicSettingReq.setHpUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getHpUnit());
    }

    /**
     * Test class for getHswTlm() and setHswTlm()
     */
    @Test
    public void test_getHswTlm() {
        byte data = 0;
        telematicSettingReq.setHswTlm(data);
        Assert.assertEquals(0,telematicSettingReq.getHswTlm());
    }

    /**
     * Test class for getIlluminatedApproach() and setIlluminatedApproach()
     */
    @Test
    public void test_getIlluminatedApproach() {
        byte data = 0;
        telematicSettingReq.setIlluminatedApproach(data);
        Assert.assertEquals(0,telematicSettingReq.getIlluminatedApproach());
    }

    /**
     * Test class for getIntAccentLight() and setIntAccentLight()
     */
    @Test
    public void test_getIntAccentLight() {
        byte data = 0;
        telematicSettingReq.setIntAccentLight(data);
        Assert.assertEquals(0,telematicSettingReq.getIntAccentLight());
    }

    /**
     * Test class for getMotorizedBelt() and setMotorizedBelt()
     */
    @Test
    public void test_getMotorizedBelt() {
        byte data = 0;
        telematicSettingReq.setMotorizedBelt(data);
        Assert.assertEquals(0,telematicSettingReq.getMotorizedBelt());
    }

    /**
     * Test class for getNavigationRepetition() and setNavigationRepetition()
     */
    @Test
    public void test_getNavigationRepetition() {
        byte data = 0;
        telematicSettingReq.setNavigationRepetition(data);
        Assert.assertEquals(0,telematicSettingReq.getNavigationRepetition());
    }

    /**
     * Test class for getNewSpdZoneInd() and getNewSpdZoneInd()
     */
    @Test
    public void test_getNewSpdZoneInd() {
        byte data = 0;
        telematicSettingReq.setNewSpdZoneInd(data);
        Assert.assertEquals(0,telematicSettingReq.getNewSpdZoneInd());
    }

    /**
     * Test class for getNightVision() and setNightVision()
     */
    @Test
    public void test_getNightVision() {
        byte data = 0;
        telematicSettingReq.setNightVision(data);
        Assert.assertEquals(0,telematicSettingReq.getNightVision());
    }

    /**
     * Test class for getPaddleShifter() and setPaddleShifter()
     */
    @Test
    public void test_getPaddleShifter() {
        byte data = 0;
        telematicSettingReq.setPaddleShifter(data);
        Assert.assertEquals(0,telematicSettingReq.getPaddleShifter());
    }

    /**
     * Test class for getPedEmBrkWarnAct() and setPedEmBrkWarnAct()
     */
    @Test
    public void test_getPedEmBrkWarnAct() {
        byte data = 0;
        telematicSettingReq.setPedEmBrkWarnAct(data);
        Assert.assertEquals(0,telematicSettingReq.getPedEmBrkWarnAct());
    }

    /**
     * Test class for getPhoneRepetition() and setPhoneRepetition()
     */
    @Test
    public void test_getPhoneRepetition() {
        byte data = 0;
        telematicSettingReq.setPhoneRepetition(data);
        Assert.assertEquals(0,telematicSettingReq.getPhoneRepetition());
    }

    /**
     * Test class for getPlgAlert() and setPlgAlert()
     */
    @Test
    public void test_getPlgAlert() {
        byte data = 0;
        telematicSettingReq.setPlgAlert(data);
        Assert.assertEquals(0,telematicSettingReq.getPlgAlert());
    }

    /**
     * Test class for getPrivacyMode() and setPrivacyMode()
     */
    @Test
    public void test_getPrivacyMode() {
        byte data = 0;
        telematicSettingReq.setPrivacyMode(data);
        Assert.assertEquals(0,telematicSettingReq.getPrivacyMode());
    }

    /**
     * Test class for getProximityWu() and setProximityWu()
     */
    @Test
    public void test_getProximityWu() {
        byte data = 0;
        telematicSettingReq.setProximityWu(data);
        Assert.assertEquals(0,telematicSettingReq.getProximityWu());
    }

    /**
     * Test class for getRdyToDrive() and setRdyToDrive()
     */
    @Test
    public void test_getRdyToDrive() {
        byte data = 0;
        telematicSettingReq.setRdyToDrive(data);
        Assert.assertEquals(0,telematicSettingReq.getRdyToDrive());
    }

    /**
     * Test class for getRearBrkAsst() and getRearBrkAsst()
     */
    @Test
    public void test_getRearBrkAsst() {
        byte data = 0;
        telematicSettingReq.setRearBrkAsst(data);
        Assert.assertEquals(0,telematicSettingReq.getRearBrkAsst());
    }

    /**
     * Test class for getRemStNrmlStEnbl() and setRemStNrmlStEnbl()
     */
    @Test
    public void test_getRemStNrmlStEnbl() {
        byte data = 0;
        telematicSettingReq.setRemStNrmlStEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getRemStNrmlStEnbl());
    }

    /**
     * Test class for getRestoreApp() and setRestoreApp()
     */
    @Test
    public void test_getRestoreApp() {
        byte data = 0;
        telematicSettingReq.setRestoreApp(data);
        Assert.assertEquals(0,telematicSettingReq.getRestoreApp());
    }

    /**
     * Test class for getRestoreDefaultSetting() and setRestoreDefaultSetting()
     */
    @Test
    public void test_getRestoreDefaultSetting() {
        byte data = 0;
        telematicSettingReq.setRestoreDefaultSetting(data);
        Assert.assertEquals(0,telematicSettingReq.getRestoreDefaultSetting());
    }

    /**
     * Test class for getRkeMemoryLinkEnable() and setRkeMemoryLinkEnable()
     */
    @Test
    public void test_getRkeMemoryLinkEnable() {
        byte data = 0;
        telematicSettingReq.setRkeMemoryLinkEnable(data);
        Assert.assertEquals(0,telematicSettingReq.getRkeMemoryLinkEnable());
    }

    /**
     * Test class for getSpeedUnit() and setSpeedUnit()
     */
    @Test
    public void test_getSpeedUnit() {
        byte data = 0;
        telematicSettingReq.setSpeedUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getSpeedUnit());
    }

    /**
     * Test class for getSteerDirectLghts() and setSteerDirectLghts()
     */
    @Test
    public void test_getSteerDirectLghts() {
        byte data = 0;
        telematicSettingReq.setSteerDirectLghts(data);
        Assert.assertEquals(0,telematicSettingReq.getSteerDirectLghts());
    }

    /**
     * Test class for getSteerFeel() and setSteerFeel()
     */
    @Test
    public void test_getSteerFeel() {
        byte data = 0;
        telematicSettingReq.setSteerFeel(data);
        Assert.assertEquals(0,telematicSettingReq.getSteerFeel());
    }

    /**
     * Test class for getSuspAutoEntExt() and setSuspAutoEntExt()
     */
    @Test
    public void test_getSuspAutoEntExt() {
        byte data = 0;
        telematicSettingReq.setSuspAutoEntExt(data);
        Assert.assertEquals(0,telematicSettingReq.getSuspAutoEntExt());
    }

    /**
     * Test class for getSuspAuxMode() and setSuspAuxMode()
     */
    @Test
    public void test_getSuspAuxMode() {
        byte data = 0;
        telematicSettingReq.setSuspAuxMode(data);
        Assert.assertEquals(0,telematicSettingReq.getSuspAuxMode());
    }

    /**
     * Test class for getSuspDispMessage() and setSuspDispMessage()
     */
    @Test
    public void test_getSuspDispMessage() {
        byte data = 0;
        telematicSettingReq.setSuspDispMessage(data);
        Assert.assertEquals(0,telematicSettingReq.getSuspDispMessage());
    }

    /**
     * Test class for getSuspTireJack() and setSuspTireJack()
     */
    @Test
    public void test_getSuspTireJack() {
        byte data = 0;
        telematicSettingReq.setSuspTireJack(data);
        Assert.assertEquals(0,telematicSettingReq.getSuspTireJack());
    }

    /**
     * Test class for getSvcDelay() and setSvcDelay()
     */
    @Test
    public void test_getSvcDelay() {
        byte data = 0;
        telematicSettingReq.setSvcDelay(data);
        Assert.assertEquals(0,telematicSettingReq.getSvcDelay());
    }

    /**
     * Test class for getSvcGuidelines() and setSvcGuidelines()
     */
    @Test
    public void test_getSvcGuidelines() {
        byte data = 0;
        telematicSettingReq.setSvcGuidelines(data);
        Assert.assertEquals(0,telematicSettingReq.getSvcGuidelines());
    }

    /**
     * Test class for getTheftAlarmNotification() and setTheftAlarmNotification()
     */
    @Test
    public void test_getTheftAlarmNotification() {
        byte data = 0;
        telematicSettingReq.setTheftAlarmNotification(data);
        Assert.assertEquals(0,telematicSettingReq.getTheftAlarmNotification());
    }

    /**
     * Test class for getThirdRowPwRlkt() and setThirdRowPwRlkt()
     */
    @Test
    public void test_getThirdRowPwRlkt() {
        byte data = 0;
        telematicSettingReq.setThirdRowPwRlkt(data);
        Assert.assertEquals(0,telematicSettingReq.getThirdRowPwRlkt());
    }

    /**
     * Test class for getTiltMirrRev() and setTiltMirrRev()
     */
    @Test
    public void test_getTiltMirrRev() {
        byte data = 0;
        telematicSettingReq.setTiltMirrRev(data);
        Assert.assertEquals(0,telematicSettingReq.getTiltMirrRev());
    }

    /**
     * Test class for getTorqueUnit() and setTorqueUnit()
     */
    @Test
    public void test_getTorqueUnit() {
        byte data = 0;
        telematicSettingReq.setTorqueUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getTorqueUnit());
    }

    /**
     * Test class for getTrafficSignInfo() and setTrafficSignInfo()
     */
    @Test
    public void test_getTrafficSignInfo() {
        byte data = 0;
        telematicSettingReq.setTrafficSignInfo(data);
        Assert.assertEquals(0,telematicSettingReq.getTrafficSignInfo());
    }

    /**
     * Test class for getTrafficSignWarn() and setTrafficSignWarn()
     */
    @Test
    public void test_getTrafficSignWarn() {
        byte data = 0;
        telematicSettingReq.setTrafficSignWarn(data);
        Assert.assertEquals(0,telematicSettingReq.getTrafficSignWarn());
    }

    /**
     * Test class for getTrailName() and setTrailName()
     */
    @Test
    public void test_getTrailName() {
        byte data = 0;
        telematicSettingReq.setTrailName(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailName());
    }

    /**
     * Test class for getVirtualWall() and setVirtualWall()
     */
    @Test
    public void test_getVirtualWall() {
        byte data = 0;
        telematicSettingReq.setVirtualWall(data);
        Assert.assertEquals(0,telematicSettingReq.getVirtualWall());
    }

    /**
     * Test class for getWiFi() and setWiFi()
     */
    @Test
    public void test_getWiFi() {
        byte data = 0;
        telematicSettingReq.setWiFi(data);
        Assert.assertEquals(0,telematicSettingReq.getWiFi());
    }

    /**
     * Test class for getWindowsWithFob() and setWindowsWithFob()
     */
    @Test
    public void test_getWindowsWithFob() {
        byte data = 0;
        telematicSettingReq.setWindowsWithFob(data);
        Assert.assertEquals(0,telematicSettingReq.getWindowsWithFob());
    }

    /**
     * Test class for getEcMirrorStatus() and setEcMirrorStatus()
     */
    @Test
    public void test_getEcMirrorStatus() {
        byte data = 0;
        telematicSettingReq.setEcMirrorStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getEcMirrorStatus());
    }

    /**
     * Test class for getHwaWhlVib() and setHwaWhlVib()
     */
    @Test
    public void test_getHwaWhlVib() {
        byte data = 0;
        telematicSettingReq.setHwaWhlVib(data);
        Assert.assertEquals(0,telematicSettingReq.getHwaWhlVib());
    }

    /**
     * Test class for getEpbMaintenanceMode() and setEpbMaintenanceMode()
     */
    @Test
    public void test_getEpbMaintenanceMode() {
        byte data = 0;
        telematicSettingReq.setEpbMaintenanceMode(data);
        Assert.assertEquals(0,telematicSettingReq.getEpbMaintenanceMode());
    }


    /**
     * Test class for getTireFillAlert() and getTireFillAlert()
     */
    @Test
    public void test_getTireFillAlert() {
        byte data = 0;
        telematicSettingReq.setTireFillAlert(data);
        Assert.assertEquals(0,telematicSettingReq.getTireFillAlert());
    }

    /**
     * Test class for getGreetingLightLevel() and setGreetingLightLevel()
     */
    @Test
    public void test_getGreetingLightLevel() {
        byte data = 0;
        telematicSettingReq.setGreetingLightLevel(data);
        Assert.assertEquals(0,telematicSettingReq.getGreetingLightLevel());
    }

    /**
     * Test class for getAutoParkBrake() and setAutoParkBrake()
     */
    @Test
    public void test_getAutoParkBrake() {
        byte data = 0;
        telematicSettingReq.setAutoParkBrake(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoParkBrake());
    }

    /**
     * Test class for getTrafficSignAssist() and setTrafficSignAssist()
     */
    @Test
    public void test_getTrafficSignAssist() {
        byte data = 0;
        telematicSettingReq.setTrafficSignAssist(data);
        Assert.assertEquals(0,telematicSettingReq.getTrafficSignAssist());
    }

    /**
     * Test class for getTsrEnable() and setTsrEnable()
     */
    @Test
    public void test_getTsrEnable() {
        byte data = 0;
        telematicSettingReq.setTsrEnable(data);
        Assert.assertEquals(0,telematicSettingReq.getTsrEnable());
    }

    /**
     * Test class for getEvConsumptionUnit() and setEvConsumptionUnit()
     */
    @Test
    public void test_getEvConsumptionUnit() {
        byte data = 0;
        telematicSettingReq.setEvConsumptionUnit(data);
        Assert.assertEquals(0,telematicSettingReq.getEvConsumptionUnit());
    }

    /**
     * Test class for getPowerLevel() and setPowerLevel()
     */
    @Test
    public void test_getPowerLevel() {
        byte data = 0;
        telematicSettingReq.setPowerLevel(data);
        Assert.assertEquals(0,telematicSettingReq.getPowerLevel());
    }

    /**
     * Test class for getProfileNumber() and setProfileNumber()
     */
    @Test
    public void test_getProfileNumber() {
        byte data = 0;
        telematicSettingReq.setProfileNumber(data);
        Assert.assertEquals(0,telematicSettingReq.getProfileNumber());
    }

    /**
     * Test class for getProfileSaveRecall() and setProfileSaveRecall()
     */
    @Test
    public void test_getProfileSaveRecall() {
        byte data = 0;
        telematicSettingReq.setProfileSaveRecall(data);
        Assert.assertEquals(0,telematicSettingReq.getProfileSaveRecall());
    }

    /**
     * Test class for getFsfcwPlusSetting() and setFsfcwPlusSetting()
     */
    @Test
    public void test_getFsfcwPlusSettingr() {
        byte data = 0;
        telematicSettingReq.setFsfcwPlusSetting(data);
        Assert.assertEquals(0,telematicSettingReq.getFsfcwPlusSetting());
    }


    /**
     * Test class for getFsfcwPlusActivationMode() and setFsfcwPlusActivationMode()
     */
    @Test
    public void test_getFsfcwPlusActivationMode() {
        byte data = 0;
        telematicSettingReq.setFsfcwPlusActivationMode(data);
        Assert.assertEquals(0,telematicSettingReq.getFsfcwPlusActivationMode());
    }

    /**
     * Test class for getSoundHornLockUnlock() and setSoundHornLockUnlock()
     */
    @Test
    public void test_getSoundHornLockUnlock() {
        byte data = 0;
        telematicSettingReq.setSoundHornLockUnlock(data);
        Assert.assertEquals(0,telematicSettingReq.getSoundHornLockUnlock());
    }

    /**
     * Test class for getHeatedSeatFlStatus() and setHeatedSeatFlStatus()
     */
    @Test
    public void test_getHeatedSeatFlStatus() {
        byte data = 0;
        telematicSettingReq.setHeatedSeatFlStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getHeatedSeatFlStatus());
    }

    /**
     * Test class for getHeatedSeatFrStatus() and setHeatedSeatFrStatus()
     */
    @Test
    public void test_getHeatedSeatFrStatus() {
        byte data = 0;
        telematicSettingReq.setHeatedSeatFrStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getHeatedSeatFrStatus());
    }

    /**
     * Test class for getVentedSeatFlStatus() and setVentedSeatFlStatus()
     */
    @Test
    public void test_getVentedSeatFlStatus() {
        byte data = 0;
        telematicSettingReq.setVentedSeatFlStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getVentedSeatFlStatus());
    }

    /**
     * Test class for getVentedSeatFrStatus() and setVentedSeatFrStatus()
     */
    @Test
    public void test_getVentedSeatFrStatus() {
        byte data = 0;
        telematicSettingReq.setVentedSeatFrStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getVentedSeatFrStatus());
    }

    /**
     * Test class for getHeatedSteeringWheelStatus() and setHeatedSteeringWheelStatus()
     */
    @Test
    public void test_getHeatedSteeringWheelStatus() {
        byte data = 0;
        telematicSettingReq.setHeatedSteeringWheelStatus(data);
        Assert.assertEquals(0,telematicSettingReq.getHeatedSteeringWheelStatus());
    }

    /**
     * Test class for getAutoHold() and setAutoHold()
     */
    @Test
    public void test_getAutoHold() {
        byte data = 0;
        telematicSettingReq.setAutoHold(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoHold());
    }

    /**
     * Test class for getAutoFolding() and setAutoFolding()
     */
    @Test
    public void test_getAutoFolding() {
        byte data = 0;
        telematicSettingReq.setAutoFolding(data);
        Assert.assertEquals(0,telematicSettingReq.getAutoFolding());
    }

    /**
     * Test class for geteSave() and seteSave()
     */
    @Test
    public void test_geteSave() {
        byte data = 0;
        telematicSettingReq.seteSava(data);
        Assert.assertEquals(0,telematicSettingReq.geteSave());
    }

    /**
     * Test class for getSignCaptureModeReq() and setSignCaptureModeReq()
     */
    @Test
    public void test_getSignCaptureModeReq() {
        byte data = 0;
        telematicSettingReq.setSignCaptureModeReq(data);
        Assert.assertEquals(0,telematicSettingReq.getSignCaptureModeReq());
    }

    /**
     * Test class for getEchargeSocRange() and setEchargeSocRange()
     */
    @Test
    public void test_getEchargeSocRange() {
        byte data = 0;
        telematicSettingReq.setEchargeSocRange(data);
        Assert.assertEquals(0,telematicSettingReq.getEchargeSocRange());
    }

    /**
     * Test class for getTrailerLenBldAlert() and setTrailerLenBldAlert()
     */
    @Test
    public void test_getTrailerLenBldAlert() {
        byte data = 0;
        telematicSettingReq.setTrailerLenBldAlert(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailerLenBldAlert());
    }

    /**
     * Test class for setPAssiveEntrySelection() and setPAssiveEntrySelection()
     */
    @Test
    public void test_getPAssiveEntrySelection() {
        byte data = 0;
        telematicSettingReq.setPAssiveEntrySelection(data);
        Assert.assertEquals(0,telematicSettingReq.getPassiveEntrySelection());
    }

    /**
     * Test class for getRearSeatReminder() and setRearSeatReminder()
     */
    @Test
    public void test_getRearSeatReminder() {
        byte data = 0;
        telematicSettingReq.setRearSeatReminder(data);
        Assert.assertEquals(0,telematicSettingReq.getRearSeatReminder());
    }

    /**
     * Test class for getSmartPhoneAsKey() and setSmartPhoneAsKey()
     */
    @Test
    public void test_getSmartPhoneAsKey() {
        byte data = 0;
        telematicSettingReq.setSmartPhoneAsKey(data);
        Assert.assertEquals(0,telematicSettingReq.getSmartPhoneAsKey());
    }

    /**
     * Test class for getActive_Park_Mode() and getActive_Park_Mode()
     */
    @Test
    public void test_getActive_Park_Mode() {
        byte data = 0;
        telematicSettingReq.setActive_Park_Mode(data);
        Assert.assertEquals(0,telematicSettingReq.getActive_Park_Mode());
    }

    /**
     * Test class for getActive_Park_Prox_Chime() and setActive_Park_Prox_Chime()
     */
    @Test
    public void test_getActive_Park_Prox_Chime() {
        byte data = 0;
        telematicSettingReq.setActive_Park_Prox_Chime(data);
        Assert.assertEquals(0,telematicSettingReq.getActive_Park_Prox_Chime());
    }

    /**
     * Test class for getTrailerLightCheck() and setTrailerLightCheck()
     */
    @Test
    public void test_getTrailerLightCheck() {
        byte data = 0;
        telematicSettingReq.setTrailerLightCheck(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailerLightCheck());
    }

    /**
     * Test class for getPower_Side_Step() and setPower_Side_Step()
     */
    @Test
    public void test_getPower_Side_Step() {
        byte data = 0;
        telematicSettingReq.setPower_Side_Step(data);
        Assert.assertEquals(0,telematicSettingReq.getPower_Side_Step());
    }

    /**
     * Test class for getStaticGrid() and setStaticGrid()
     */
    @Test
    public void test_getStaticGrid() {
        byte data = 0;
        telematicSettingReq.setStaticGrid(data);
        Assert.assertEquals(0,telematicSettingReq.getStaticGrid());
    }

    /**
     * Test class for getSusp_Flsh_Lght_Low() and setSusp_Flsh_Lght_Low()
     */
    @Test
    public void test_getSusp_Flsh_Lght_Low() {
        byte data = 0;
        telematicSettingReq.setSusp_Flsh_Lght_Low(data);
        Assert.assertEquals(0,telematicSettingReq.getSusp_Flsh_Lght_Low());
    }

    /**
     * Test class for getSusp_Sound_Hrn_Low() and setSusp_Sound_Hrn_Low()
     */
    @Test
    public void test_getSusp_Sound_Hrn_Low() {
        byte data = 0;
        telematicSettingReq.setSusp_Sound_Hrn_Low(data);
        Assert.assertEquals(0,telematicSettingReq.getSusp_Sound_Hrn_Low());
    }

    /**
     * Test class for getTrailer_Brk_Type() and setTrailerBrkType()
     */
    @Test
    public void test_getTrailer_Brk_Type() {
        byte data = 0;
        telematicSettingReq.setTrailerBrkType(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailer_Brk_Type());
    }

    /**
     * Test class for getTrailer_Name() and getTrailer_Name()
     */
    @Test
    public void test_getTrailer_Name() {
        byte data = 0;
        telematicSettingReq.setTrailer_Name(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailer_Name());
    }

    /**
     * Test class for getTrailer_Num() and getTrailer_Num()
     */
    @Test
    public void test_getTrailer_Num() {
        byte data = 0;
        telematicSettingReq.setTrailer_Num(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailer_Num());
    }

    /**
     * Test class for getTrailerDetectionBlindSpot() and setTrailerDetectionBlindSpot()
     */
    @Test
    public void test_getTrailerDetectionBlindSpot() {
        byte data = 0;
        telematicSettingReq.setTrailerDetectionBlindSpot(data);
        Assert.assertEquals(0,telematicSettingReq.getTrailerDetectionBlindSpot());
    }

    /**
     * Test class for getYear1() and setYear1()
     */
    @Test
    public void test_getYear1() {
        byte data = 0;
        telematicSettingReq.setYear1(data);
        Assert.assertEquals(0,telematicSettingReq.getYear1());
    }

    /**
     * Test class for getYear2() and setYear2()
     */
    @Test
    public void test_getYear2() {
        byte data = 0;
        telematicSettingReq.setYear2(data);
        Assert.assertEquals(0,telematicSettingReq.getYear2());
    }

    /**
     * Test class for getYear3() and setYear3()
     */
    @Test
    public void test_getYear3() {
        byte data = 0;
        telematicSettingReq.setYear3(data);
        Assert.assertEquals(0,telematicSettingReq.getYear3());
    }

    /**
     * Test class for getMonth1() and setMonth1()
     */
    @Test
    public void test_getMonth1() {
        byte data = 0;
        telematicSettingReq.setMonth1(data);
        Assert.assertEquals(0,telematicSettingReq.getMonth1());
    }

    /**
     * Test class for getMonth2() and setMonth2()
     */
    @Test
    public void test_getMonth2() {
        byte data = 0;
        telematicSettingReq.setMonth2(data);
        Assert.assertEquals(0,telematicSettingReq.getMonth2());
    }
    /**
     * Test class for getDay1() and setDay1()
     */
    @Test
    public void test_getDay1() {
        byte data = 0;
        telematicSettingReq.setDay1(data);
        Assert.assertEquals(0,telematicSettingReq.getDay1());
    }

    /**
     * Test class for getDay2() and setDay2()
     */
    @Test
    public void test_getDay2() {
        byte data = 0;
        telematicSettingReq.setDay2(data);
        Assert.assertEquals(0,telematicSettingReq.getDay2());
    }

    /**
     * Test class for getHour2() and setHour1()
     */
    @Test
    public void test_getHour1() {
        byte data = 0;
        telematicSettingReq.setHour1(data);
        Assert.assertEquals(0,telematicSettingReq.getHour1());
    }

    /**
     * Test class for getHour2() and setHour2()
     */
    @Test
    public void test_getHour2() {
        byte data = 0;
        telematicSettingReq.setHour2(data);
        Assert.assertEquals(0,telematicSettingReq.getHour2());
    }

    /**
     * Test class for getMinute1() and setMinute1()
     */
    @Test
    public void test_getMinute1() {
        byte data = 0;
        telematicSettingReq.setMinute1(data);
        Assert.assertEquals(0,telematicSettingReq.getMinute1());
    }

    /**
     * Test class for getMinute2() and setMinute2()
     */
    @Test
    public void test_getMinute2() {
        byte data = 0;
        telematicSettingReq.setMinute2(data);
        Assert.assertEquals(0,telematicSettingReq.getMinute2());
    }

    /**
     * Test class for getParkSenseSignalView() and setParkSenseSignalView()
     */
    @Test
    public void test_getParkSenseSignalView() {
        byte data = 0;
        telematicSettingReq.setParkSenseSignalView(data);
        Assert.assertEquals(0,telematicSettingReq.getParkSenseSignalView());
    }

    /**
     * Test class for geTrafficSignAssistOffsetKph() and seTrafficSignAssistOffsetKph()
     */
    @Test
    public void test_geTrafficSignAssistOffsetKph() {
        byte data = 0;
        telematicSettingReq.setTrafficSignAssistOffsetKph(data);
        Assert.assertEquals(0,telematicSettingReq.geTrafficSignAssistOffsetKph());
    }

    /**
     * Test class for getTrafficSignAssistOffsetMph() and setTrafficSignAssistOffsetMph()
     */
    @Test
    public void test_getTrafficSignAssistOffsetMph() {
        byte data = 0;
        telematicSettingReq.setTrafficSignAssistOffsetMph(data);
        Assert.assertEquals(0,telematicSettingReq.getTrafficSignAssistOffsetMph());
    }

    /**
     * Test class for getAux1Pwrmd() and setAux1Pwrmd()
     */
    @Test
    public void test_getAux1Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux1Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux1Pwrmd());
    }

    /**
     * Test class for getAux2Pwrmd() and setAux2Pwrmd()
     */
    @Test
    public void test_getAux2Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux2Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux2Pwrmd());
    }

    /**
     * Test class for getAux3Pwrmd() and setAux3Pwrmd()
     */
    @Test
    public void test_getAux3Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux3Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux3Pwrmd());
    }

    /**
     * Test class for getAux4Pwrmd() and setAux4Pwrmd()
     */
    @Test
    public void test_getAux4Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux4Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux4Pwrmd());
    }

    /**
     * Test class for getAux5Pwrmd() and setAux5Pwrmd()
     */
    @Test
    public void test_getAux5Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux5Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux5Pwrmd());
    }

    /**
     * Test class for getAux6Pwrmd() and setAux6Pwrmd()
     */
    @Test
    public void test_getAux6Pwrmd() {
        byte data = 0;
        telematicSettingReq.setAux6Pwrmd(data);
        Assert.assertEquals(0,telematicSettingReq.getAux6Pwrmd());
    }

    /**
     * Test class for getAux1Type() and setAux1Type()
     */
    @Test
    public void test_getAux1Type() {
        byte data = 0;
        telematicSettingReq.setAux1Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux1Type());
    }

    /**
     * Test class for getAux2Type() and setAux2Type()
     */
    @Test
    public void test_getAux2Type() {
        byte data = 0;
        telematicSettingReq.setAux2Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux2Type());
    }

    /**
     * Test class for getAux3Type() and setAux3Type()
     */
    @Test
    public void test_getAux3Type() {
        byte data = 0;
        telematicSettingReq.setAux3Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux3Type());
    }

    /**
     * Test class for getAux4Type() and setAux4Type()
     */
    @Test
    public void test_getAux4Type() {
        byte data = 0;
        telematicSettingReq.setAux4Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux4Type());
    }

    /**
     * Test class for getAux5Type() and setAux5Type()
     */
    @Test
    public void test_getAux5Type() {
        byte data = 0;
        telematicSettingReq.setAux5Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux5Type());
    }

    /**
     * Test class for getAux6Type() and setAux6Type()
     */
    @Test
    public void test_getAux6Type() {
        byte data = 0;
        telematicSettingReq.setAux6Type(data);
        Assert.assertEquals(0,telematicSettingReq.getAux6Type());
    }

    /**
     * Test class for getAux1HlEnbl() and getAux1HlEnbl()
     */
    @Test
    public void test_getAux1HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux1HlEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getAux1HlEnbl());
    }

    /**
     * Test class for getAux2HlEnbl() and setAux2HlEnbl()
     */
    @Test
    public void test_getAux2HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux2HlEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getAux2HlEnbl());
    }

    /**
     * Test class for getAux3HlEnbl() and setAux3HlEnbl()
     */
    @Test
    public void test_getAux3HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux2HlEnbl(data);
        Assert.assertEquals(-1,telematicSettingReq.getAux3HlEnbl());
    }

    /**
     * Test class for getAux4HlEnbl() and setAux4HlEnbl()
     */
    @Test
    public void test_getAux4HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux4HlEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getAux4HlEnbl());
    }

    /**
     * Test class for getAux5HlEnbl() and setAux5HlEnbl()
     */
    @Test
    public void test_getAux5HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux5HlEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getAux5HlEnbl());
    }

    /**
     * Test class for getAux6HlEnbl() and setAux6HlEnbl()
     */
    @Test
    public void test_getAux6HlEnbl() {
        byte data = 0;
        telematicSettingReq.setAux6HlEnbl(data);
        Assert.assertEquals(0,telematicSettingReq.getAux6HlEnbl());
    }

    /**
     * Test class for getRearGgtWithCargoLights() and setRearGgtWithCargoLights()
     */
    @Test
    public void test_getRearGgtWithCargoLights() {
        byte data = 0;
        telematicSettingReq.setRearGgtWithCargoLights(data);
        Assert.assertEquals(0,telematicSettingReq.getRearGgtWithCargoLights());
    }

    /**
     * Test class for getEpbServiceMode() and setEpbServiceMode()
     */
    @Test
    public void test_getEpbServiceMode() {
        byte data = 0;
        telematicSettingReq.setEpbServiceMode(data);
        Assert.assertEquals(0,telematicSettingReq.getEpbServiceMode());
    }

    /**
     * Test class for getTurnSignalView() and setTurnSignalView()
     */
    @Test
    public void test_getTurnSignalView() {
        byte data = 0;
        telematicSettingReq.setTurnSignalView(data);
        Assert.assertEquals(0,telematicSettingReq.getTurnSignalView());
    }

    /**
     * Test class for getFuelSaverDisplay() and setFuelSaverDisplay()
     */
    @Test
    public void test_getFuelSaverDisplay() {
        byte data = 0;
        telematicSettingReq.setFuelSaverDisplay(data);
        Assert.assertEquals(0,telematicSettingReq.getFuelSaverDisplay());
    }

    /**
     * Test class for getDefaultRideHeight() and setDefaultRideHeight()
     */
    @Test
    public void test_getDefaultRideHeight() {
        byte data = 0;
        telematicSettingReq.setDefaultRideHeight(data);
        Assert.assertEquals(0,telematicSettingReq.getDefaultRideHeight());
    }

    /**
     * Test class for equals()
     */
    @Test
    public void test_equals() {
        Object object = telematicSettingReq;
        telematicSettingReq.equals(object);
    }

    /**
     * Test class for hashCode()
     */
    @Test
    public void test_hashCode() {
        telematicSettingReq.hashCode();
    }

}
