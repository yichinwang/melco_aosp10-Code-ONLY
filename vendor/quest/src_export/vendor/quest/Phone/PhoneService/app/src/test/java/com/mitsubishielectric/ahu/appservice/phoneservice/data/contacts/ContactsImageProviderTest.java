/**
 * @file      ContactsImageProviderTest.java
 * @brief     Test class for testing ContactsImageProvider.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.net.Uri;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsDbHelper;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsImageProvider;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief Test class for testing contact image.
 */
@RunWith(MockitoJUnitRunner.class)
public class ContactsImageProviderTest {

    /**
     * Instance of ContactsImageProvider.
     */
    @InjectMocks
    private ContactsImageProvider mContactsImageProvider;

    /**
     * Instance of ContactsDbHelper.
     */
    @Mock
    private ContactsDbHelper mContactsDb;

    /**
     * Represents the contact image fetch query.
     */
    private String mContactImageFetchQuery = "%s = '%s' AND %s IS NOT NULL";

    /**
     * Represents the contact image mUrl path.
     */
    private String mContactImageUrlPath = "content://";

    /**
     * Represents the slash symbol.
     */
    private String mSlashSymbol = "/";

    /**
     * Represents the Url.
     */
    private String mUrl;

    /**
     * Represents contact image Uri.
     */
    private Uri mUriContactImage;

    /**
     * Represents the contact id.
     */
    private int mContactId;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        mContactId = 1234;
        mUrl = mContactImageUrlPath + PhoneConstants.CONTACTS_IMAGE_PROVIDER_AUTHORITY
                + mSlashSymbol + PhoneConstants.CONTACTS_IMAGE_PROVIDER_CONTENT_PATH;
        mUriContactImage = Uri.parse(mUrl);
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method invoked on creation.
     */
    @Test
    public void test_onCreate() {
        mContactsImageProvider.onCreate();
    }

    /**
     * @brief Method used for querying contact image provider data.
     */
    @Test
    public void test_query() {

        String selection = String.format(mContactImageFetchQuery, PhoneConstants.DataColumn.RAW_CONTACT_ID,
                mContactId, PhoneConstants.DataColumn.DATA15);
        String[] projection = {PhoneConstants.DataColumn.DATA15};
        assertEquals(null, mContactsImageProvider.query(mUriContactImage, projection, selection,null,
                null));
    }

    /**
     * @brief Method used for querying contact image provider data.
     */
    @Test
    public void test_getType() {
        assertEquals(PhoneConstants.CONTACTS_CURSOR + PhoneConstants.CONTACTS_IMAGE_PROVIDER_AUTHORITY
                + PhoneConstants.DOT_SYMBOL + PhoneConstants.CONTACTS_IMAGE_PROVIDER_CONTENT_PATH,
                mContactsImageProvider.getType(mUriContactImage));
    }

    /**
     * @brief Method used for testing insertion values.
     */
    @Test
    public void test_insert() {
        assertEquals(null, mContactsImageProvider.insert(mUriContactImage, null));
    }

    /**
     * @brief Method used for testing deletion values.
     */
    @Test
    public void test_delete() {
        assertEquals(PhoneServiceConstants.COUNT_ZERO, mContactsImageProvider.delete(mUriContactImage, null,
                null));
    }

    /**
     * @brief Method used for testing updation values.
     */
    @Test
    public void test_update() {
        assertEquals(PhoneServiceConstants.COUNT_ZERO, mContactsImageProvider.update(mUriContactImage, null,
                null, null));
    }
}