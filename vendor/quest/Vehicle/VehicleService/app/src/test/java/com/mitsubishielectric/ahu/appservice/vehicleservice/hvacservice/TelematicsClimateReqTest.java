/**
 * @file       TelematicsClimateReqTest.java
 * @brief      This file contains the Junit test cases for TelematicsClimateReq class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.internal.util.reflection.FieldSetter;

import java.lang.reflect.Field;

/**
 * Test for TelematicsClimateReq class.
 */
public class TelematicsClimateReqTest {

    /**
     * Variable to store object of TelematicsClimateReq
     */
    TelematicsClimateReq telematicsClimateReq = new TelematicsClimateReq();

    /**
     * @brief Method to get the value of Air Condition.
     */
    @Test
    public void testGetAirCondition() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mAirCondition");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getAirCondition();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Air Condition.
     */
    @Test
    public void testSetAirCondition() {
        telematicsClimateReq.setAirCondition((byte) 2f);
    }

    /**
     * @brief Method to get the value of Max Air condition.
     */
    @Test
    public void testGetMaxAirCondition() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mMaxAirCondition");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getMaxAirCondition();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Max Air condition.
     */
    @Test
    public void testSetMaxAirCondition() {
        telematicsClimateReq.setMaxAirCondition((byte) 2f);
    }

    /**
     * @brief Method to get the value of Auto.
     */
    @Test
    public void testGetAuto() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mAuto");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getAuto();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Auto.
     */
    @Test
    public void testSetAuto() {
        telematicsClimateReq.setAuto((byte) 2f);
    }

    /**
     * @brief Method to get the value of Front Defrost.
     */
    @Test
    public void testGetFrontDefrost() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mFrontDefrost");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getFrontDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Front Defrost.
     */
    @Test
    public void testSetFrontDefrost() {
        telematicsClimateReq.setFrontDefrost((byte) 2f);
    }

    /**
     * @brief Method to get the value of Rear Defrost.
     */
    @Test
    public void testGetRearDefrost() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mRearDefrost");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getRearDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Rear Defrost.
     */
    @Test
    public void testSetRearDefrost() {
        telematicsClimateReq.setRearDefrost((byte) 2f);
    }

    /**
     * @brief Method to get the value of Max Defrost.
     */
    @Test
    public void testGetMaxDefrost() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mMaxDefrost");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getMaxDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Max Defrost.
     */
    @Test
    public void testSetMaxDefrost() {
        telematicsClimateReq.setMaxDefrost((byte) 2f);
    }

    /**
     * @brief Method to get the value of Mode Defrost.
     */
    @Test
    public void testGetModeDefrost() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mModeDefrost");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getModeDefrost();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Mode Defrost.
     */
    @Test
    public void testSetModeDefrost() {
        telematicsClimateReq.setModeDefrost((byte) 2f);
    }

    /**
     * @brief Method to get the value of Mode Panel.
     */
    @Test
    public void testGetModePanel() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mModePanel");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getModePanel();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Mode Panel.
     */
    @Test
    public void testSetModePanel() {
        telematicsClimateReq.setModePanel((byte) 2f);
    }

    /**
     * @brief Method to get the value of Mode Floor.
     */
    @Test
    public void testGetModeFloor() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mModeFloor");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getModeFloor();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Mode Floor.
     */
    @Test
    public void testSetModeFloor() {
        telematicsClimateReq.setModeFloor((byte) 2f);
    }

    /**
     * @brief Method to get the value of Recirculation.
     */
    @Test
    public void testGetRecirc() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mRecirc");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getRecirc();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Recirculation.
     */
    @Test
    public void testSetRecirc() {
        telematicsClimateReq.setRecirc((byte) 2f);
    }

    /**
     * @brief Method to get the value of Power.
     */
    @Test
    public void testGetHvacPower() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mPower");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getHvacPower();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Power.
     */
    @Test
    public void testSetHvacPower() {
        telematicsClimateReq.setHvacPower((byte) 2f);
    }

    /**
     * @brief Method to get the value of Function Req.
     */
    @Test
    public void testGetFuncReq() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mFuncReq");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getFuncReq();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Func Req.
     */
    @Test
    public void testSetFuncReq() {
        telematicsClimateReq.setFuncReq((byte) 2f);
    }

    /**
     * @brief Method to get the value of Jump Value.
     */
    @Test
    public void testGetJumpVal() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mJumpVal");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getJumpVal();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Jump Val.
     */
    @Test
    public void testSetJumpVal() {
        telematicsClimateReq.setJumpVal((byte) 2f);
    }

    /**
     * @brief Method to get the value of Mode Req.
     */
    @Test
    public void testGetModeReq() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mModeReq");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getModeReq();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Mode Req.
     */
    @Test
    public void testSetModeReq() {
        telematicsClimateReq.setModeReq((byte) 2f);
    }

    /**
     * @brief Method to get the value of Sync.
     */
    @Test
    public void testGetSync() throws NoSuchFieldException {
        Field stepExprField = telematicsClimateReq.getClass().getDeclaredField("mSync");
        FieldSetter.setField(telematicsClimateReq, stepExprField, (byte) 2f);
        byte result = telematicsClimateReq.getSync();
        Assert.assertEquals((byte) 2f, result);
    }

    /**
     * @brief Method to set the value of Sync.
     */
    @Test
    public void testSetSync() {
        telematicsClimateReq.setSync((byte) 2f);
    }
}

