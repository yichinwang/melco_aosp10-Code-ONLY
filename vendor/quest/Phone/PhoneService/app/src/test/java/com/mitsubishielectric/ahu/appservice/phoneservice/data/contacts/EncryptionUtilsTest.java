package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.security.KeyStore;

import static org.mockito.Mockito.*;

public class EncryptionUtilsTest {

    /**
     * Instance of LogUtility class.
     */
    @Mock
    LogUtility sLoggerInstance;

    /**
     * Instance of KeyStore class.
     */
    @Mock
    KeyStore mKeyStore;

    /**
     * Instance of Context class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of EncryptionUtils class.
     */
    @InjectMocks
    EncryptionUtils mEncryptionUtils;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

         mEncryptionUtils = new EncryptionUtils();
    }

    /**
     * @brief Testcase DecryptDatabase method
     */
    @Test
    public void test_decryptDatabase() throws Exception {
        boolean result = mEncryptionUtils.decryptDatabase("pathOfEncryptedDb", "decryptedDbPath");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to test EncryptDatabase method
     */
    @Test
    public void test_encryptDatabase() throws Exception {
        boolean result = mEncryptionUtils.encryptDatabase("pathofDbToEncrypt", "encryptedDbPath");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to test DeleteDatabase method
     */
    @Test
    public void test_deleteDatabase() throws Exception {
        boolean result = EncryptionUtils.deleteDatabase("dbName");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to test IsFileExists method
     */
    @Test
    public void test_isFileExists() throws Exception {
        boolean result = EncryptionUtils.isFileExists("dbName");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to test IsDecryptionStatus method
     */
    @Test
    public void test_isDecryptionStatus() throws Exception {
        boolean result = EncryptionUtils.isDecryptionStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase to test setDecryptionStatus method
     */
    @Test
    public void test_setDecryptionStatus() throws Exception {
        EncryptionUtils.setDecryptionStatus(false);

    }

}

