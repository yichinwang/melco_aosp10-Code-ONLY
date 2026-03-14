/**
 * @file DecryptContactTaskTest.java
 * @brief This class is used to handle contact decryption operation from Android DB.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


import static org.mockito.Mockito.*;

/**
 * @brief Class used to test DecryptContactTask
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EncryptionUtils.class, DecryptContactTask.class})
public class DecryptContactTaskTest {
    /**
     * Instance of DecryptContactTask
     */
    @Mock
    DecryptContactTask.IDecryptionContactListener mListener;
    /**
     * Instance of EncryptionUtils
     */
    @Mock
    EncryptionUtils mEncryptionUtils;
    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;
    /**
     * Instance of DecryptContactTask
     */
    @Mock
    DecryptContactTask mDecryptContactTask;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(EncryptionUtils.class);
        PowerMockito.whenNew(EncryptionUtils.class).withAnyArguments().thenReturn(mEncryptionUtils);
        mDecryptContactTask =  new DecryptContactTask(mContext, mListener);
    }

    /**
     * @brief test case to run doInBackground method
     */
    @Test
    public void test_doInBackground() throws Exception {
        when(mEncryptionUtils.decryptDatabase(anyString(), anyString())).thenReturn(true);
        when(mEncryptionUtils.deleteDatabase(anyString())).thenReturn(true);
        when(mEncryptionUtils.isFileExists(anyString())).thenReturn(true);
        Boolean result = mDecryptContactTask.doInBackground(new Boolean[1]);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    /**
     * @brief test case to run doInBackground method with decryptionStatus false
     */
    @Test
    public void test_doInBackground_withDecryptionStatus() {
        when(mEncryptionUtils.decryptDatabase(anyString(), anyString())).thenReturn(false);
        when(mEncryptionUtils.deleteDatabase(anyString())).thenReturn(true);
        when(mEncryptionUtils.isFileExists(anyString())).thenReturn(true);
        Boolean result = mDecryptContactTask.doInBackground(new Boolean[0]);
        Assert.assertEquals(Boolean.FALSE,result);
    }

    /**
     * @brief test case to run doInBackground method with encryptedFileExistingStatus false
     */
    @Test
    public void test_doInBackground_withEncryptedFileExistingStatus() {
        when(mEncryptionUtils.decryptDatabase(anyString(), anyString())).thenReturn(true);
        Boolean result = mDecryptContactTask.doInBackground(new Boolean[1]);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    /**
     * @brief test case to run onPostExecute method
     */
    @Test
    public void test_onPostExecute() throws Exception {
        mDecryptContactTask.onPostExecute(Boolean.TRUE);
    }

    /**
     * @brief test case to run onCancelled method
     */
    @Test
    public void test_onCancelled() throws Exception {
        mDecryptContactTask.onCancelled();
    }

    /**
     * @brief test case to run onPreExecute method
     */
    @Test
    public void test_onPreExecute() throws Exception {
        mDecryptContactTask.onPreExecute();
    }
}
