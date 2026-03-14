package com.mitsubishielectric.ahu.app.fotahmi.domain.model;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

import android.content.Context;

@RunWith(PowerMockRunner.class)
public class SoftwareUpdateDataTest {
    @Mock
    ExtPopupReqInfo mPopupReqInfo;
    @Mock
    ExtPopupNotificationListener mPopupNotificationListener;
    @Mock
    SoftwareUpdateData softwareUpdateData;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        softwareUpdateData = new SoftwareUpdateData(1,mock(ExtPopupReqInfo.class), mock(ExtPopupNotificationListener.class));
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
    public void getCategory() {

        softwareUpdateData.setCategory("");
        Assert.assertEquals("", softwareUpdateData.getCategory());
    }

    @Test
    public void testGetCategory_notNull() throws Exception{
        softwareUpdateData.setCategory("category");
        Assert.assertEquals("category", softwareUpdateData.getCategory());
    }

    @Test
    public void setCategory() {
        softwareUpdateData.setCategory("");
    }

    @Test
    public void testGetmPickerType() throws Exception{
        softwareUpdateData.getmPickerType();
    }

    @Test
    public void testSetmPickerType() throws Exception{
        softwareUpdateData.setmPickerType(2);
    }

    @Test
    public void testGetPopupType() throws Exception{
        softwareUpdateData.getPopupType();
    }

    @Test
    public void testGetPopupReqInfo() throws Exception{
        softwareUpdateData.getPopupReqInfo();
    }

    @Test
    public void testGetPopupNotificationListener() throws Exception{
        softwareUpdateData.getPopupNotificationListener();
    }

    @Test
    public void testGetECallValue() throws Exception{
        softwareUpdateData.setEcallValue(1);
        int result = softwareUpdateData.getEcallValue();
        Assert.assertEquals(1, result);
    }

    @Test
    public void testGetEcallValue0() throws Exception{
        softwareUpdateData.setEcallValue(0);
        int result = softwareUpdateData.getEcallValue();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetTimePicker() throws Exception{
        Context context = mock(Context.class);
        softwareUpdateData.setTimePickerContext(context);
        Context result = softwareUpdateData.getTimePickerContext();
        Assert.assertEquals(context,result);
    }

    @Test
    public void testSetFotaScreenLocked() throws Exception{
        softwareUpdateData.setFotaLockedState(true);
    }

    @Test
    public void testIsFotaScreenLocked() throws Exception{
        softwareUpdateData.setFotaLockedState(true);
        boolean result = softwareUpdateData.isFotaLockedState();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testSetCountryCode() throws Exception{
        softwareUpdateData.setCountryCode(90);
    }

    @Test
    public void testGetCountryCode() throws Exception{
        softwareUpdateData.setCountryCode(90);
        int result = softwareUpdateData.getCountryCode();
        Assert.assertEquals(90, result);

    }
    
}