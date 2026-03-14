/**
 * @file        DiagDataTest.java
 * @brief       This file contains the implementation of DiagDataTest class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal T Salim
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import junit.framework.TestCase;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DiagDataTest {

    /**
     * @brief Method for initialising DiagData.
     */
    private DiagData mDiagData;

    /**
     * @brief Method for testing clear method.
     */
    @Test
    public void test_clear() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.clear();
    }

    /**
     * @brief Method for testing setIndexingCount method.
     */
    @Test
    public void test_setIndexingCount() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.setIndexingCount(1);
    }

    /**
     * @brief Method for testing getIndexingCount method.
     */
    @Test
    public void test_getIndexingCount() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.getIndexingCount();
    }

    /**
     * @brief Method for testing setMemoryInsertion method.
     */
    @Test
    public void test_setMemoryInsertion() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.setMemoryInsertion(1);
    }

    /**
     * @brief Method for testing getMemoryCount method.
     */
    @Test
    public void test_getMemoryCount() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.getMemoryCount();
    }

    /**
     * @brief Method for testing setElapsedTime method.
     */
    @Test
    public void test_setElapsedTime() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.setElapsedTime(new Float(0.1));
    }

    /**
     * @brief Method for testing getElapsedTime method.
     */
    @Test
    public void test_getElapsedTime() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.getElapsedTime();
    }

    /**
     * @brief Method for testing setSourceType method.
     */
    @Test
    public void test_setSourceType() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.setSourceType(1);
    }

    /**
     * @brief Method for testing getSourceType method.
     */
    @Test
    public void test_getSourceType() throws Exception {
        mDiagData = new DiagData(3);
        mDiagData.getSourceType();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mDiagData = null;
    }
}

