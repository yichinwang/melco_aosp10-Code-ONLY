/**
 * @file CommonTouchListener.java
 * @brief This file contains implementation of abstract class Touch listener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author Sanal
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Iterator;
import java.util.Locale;
import java.util.Stack;

public class PopupLifeCycleManager {

    /**
     * Member variable for keeping the instance of FotaAudioModeManager.
     */
    private static PopupLifeCycleManager sPopupLifeCycleManagerInstance;

    /**
     *  Member variable to handle the LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     *  Member variable to store instance of  IPopupLifecycleManager.
     */
    private IPopupLifecycleManager mIPopupLifecycleManager;

    /**
     *  stack instance to store the interface instance of IPopupLifecycleManager.
     */
    private Stack<IPopupLifecycleManager> mStack = new Stack<>();

    /**
     *  Member variable to store instance of  current fragment.
     */
    private int mCurrentFragment;

    /**
     * @brief default constructor.
     */
    private PopupLifeCycleManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get the instance of PopupLifeCycleManager
     */
    public static synchronized PopupLifeCycleManager getInstance() {
        TraceLog.entryLog();
        if (sPopupLifeCycleManagerInstance == null) {
            synchronized (PopupLifeCycleManager.class) {
                if (sPopupLifeCycleManagerInstance == null) {
                    sPopupLifeCycleManagerInstance = new PopupLifeCycleManager();
                }
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "PopupLifeCycleManager instance is not null");
        }
        TraceLog.exitLog();
        return sPopupLifeCycleManagerInstance;
    }

    /**
     * @brief Method to register in popup life cycle manager.
     * @param popupLifecycleManager : Instance of IPopupLifecycleManager
     */
    public void register(IPopupLifecycleManager popupLifecycleManager) {
        TraceLog.entryLog();
        mStack.push(popupLifecycleManager);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                String.format("%s has requested to register in PopupLifeCycleManager",
                        popupLifecycleManager.getClass().getName()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Unregister in popup life cycle manager.
     * @param popupLifecycleManager : Instance of IPopupLifecycleManager
     */
    public void unRegister(IPopupLifecycleManager popupLifecycleManager) {
        TraceLog.entryLog();
        if (mStack.isEmpty()) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "STACK IS EMPTY");
            return;
        }
        getBackStackEntries();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                String.format("%s has requested to Unregister from PopupLifeCycleManager",
                        popupLifecycleManager.getClass().getName()));
        IPopupLifecycleManager iPopupLifecycleManager = mStack.pop();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                String.format("%s has been poped out of back stack",
                        iPopupLifecycleManager.getClass().getName()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Unregister in popup life cycle manager. Method for calling unregister from
     *        Non-android classes or classes where listener is not implemented.
     */
    public void unRegister() {
        TraceLog.entryLog();
        if (mStack.isEmpty()) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "STACK IS EMPTY");
            return;
        }
        getBackStackEntries();
        IPopupLifecycleManager iPopupLifecycleManager = mStack.pop();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                String.format("%s has been removed from backstack", iPopupLifecycleManager.getClass().getName()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify view change.
     * @param visibility : visibility change of the view.
     */
    public void notifyViewChange(int visibility) {
        TraceLog.entryLog();
        if (!mStack.isEmpty()) {
            mIPopupLifecycleManager = mStack.peek();
            if (mIPopupLifecycleManager != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                    String.format(Locale.ENGLISH, mIPopupLifecycleManager.getClass().getName(), visibility));
                if (visibility == MediaConstants.View.DISAPPEARING) {
                    mIPopupLifecycleManager.onViewPaused();
                } else if (visibility == MediaConstants.View.APPEARING) {
                    mIPopupLifecycleManager.onViewLoaded();
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid visibility configuration");
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mIPopupLifecycleManager is NULL");
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PPLCM_STACK_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to the back stack entry
     */
    public IPopupLifecycleManager getBackStackEntry() {
        return mStack.peek();
    }

    /**
     * @brief Method to the back stack size
     * @return  returns the size of the stack.
     */
    public int getBackStackSize() {
        return mStack.size();
    }

    /**
     * @brief Method to the back stack entry
     */
    public void getBackStackEntries() {
        if (mStack.isEmpty()) {
            return;
        }
        int backStackSize = getBackStackSize();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "BackStack size" + backStackSize);
        Iterator value = mStack.iterator();
        if (value != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Back stack enteries");
            while (value.hasNext()) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "stack position :" + mStack.indexOf(value) + "element" + value.next());
            }
        }
    }

    /**
     * @brief Fragment id interface
     */
    public @interface FragmentId {
        int OTHERS = 0;
        int SIRIUSXM_NOTIFICATION_FRAG = 1;
        int SIRIUSXM_SPORTS_NOTIFICATION_FRAG = 2;
        int SIRIUSXM_SPORTS_LEAGUE_FRAG = 3;
        int SIRIUSXM_SPORTS_TEAM_FRAG = 4;
        int SIRIUSXM_ARTIST_SONG = 5;
        int SIRIUSXM_EMPTY_ARTIST_SONG = 6;
        int SIRIUSXM_SETTING_FRAGMENT = 7;
        int SIRIUSXM_CONFIRMATION_FRAGMENT = 8;
    }

    /**
     * @brief Method to get current fragment
     */
    public int getCurrentFragment() {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "current fragment is -->" + mCurrentFragment);
        return mCurrentFragment;
    }

    /**
     * @brief Method to set current fragment
     */
    public void setCurrentFragment(int currentFragment) {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updating current fragment with -->" + currentFragment);
        this.mCurrentFragment = currentFragment;
    }
}
