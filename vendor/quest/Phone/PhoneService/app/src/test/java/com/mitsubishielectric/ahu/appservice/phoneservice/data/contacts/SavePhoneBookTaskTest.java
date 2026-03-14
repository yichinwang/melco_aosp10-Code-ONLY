/**
 * @file        SavePhoneBookTaskTest.java
 * @brief       Class used to test save contacts.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;


import android.os.Bundle;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Class used to test SavePhoneBookTask.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EncryptionUtils.class, DecryptContactTask.class})
public class SavePhoneBookTaskTest {

    @InjectMocks
    SavePhoneBookTask mSavePhoneBookTask;

    /**
     * Instance of List<ContactEntry>;
     */
    List<ContactEntry> mCurrentList;

    /**
     * Instance of  List<ContactEntry>;
     */
    List<ContactEntry> mCachedList;

    /**
     * Instance of  Bundle[]
     */
    private Bundle[] mBundleArray = new Bundle[1];

    /**
     * Instance of  ContactEntry
     */
    @Mock
    ContactEntry mContactEntry;

    public SavePhoneBookTaskTest() {
        MockitoAnnotations.initMocks(this);

    }

    /**
     * @brief Method to test doInBackground.
     */
    @Test
    public void test_doInBackground() {
        Bundle bundle = new Bundle();
        bundle.putString(PhoneServiceConstants.ContactBundle.DEVICE_ID, "accountName");
        ArrayList<ContactEntry> contactEntryList = new ArrayList<>();
        contactEntryList.add(new ContactEntry());
        /*bundle.putParcelableArrayList(PhoneServiceConstants.ContactBundle.PHONEBOOK_LIST,
                contactEntryList);*/
        mBundleArray[0] = bundle;
        mSavePhoneBookTask.doInBackground(mBundleArray);
    }

    /**
     * @brief Method to test processPhonebookToInsert.
     */
    @Test
    public void test_processPhonebookToInsert() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mSavePhoneBookTask.getClass()
                .getDeclaredMethod("processPhonebookToInsert", String.class, List.class, List.class);
        privateMethod.setAccessible(true);
        mCurrentList = new ArrayList<>();
        mCurrentList.add(mContactEntry);
        mCachedList = new ArrayList<>();
        mCachedList.add(mContactEntry);

        privateMethod.invoke(mSavePhoneBookTask, "abc", mCurrentList, mCachedList);
    }

    /**
     * @brief Method to test OnPostExecute.
     */
    @Test
    public void test_onPostExecute() throws Exception {
        mSavePhoneBookTask.onPostExecute(null);
    }

    /**
     * @brief Method to test OnPostExecute with bundle.
     */
    @Test
    public void test_onPostExecute_withBundle() throws Exception {
        Bundle bundle = new Bundle();
        Field field = SavePhoneBookTask.class.getDeclaredField("mListener");
        field.setAccessible(true);
        ISaveContactsTaskEventListener mListener = mock(ISaveContactsTaskEventListener.class);
        field.set(mSavePhoneBookTask, mListener);
        Field field1 = SavePhoneBookTask.class.getDeclaredField("mListToInsert");
        field1.setAccessible(true);
        List<ContactEntry> mListToInsert = mock(List.class);
        field1.set(mSavePhoneBookTask, mListToInsert);
        when(mListToInsert.size()).thenReturn(1);
        mSavePhoneBookTask.onPostExecute(bundle);
    }

}