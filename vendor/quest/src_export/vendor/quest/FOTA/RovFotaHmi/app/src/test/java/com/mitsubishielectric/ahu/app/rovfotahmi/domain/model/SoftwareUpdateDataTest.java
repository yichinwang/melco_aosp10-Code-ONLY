package com.mitsubishielectric.ahu.app.rovfotahmi.domain.model;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

@RunWith(PowerMockRunner.class)
public class SoftwareUpdateDataTest {
    @Mock
    ExtPopupReqInfo mPopupReqInfo;
    @Mock
    ExtPopupNotificationListener mPopupNotificationListener;
    @InjectMocks
    SoftwareUpdateData softwareUpdateData;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void test_getErrorCode(){

        softwareUpdateData.setErrorCode(2);
      Assert.assertEquals(2, softwareUpdateData.getErrorCode());
    }

    @Test
    public void test_setErrorCode(){
        softwareUpdateData.setErrorCode(2);
    }

    @Test
    public void test_getErrorMessage(){

        softwareUpdateData.setErrorMessage("");
        Assert.assertEquals("", softwareUpdateData.getErrorMessage());
    }

    @Test
    public void test_setErrorMessage(){
        softwareUpdateData.setErrorMessage("");
    }

    @Test
    public void test_isSameVersion(){

        softwareUpdateData.setSameVersion(false);
        Assert.assertEquals(false, softwareUpdateData.isSameVersion());
    }

    @Test
    public void test_setSameVersion(){
        softwareUpdateData.setSameVersion(false);
    }

    @Test
    public void test_getProgressTimeRemaining(){

        softwareUpdateData.setProgressTimeRemaining(1);
        Assert.assertEquals(1, softwareUpdateData.getProgressTimeRemaining());
    }

    @Test
    public void test_setProgressTimeRemaining(){
        softwareUpdateData.setProgressTimeRemaining(1);
    }

    @Test
    public void test_getDisclaimerTimeRemaining(){

        softwareUpdateData.setDisclaimerTimeRemaining(1);
        Assert.assertEquals(1, softwareUpdateData.getDisclaimerTimeRemaining());
    }

    @Test
    public void test_setDisclaimerTimeRemaining(){
        softwareUpdateData.setDisclaimerTimeRemaining(1);
    }

    @Test
    public void test_getPhase(){

        softwareUpdateData.setPhase(1);
        Assert.assertEquals(1, softwareUpdateData.getPhase());
    }

    @Test
    public void test_setPhase(){
        softwareUpdateData.setPhase(1);
    }

    @Test
    public void test_getProgress(){

        softwareUpdateData.setProgress(1);
        Assert.assertEquals(1, softwareUpdateData.getProgress());
    }

    @Test
    public void test_setProgress(){
        softwareUpdateData.setPhase(1);
    }

    @Test
    public void test_getTimeout(){

        softwareUpdateData.setTimeout(1);
        Assert.assertEquals(1, softwareUpdateData.getTimeout());
    }

    @Test
    public void test_setTimeout(){
        softwareUpdateData.setTimeout(1);
    }

    @Test
    public void test_getUpdateDetails(){

        softwareUpdateData.setUpdateDetails("");
        Assert.assertEquals("", softwareUpdateData.getUpdateDetails());
    }

    @Test
    public void test_setUpdateDetails(){
        softwareUpdateData.setUpdateDetails("");
    }

    @Test
    public void test_getBrandValue() {
        softwareUpdateData.setBrandValue(0);
        Assert.assertEquals(0, softwareUpdateData.getBrandValue());
    }

    @Test
    public void test_setBrandValue() {
        softwareUpdateData.setBrandValue(0);
    }

    @Test
    public void test_isConnectivity() {
        softwareUpdateData.setConnectivity(false);
        Assert.assertEquals(false, softwareUpdateData.isConnectivity());
    }

    @Test
    public void test_setConnectivity() {
        softwareUpdateData.setConnectivity(false);
    }

    @Test
    public void test_getPopupType() throws  Exception{
        softwareUpdateData.getPopupType();
    }

    @Test
    public void test_getPopupReqInfo() throws Exception{
        softwareUpdateData.getPopupReqInfo();
    }

    @Test
    public void test_getPopupNotificationListener() throws Exception{
        softwareUpdateData.getPopupNotificationListener();
    }

    @Test
    public void test_getmPickerType() throws Exception{
        softwareUpdateData.getmPickerType();
    }
    @Test
    public void test_setmPicker() throws Exception{
        softwareUpdateData.setmPickerType(2);
        Assert.assertEquals(2, softwareUpdateData.getmPickerType());
    }

    @Test
    public void test_getRovFotaLockStatus() throws Exception{
        softwareUpdateData.getRovFotaLockStatus();
    }

    @Test
    public void test_setRovFotaLockStatus() throws Exception{
        softwareUpdateData.setRovFotaLockStatus(true);
        Assert.assertEquals(true, softwareUpdateData.getRovFotaLockStatus());
    }

    @Test
    public void test_getEstimatedTimeValue() throws Exception{
        softwareUpdateData.getEstimatedTimeValue();
    }

    @Test
    public void test_setEstimatedTimeValue() throws Exception{
        softwareUpdateData.setEstimatedTimeValue(3);
        Assert.assertEquals(3,softwareUpdateData.getEstimatedTimeValue());
    }


}