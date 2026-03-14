package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.featuresetservice;

import android.content.ComponentName;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief PersonalAccountFssManager class creates a connection with FSS service class.
 */
public class PersonalAccountFssManager implements ServiceConnection {

    /**
     * Instance variable for PersonalAccountFSSManager.
     */
    private static PersonalAccountFssManager sInstance;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the instance on IFeatureSetService.
     */
    private IFeatureSetService mIFeatureSetService = null;

    /**
     * @brief PersonalAccountFSSManager default constructor
     */
    private PersonalAccountFssManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of PersonalAccountFSSManager.
     * @return Instance of PersonalAccountFSSManager.
     */
    public static PersonalAccountFssManager getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountFssManager();
        }
        return sInstance;
    }

    /**
     * @brief Method to Bind with Feature Set Service through intent.
     * @param context : Context.
     */
    public void bindFeatureSetService(Context context) {
        this.mContext = context;
        Intent featureSetServiceIntent = new Intent();
        featureSetServiceIntent.setClassName(
                PersonalAccountServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME,
                PersonalAccountServiceConstants.FEATURE_SET_SERVICE_PACKAGE_NAME
                        + PersonalAccountServiceConstants.FEATURE_SET_SERVICE_CLASS_NAME);
        if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_FSS_MANAGER_BINDING_FSS_SRV_SUCCESS,
                    "FeatureSet Service binding successful");
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_FSS_MANAGER_BINDING_FSS_SRV_FAILED,
                    "FeatureSet Service binding failed");
        }
    }

    /**
     * @brief Method is called when the the FSS service is connected.
     * @param name    : Component Name.
     * @param service : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (service != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_FSS_MANAGER_ON_SERVICE_CONNECT_SERVICE_NOT_NULL);
            mIFeatureSetService = IFeatureSetService.Stub.asInterface(service);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_FSS_MANAGER_ON_SERVICE_CONNECT_SERVICE_NULL);
        }
    }

    /**
     * @brief Method is called when the FSS service is disconnected.
     * @param name : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mIFeatureSetService = null;
        if (mContext != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_FSS_MANAGER_ON_SERVICE_DISCONNECT_CONTEXT_NOT_NULL);
            bindFeatureSetService(mContext);
        }
    }

    /**
     * @brief API Method used to fetch data from FSS service.
     * @param featureId : feature id to be sent to FSS service
     * @return boolean : Return true if feature is available else return false.
     */
    public boolean isFeatureAvailable(int featureId) {
        boolean isFeatureAvailable = false;
        try {
            if (mIFeatureSetService != null) {
                isFeatureAvailable = mIFeatureSetService.isAvailable(featureId);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_FSS_MANAGER_FSS_CALLBACK_NULL,
                        "isFeatureAvailable() null listener");
            }
        } catch (RemoteException e) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_FSS_MANAGER_SET_STATUS_EXCEPTION,
                    e.getMessage());
        }
        return isFeatureAvailable;
    }
}
