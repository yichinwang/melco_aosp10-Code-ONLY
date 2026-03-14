package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class FtHvacIcsStatResponseStructureTest {
    private FtHvacIcsStatResponseStructure mFtHvacIcsStatResponseStructure;

    /**
     * @brief Method to test  FtHvacIcsStatResponseStructure
     */
  /*  @Test
    public void test_FtHvacIcsStatResponseStructure() throws Exception {
        mFtHvacIcsStatResponseStructure=new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.FtHvacIcsStatResponseStructure();

    }*/

    /**
     * @brief Method to test  getModeSts
     */
    @Test
    public void test_getModeSts() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getModeSts();

    }

    /**
     * @brief Method to test  setModeSts
     */
    @Test
    public void test_setModeSts() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setModeSts((byte) 0xFF);

    }

    /**
     * @brief Method to test  getFrontDefrost
     */
    @Test
    public void test_getFrontDefrost() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getFrontDefrost();

    }

    /**
     * @brief Method to test  setFrontDefrost
     */
    @Test
    public void test_setFrontDefrost() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setFrontDefrost((byte) 0xFF);

    }

    /**
     *
     * @brief  Method to test  getHvacPower
     */
    @Test
    public void test_getHvacPower() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getHvacPower();
    }
    /**
     *
     * @brief  Method to test  setHvacPower
     */
    @Test
    public void test_setHvacPower() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setHvacPower((byte) 0xFF);
    }
    /**
     *
     * @brief  Method to test  getFrontBlowerSpeed
     */
    @Test
    public void test_getFrontBlowerSpeed() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getFrontBlowerSpeed();
    }
    /**
     *
     * @brief  Method to test  setFrontBlowerSpeed
     */
    @Test
    public void test_setFrontBlowerSpeed() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setFrontBlowerSpeed((byte) 0xFF);
    }
    /**
     *
     * @brief  Method to test  getDriverTemp
     */
    @Test
    public void test_getDriverTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getDriverTemp();
    }
    /**
     *
     * @brief  Method to test  setDriverTemp
     */
    @Test
    public void test_setDriverTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setDriverTemp((byte) 0xFF);
    }
    /**
     *
     * @brief  Method to test  getPassTemp
     */
    @Test
    public void test_getPassTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getPassTemp();
    }
    /**
     *
     * @brief  Method to test  setPassTemp
     */
    @Test
    public void test_setPassTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setPassTemp((byte) 0xFF);
    }
    /**
     *
     * @brief  Method to test  getMtcDriverTemp
     */
    @Test
    public void test_getMtcDriverTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getMtcDriverTemp();
    }

    /**
     *
     * @brief  Method to test  setMtcDriverTemp
     */
    @Test
    public void test_setMtcDriverTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setMtcDriverTemp((byte) 0xFF);
    }
    /**
     *
     * @brief  Method to test  getMtcPassengerTemp
     */
    @Test
    public void test_getMtcPassengerTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.getMtcPassengerTemp();
    }
    /**
     *
     * @brief  Method to test  setMtcPassengerTemp
     */
    @Test
    public void test_setMtcPassengerTemp() throws Exception {
        mFtHvacIcsStatResponseStructure = new FtHvacIcsStatResponseStructure();
        mFtHvacIcsStatResponseStructure.setMtcPassengerTemp((byte) 0xFF);
    }


}