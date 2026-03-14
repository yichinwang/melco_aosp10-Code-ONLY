/**
 * @file        SourceStateTest.java
 * @brief       This file contains the Junit test cases for SourceState class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * @brief Class contains the JUnit test cases for SourceState class.
 * All the test cases for methods in the SourceState is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class SourceStateTest {

    private SourceState mSourceState;

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_SourceState() throws Exception {
        mSourceState = new SourceState(3);
        assertNotNull(mSourceState);
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_toString() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.toString();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_clear() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.clear();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setLastFolderSongId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastFolderSongId(new byte[]{1, 1});
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_getLastFolderSongId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getLastFolderSongId();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setLastCategorySongId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastCategorySongId(new byte[]{1, 1});
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_getlastCategorySongId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getlastCategorySongId();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setLastUserPauseState() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastUserPauseState(1);
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setFolderFileListItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setFolderFileListItemId(new byte[]{1, 1});
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setCategoryListItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setCategoryListItemId(new byte[]{1, 1});
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_getFolderFileListItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getFolderFileListItemId();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_getCategoryListItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getCategoryListItemId();
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setListType() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setListType(1);
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setItemId("");
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_setCategoryType() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setCategoryType(1);
    }

    /**
     * @brief Method to test SourceState constructor
     */
    @Test
    public void test_getListType() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getListType();
    }

    /**
     * @brief Method to test_getItemId
     */
    @Test
    public void test_getItemId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getItemId();
    }

    /**
     * @brief Method to test_getCategoryType
     */
    @Test
    public void test_getCategoryType() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getCategoryType();
    }

    /**
     * @brief Method to test_setLastFileName
     */
    @Test
    public void test_setLastFileName() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastFileName("");
    }

    /**
     * @brief Method to test_getLastFileName
     */
    @Test
    public void test_getLastFileName() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getLastFileName();
    }

    /**
     * @brief Method to test_setLastTimePosition
     */
    @Test
    public void test_setLastTimePosition() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastTimePosition(1);
    }

    /**
     * @brief Method to test_getLastTimePosition
     */
    @Test
    public void test_getLastTimePosition() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getLastTimePosition();
    }

    /**
     * @brief Method to test test_setLastFileIndex
     */
    @Test
    public void test_setLastFileIndex() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastFileIndex(1);
    }

    /**
     * @brief Method to test getLastFileIndex
     */
    @Test
    public void test_getLastFileIndex() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getLastFileIndex();
    }

    /**
     * @brief Method to test setLastDeviceId
     */
    @Test
    public void test_setLastDeviceId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setLastDeviceId("");
    }

    /**
     * @brief Method to test getLastDeviceId
     */
    @Test
    public void test_getLastDeviceId() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getLastDeviceId();
    }

    /**
     * @brief Method to test_setRepeatStatus.
     */
    @Test
    public void test_setRepeatStatus() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setRepeatStatus(1);
    }

    /**
     * @brief Method to test_getRepeatStatus.
     */
    @Test
    public void test_getRepeatStatus() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getRepeatStatus();
    }

    /**
     * @brief Method to test_setShuffleStatus.
     */
    @Test
    public void test_setShuffleStatus() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setShuffleStatus(1);
    }

    /**
     * @brief Method to test_getShuffleStatus.
     */
    @Test
    public void test_getShuffleStatus() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getShuffleStatus();
    }

    /**
     * @brief Method to test_setSource.
     */
    @Test
    public void test_setSource() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.setSource(1);
    }

    /**
     * @brief Method to test_getSource.
     */
    @Test
    public void test_getSource() throws Exception {
        mSourceState = new SourceState(3);
        mSourceState.getSource();
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mSourceState = null;
    }
}