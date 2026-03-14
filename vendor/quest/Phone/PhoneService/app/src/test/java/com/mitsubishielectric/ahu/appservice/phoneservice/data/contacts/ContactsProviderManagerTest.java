/**
 * @file      ContactsProviderManagerTest.java
 * @brief     Test class for ContactsProviderManager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.BuildConfig;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts.ContactsProviderManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import org.apache.tools.ant.taskdefs.Length;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoRule;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants.TAG;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief This class used for testing the methods in ContactsProviderManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
//@PrepareForTest(ContactsProviderManager.class)
public class ContactsProviderManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of ContactsObserver class.
     */

    private ContactsProviderManager mContactsProviderManager;

    /**
     * Instance of Context class.
     */
    @Mock
    public Context mContext;

    /**
     * Instance of ContactsContract.Data
     */
    @Mock
    private ContactsContract.Data mContractData;

    /**
     * Instance of Uri
     */
    @Mock
    private Uri mUri;

    /**
     * Instance of ContactData
     */
    @Mock
    private Cursor mCursor;

    /**
     * Instance of ContactsProviderManager
     */
    @Mock
    ContactsProviderManager sInstance;

    /**
     * Instance of IContactsDownloadEventListener
     */
    @Mock
    IContactsDownloadEventListener mListener;

    /**
     * Hashmap instance to store retry counts against device
     */
    private HashMap<String, Integer> mRetryCountMap;

    /**
     * List of device addresses to identify the updating status
     */
    private List<String> mUpdatingDeviceList;

    /**
     * Hashmap to store download complete events fired from devices
     */
    private HashMap<String, Integer> mDownloadCountMap;

    /**
     * Hashmap instance to store last fetch contact id against the connected devices
     */

    private HashMap<String, Integer> mLastFetchContactIdMap;

    /**
     * Hashmap instance to store list contacts against device
     */
    private HashMap<String, List<ContactEntry>> mContactEntryMap;

    /**
     * List of device addresses to identify the updating status
     */
    ArrayList<Integer> imageList = new ArrayList<>();

    /**
     * Instance of PhoneServiceManager
     */
    @Mock
    PhoneServiceManager mPhoneServiceManager;

    /**
     * Instance of ContactEntry
     */
    @Mock
    ContactEntry mContactEntry;

    /**
     * Instance of  DeviceData
     */

    private DeviceData mDeviceData;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Device name for testing
     */
    private final String mDeviceName = "Melco Device";

    /**
     * Device address for testing
     */
    private final String mDeviceAddress = "00:11:22";

    /**
     * Connection Manager Id for testing
     */
    private int mConnectionManagerId = 9;

    /**
     *  Represent the image list.
     */
    private ArrayList<Integer> mImageList;

    /**
     *  Represent the contact list.
     */
    private List<ContactEntry> mContactList = new ArrayList<>();

    /**
     *  Represent the contactImage.
     */
    private byte[] mContactImage = null;

    /**
     * @brief Private Method used to initialize the data members in ContactsProviderManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception{
        Field privateField = mContactsProviderManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mContactsProviderManager, value);

    }

    /**
     * @brief Method that run before @Test method.
     */

    @Before
    public void setUp() throws Exception {
        Application application = RuntimeEnvironment.application;
        sInstance = ContactsProviderManager.getInstance(mContext, mListener);
        mContext = application.getApplicationContext();
        mContactsProviderManager = new ContactsProviderManager
                (mContext);
        mContactEntry = new ContactEntry();
        setPrivateField("mContext", mContext);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId(mDeviceId);
        mDeviceData.setConnectionManagerDevId(mConnectionManagerId);
        mContactEntryMap = new HashMap<>();
        setPrivateField("mContactEntryMap", mContactEntryMap);
        mUpdatingDeviceList = new ArrayList<>();
        setPrivateField("mUpdatingDeviceList", mUpdatingDeviceList);
        mDownloadCountMap = new HashMap<>();
        setPrivateField("mDownloadCountMap", mDownloadCountMap);
        imageList = new ArrayList<>();
        mImageList = new ArrayList<>();


    }

    @After
    public void tearDownMockito() {
        Mockito.validateMockitoUsage();
    }

    /**
     * @brief Method for testing getContactsCount method with deviceId null.
     */
    @Test
    public void test_getContactsCount_deviceIdNull() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Assert.assertEquals(0, mContactsProviderManager.getContactsCount(null));
    }

    /**
     * @brief Method for testing fetchContactsFromProvider method.
     */

    @Test
    public void test_fetchContactsFromProvider() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        HashMap<String, Integer> downloadStateMap = mock(HashMap.class);
        when(downloadStateMap.containsKey(mDeviceId)).thenReturn(true);
        when(downloadStateMap.get(mDeviceId)).thenReturn(0xF2);
        setPrivateField("mDownloadStateMap", downloadStateMap);
        IContactsDownloadEventListener listener = mock(IContactsDownloadEventListener.class);
        setPrivateField("mListener", listener);
        mContactsProviderManager.fetchContactsFromProvider(mDeviceId);
    }

    /**
     * @brief Method for testing fetchContactsFromProvider method with stateMap not contains deviceId.
     */

    @Test
    public void test_fetchContactsFromProvider_withDownloadStateMapDeviceId() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        HashMap<String, Integer> downloadStateMap = mock(HashMap.class);
        when(downloadStateMap.containsKey(mDeviceId)).thenReturn(false);
        setPrivateField("mDownloadStateMap", downloadStateMap);
        mContactsProviderManager.fetchContactsFromProvider(mDeviceId);
    }

    /**
     * @brief Method for testing fetchContactsFromProvider method with downloadStateMap get value other.
     */

    @Test
    public void test_fetchContactsFromProvider_withDownloadStateMap() throws Exception {
        Context context = mock(Context.class);
        setPrivateField("mContext", context);
        HashMap<String, Integer> downloadStateMap = mock(HashMap.class);
        when(downloadStateMap.containsKey(mDeviceId)).thenReturn(true);
        when(downloadStateMap.get(mDeviceId)).thenReturn(0);
        setPrivateField("mDownloadStateMap", downloadStateMap);
        mContactsProviderManager.fetchContactsFromProvider(mDeviceId);
    }

    /**
     * @brief Method for testing fetchContactsFromProvider method with deviceId null.
     */
    @Test
    public void test_fetchContactsFromProvider_deviceIdNull() throws Exception {
        String deviceId = null;
        mContactsProviderManager.fetchContactsFromProvider(deviceId);
    }

    /**
     * @brief Test case for test  notifyDownloadStateChanged with download state 0.
     */
    @Test
    public void test_notifyDownloadStateChanged_downloadStateZero() throws Exception {
        mContactsProviderManager.notifyDownloadStateChanged(mDeviceId, 0);
    }

    /**
     * @brief Test case for test  isUpdating
     */
    @Test
    public void test_isUpdating() throws Exception {
        List<String> mUpdatingDeviceList = mock(List.class);
        setPrivateField("mUpdatingDeviceList", mUpdatingDeviceList);
        when(mUpdatingDeviceList.isEmpty()).thenReturn(false);
        when(mUpdatingDeviceList.contains(mDeviceId)).thenReturn(true);
        boolean result = mContactsProviderManager.isUpdating(mDeviceId);
        Assert.assertNotEquals(false, result);
    }

    /**
     * @brief Test case for test  contactsFetchCompleted with phoneBookList null.
     */
    @Test
    public void test_onContactsFetchCompleted_withPhoneBookListnull() throws Exception {
        mImageList = new ArrayList<Integer>();
        IContactsDownloadEventListener mListener = mock(IContactsDownloadEventListener.class);
        setPrivateField("mListener", mListener);
        mContactsProviderManager.onContactsFetchCompleted(mDeviceId, null, 0, mImageList);
    }

    /**
     * @brief Test case for test  updateContactImage
     */
    @Test
    public void test_updateContactImage() throws Exception {
        mContactsProviderManager.updateContactImage(mContactImage, 0);
    }

    /*
     * @brief test case for test getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        ContactsProviderManager result = ContactsProviderManager.getInstance(mContext, mListener);
        Assert.assertEquals(sInstance, result);
    }

    /**
     * @brief Test case for test  notifyPbapProfileStatusChanged
     */
    @Test
    public void test_notifyPbapProfileStatusChanged() throws Exception {
        mContactsProviderManager.notifyPbapProfileStatusChanged(mDeviceId, 2);
        mContactsProviderManager.notifyPbapProfileStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test case for test  notifyPbapProfileStatusChanged with deviceId null
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_deviceIdNull() throws Exception {
        mContactsProviderManager.notifyPbapProfileStatusChanged(null, 0);
    }

    /**
     * @brief Test case for test  notifyPbapProfileStatusChanged with connection status 4
     */
    @Test
    public void test_notifyPbapProfileStatusChanged_connectionStatusFour() throws Exception {
        mContactsProviderManager.notifyPbapProfileStatusChanged(mDeviceId, 4);
    }

    /**
     * @brief Test case for test  getContactEntryList
     */
    @Test
    public void test_getContactEntryList() {
        Assert.assertEquals(mContactList, mContactsProviderManager.getContactEntryList(mDeviceId));
    }
}