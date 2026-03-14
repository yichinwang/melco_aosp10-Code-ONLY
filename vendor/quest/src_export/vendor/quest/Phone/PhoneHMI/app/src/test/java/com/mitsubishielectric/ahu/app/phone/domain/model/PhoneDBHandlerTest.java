/**
 * @file      PhoneDBHandlerTest.java
 * @brief     Test class for Device details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief This class is a test class used to get the datas from the database.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class PhoneDBHandlerTest {

    /**
     * Instance of Cursor
     */
    @Mock
    private Cursor mCursor;

    /**
     * Context variable to get the current context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of content resolver
     */
    @Mock
    private ContentResolver mContentResolver;

    /**
     * DBHandler instance of Phone
     */
    @InjectMocks
    PhoneDbHandler mPhoneDBHandler;

    /**
     * @brief Test function used to get phone DBHandler object.
     *
     */
    public PhoneDBHandlerTest() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to called to get the paired device name.
     */
    @Test
    public void getPairedDeviceName() throws Exception {
        String uri = "content://" + PhoneConstants.DB_AUTHORITY + "/" + PhoneConstants.DB_PATH;
        Mockito.when(mContext.getContentResolver()).thenReturn(mContentResolver);
        Mockito.when(mContext.getContentResolver().query(Uri.parse(uri), null,
                null, null, null)).thenReturn(mCursor);
        mPhoneDBHandler.getPairedDeviceName(mContext);
    }

}