/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ProjectionAvailableManager.java
/// @brief    Projection Available Manager.
/// @details  Projection function (WiredCP/WiredAA/WirelessCP/WirelessAA/CL) can enable Manager.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME                DESCRIPTION
/// 2019-02-11          xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Vector;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * Projection Available Manager.
 */
public class ProjectionAvailableManager {

    /**
     * TAG.
     */
    private static final String TAG = "ProjectionAvailableManager";

    /**
     * The file save path.
     */
    private static final String BEAN_FILE_SAVE_PATH = "/data/data/com.mitsubishielectric.ahu.appservice.smartprojection/";

    /**
     * The wire Android auto enable flag 0x00000001.
     */
    public static final int WIRE_AAP_ENABLE = 1;

    /**
     * The wireless Android auto enable flag 0x00000010.
     */
    public static final int WIRELESS_AAP_ENABLE = 2;

    /**
     * The wire Carplay enable flag 0x00000100.
     */
    public static final int WIRE_CP_ENABLE = 4;

    /**
     * The wireless Carplay enable flag 0x00001000.
     */
    public static final int WIRELESS_CP_ENABLE = 8;

    /**
     * The wire CarLife enable flag 0x00010000.
     */
    public static final int WIRE_CL_ENABLE = 16;

    /**
     * The wire iPod enable flag 0x00100000.
     */
    public static final int WIRE_IPOD_ENABLE = 32;

    /**
     * ProjectionAvailableManager singleton object.
     */
    private static ProjectionAvailableManager mInstance = null;

    /**
     * The list of ConfigUpdateListener.
     */
    private List<ConfigUpdateListener> mListenerList = null;

    /**
     * The projection bean.
     */
    private ProjectionBean mProjectionBean = null;

    /**
     * Get the method of the singleton object. For thread safety, so it needs to
     * be synchronized.
     *
     * @return ProjectionAvailableManager
     */
    public static synchronized ProjectionAvailableManager getInstance() {
        if (mInstance == null) {
            mInstance = new ProjectionAvailableManager();
        }
        return mInstance;
    }

    /**
     * ProjectionAvailableManager Constructor, Because it is a singleton, it is
     * a private method.
     */
    private ProjectionAvailableManager() {
        readProjectionBean();
        mListenerList = new Vector<ConfigUpdateListener>();
    }

    /**
     * Check the wire Android auto enable.
     *
     * @return true enable, false disable.
     */
    public boolean isAapWireEnable() {
        return mProjectionBean.isAapWireEnable();
    }

    /**
     * Check the wireless Android auto enable.
     *
     * @return true enable, false disable.
     */
    public boolean isAapWirelessEnable() {
        return mProjectionBean.isAapWirelessEnable();
    }

    /**
     * Check the wire Carplay enable.
     *
     * @return true enable, false disable.
     */
    public boolean isCpWireEnable() {
        return mProjectionBean.isCpWireEnable();
    }

    /**
     * Check the wireless Carplay enable.
     *
     * @return true enable, false disable.
     */
    public boolean isCpWirelessEnable() {
        return mProjectionBean.isCpWirelessEnable();
    }

    /**
     * Check the wire CarLife enable.
     *
     * @return true enable, false disable.
     */
    public boolean isClWireEnable() {
        return mProjectionBean.isClWireEnable();
    }

    /**
     * Check the wire iPod enable.
     *
     * @return true enable, false disable.
     */
    public boolean isIpodEnable() {
        return mProjectionBean.isIpodEnable();
    }

    /**
     * Read configuration information from a file.
     *
     * @return ProjectionBean
     */
    @SuppressWarnings("resource")
    private void readProjectionBean() {
        FileInputStream fin = null;
        ObjectInputStream in = null;
        try {
            File file = new File(BEAN_FILE_SAVE_PATH + TAG);
            if (file.exists()) {
                fin = new FileInputStream(file);
                in = new ObjectInputStream(fin);
                mProjectionBean = (ProjectionBean) in.readObject();
                LogUtil.info(TAG, "readProjectionBean:" + mProjectionBean.toString());
            } else {
                LogUtil.info(TAG, "readProjectionBean file not exist!");
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } catch (ClassNotFoundException ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (in != null) {
                    in.close();
                    in = null;
                }
            } catch (IOException ex) {
                LogUtil.info(TAG, "readProjectionBean finally in IOException:"
                    + ex.toString());
                ex.printStackTrace();
            }
            try {
                if (fin != null) {
                    fin.close();
                    fin = null;
                }
            } catch (IOException ex) {
                LogUtil.info(TAG, "readProjectionBean finally fin IOException:"
                    + ex.toString());
                ex.printStackTrace();
            }
        }
        if (mProjectionBean == null) {
            mProjectionBean = new ProjectionBean();
            LogUtil.info(TAG, "readProjectionBean first time read!");
        }
    }

    /**
     * Save the configuration file to a file.
     */
    private void saveConfig() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(new File(BEAN_FILE_SAVE_PATH + TAG)))) {
            out.writeObject(mProjectionBean);
            LogUtil.info(TAG, "saveConfig:" + mProjectionBean.toString());
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Update configuration.
     *
     * @param projectionMode
     *            projectionMode
     */
    public static void updateConfig(int projectionMode) {
        if (mInstance != null) {
            mInstance.update(projectionMode);
            LogUtil.info(TAG, "updateConfig:" + mInstance.toString());
        }
    }

    /**
     * Update configuration.
     *
     * @param projectionMode
     *            projectionMode
     */
    void update(int projectionMode) {
        boolean configChanged = false;
        boolean temp = false;
        if ((projectionMode & WIRE_AAP_ENABLE) == WIRE_AAP_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isAapWireEnable()) {
            mProjectionBean.setAapWireEnable(temp);
            configChanged = true;
        }
        if ((projectionMode & WIRELESS_AAP_ENABLE) == WIRELESS_AAP_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isAapWirelessEnable()) {
            mProjectionBean.setAapWirelessEnable(temp);
            configChanged = true;
        }
        if ((projectionMode & WIRE_CP_ENABLE) == WIRE_CP_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isCpWireEnable()) {
            mProjectionBean.setCpWireEnable(temp);
            configChanged = true;
        }
        if ((projectionMode & WIRELESS_CP_ENABLE) == WIRELESS_CP_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isCpWirelessEnable()) {
            mProjectionBean.setCpWirelessEnable(temp);
            configChanged = true;
        }
        if ((projectionMode & WIRE_CL_ENABLE) == WIRE_CL_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isClWireEnable()) {
            mProjectionBean.setClWireEnable(temp);
            configChanged = true;
        }
        if ((projectionMode & WIRE_IPOD_ENABLE) == WIRE_IPOD_ENABLE) {
            temp = true;
        } else {
            temp = false;
        }
        if (temp != mProjectionBean.isIpodEnable()) {
            mProjectionBean.setIpodEnable(temp);
            configChanged = true;
        }
        if (configChanged) {
            onConfigChanged();
            saveConfig();
        }
        onUpdateConfigFinish();
    }

    /**
     * Add a callback listener.
     *
     * @param listener
     *            listener
     */
    public void addListener(ConfigUpdateListener listener) {
        if (mListenerList != null && listener != null) {
            mListenerList.add(listener);
        }
    }

    /**
     * Remove a callback listener.
     *
     * @param listener
     *            listener
     */
    public void removeModelListener(ConfigUpdateListener listener) {
        if (mListenerList != null && !mListenerList.isEmpty() && listener != null
                && mListenerList.contains(listener)) {
            mListenerList.remove(listener);
        }
    }

    /**
     * Callback when the config Changed.
     */
    private void onConfigChanged() {
        if (mListenerList != null && !mListenerList.isEmpty()) {
            for (ConfigUpdateListener listener : mListenerList) {
                listener.onConfigChanged();
            }
        }
    }

    /**
     * Callback when the config finish.
     */
    private void onUpdateConfigFinish() {
        if (mListenerList != null && !mListenerList.isEmpty()) {
            for (ConfigUpdateListener listener : mListenerList) {
                listener.onUpdateConfigFinish();
            }
        }
    }

    /**
     * The listener of the config Changed.
     */
    public interface ConfigUpdateListener {

        /**
         * Callback when the config Changed.
         */
        void onConfigChanged();

        /**
         * Callback when update config finish.
         */
        void onUpdateConfigFinish();
    }
}
