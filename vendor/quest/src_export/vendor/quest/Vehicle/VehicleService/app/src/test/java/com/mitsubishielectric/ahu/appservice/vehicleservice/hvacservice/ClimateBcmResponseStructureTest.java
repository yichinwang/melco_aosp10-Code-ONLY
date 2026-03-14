package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClimateBcmResponseStructureTest {
   /* ClimateBcmResponseStructure climateBcmResponseStructure =
            new ClimateBcmResponseStructure();*/
    private  ClimateBcmResponseStructure mClimateBcmResponseStructure;


 /*   *//**
     * @brief Method to test  ClimateBcmResponseStructure
     *//*
    @Test
    public void test_ClimateBcmResponseStructure() throws Exception {

    }*/
    /**
     * @brief Method to test  getRearBlowerDecrementBtn
     */
    @Test
    public void test_getRearBlowerDecrementBtn() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.getRearBlowerDecrementBtn();

    }
    /**
     * @brief Method to test  setRearBlowerDecrementBtn
     */
    @Test
    public void test_setRearBlowerDecrementBtn() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.setRearBlowerDecrementBtn((byte) 0xFF);

    }
    /**
     * @brief Method to test  getRearBlowerIncrementBtn
     */
    @Test
    public void test_setRearBlowerIncrementBtn() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.setRearBlowerIncrementBtn((byte) 0xFF);

    }
    /**
     * @brief Method to test  getRearBlowerIncrementBtn
     */
    @Test
    public void test_getRearBlowerIncrementBtn() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.getRearBlowerIncrementBtn();

    }
    /**
     * @brief Method to test  getRearBlowerSpeed
     */
    @Test
    public void test_getRearBlowerSpeed() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.getRearBlowerSpeed();

    }
    /**
     * @brief Method to test  getRearBlowerStatus
     */
    @Test
    public void test_getRearBlowerStatus() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.getRearBlowerStatus();

    }
   /**
     * @brief Method to test  getRearBlowerSpeed
     */
  @Test
    public void test_setRearBlowerLockStatus() throws Exception {
      mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
      mClimateBcmResponseStructure.setRearBlowerLockStatus((byte) 0xFF);

    }
    /**
     * @brief Method to test setRearBlowerSpeed
     */
    @Test
    public void test_setRearBlowerSpeed() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();

        mClimateBcmResponseStructure.setRearBlowerSpeed((byte) 0xFF);

    }
    /**
     * @brief Method to test setRearBlowerStatus
     */
    @Test
    public void test_setRearBlowerStatus() throws Exception {
        mClimateBcmResponseStructure=new ClimateBcmResponseStructure();
        mClimateBcmResponseStructure.setRearBlowerStatus((byte) 0xFF);

    }


}