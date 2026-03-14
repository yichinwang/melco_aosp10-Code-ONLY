/**
 * @file        RecentsListObserverTest.java
 * @brief       Test class used for testing RecentsListObserver class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.content.Context;
import android.content.CursorLoader;
import android.content.Loader;
import android.database.Cursor;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

/**
 * @brief Class used for testing recent list status change.
 */
@RunWith(MockitoJUnitRunner.class)
public class RecentsListObserverTest {

    /**
     * Instance of RecentsListObserver class.
     */
    private RecentsListObserver mRecentsListObserver;

    /**
     * Instance of context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of IChangeListener class.
     */
    @Mock
    private RecentsListObserver.IChangeListener mListener;

    /**
     * Instance of CursorLoader class
     */
    @Mock
    private CursorLoader mCallLogCursorLoader;

    /**
     * Instance of Loader class.
     */
    @Mock
    private Loader<Cursor> mLoader;

    /**
     * Instance of Cursor class.
     */
    @Mock
    private Cursor mData;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        mRecentsListObserver = new RecentsListObserver(mContext, mListener);
    }

    /**
     * @brief Method to test recent list fetch completion status.
     */
    @Test
    public void test_onLoadComplete_withValue() {
        mRecentsListObserver.onLoadComplete(mLoader, mData);
    }

    /**
     * @brief Method to test recent list fetch completion status.
     */
    @Test
    public void test_onLoadComplete_withNull()
    {
        mLoader = null;
        mData = null;
        mRecentsListObserver.onLoadComplete(mLoader, mData);
    }

    /**
     * @brief Method to test resetting of loader.
     */
    @Test
    public void test_resetRecentLoader() {
        mRecentsListObserver.resetRecentLoader();
    }

    /**
     * @brief Method to test StartRecentObserver.
     */
    @Test
    public void test_startRecentObserver() throws Exception {
        mRecentsListObserver.startRecentObserver();
    }
    /**
     * @brief Method to test OnLoadComplete.
     */
    @Test
    public void test_onLoadComplete() throws Exception {
        mRecentsListObserver.onLoadComplete(null, null);
    }

}