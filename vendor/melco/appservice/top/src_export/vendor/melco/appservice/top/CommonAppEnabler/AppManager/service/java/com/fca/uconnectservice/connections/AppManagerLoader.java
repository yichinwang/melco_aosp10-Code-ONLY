/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.esm.EsmConnection;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceConnection;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.ism.IsmServiceConnection;
import com.fca.uconnectservice.connections.personalaccount.PersonalAccountConnection;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControlServiceConnection;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.tbmfota.TbmFotaServiceConnection;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.connections.variantinfo.VariantInfoConnection;
import com.fca.uconnectservice.launcher.Launcher;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.util.Objects;

public final class AppManagerLoader {

    /** An early loading singleton */
    public static final AppManagerLoader INSTANCE = new AppManagerLoader();

    private AppManagerLoader() {
    }

    public static AppManagerLoader getInstance() {
        return INSTANCE;
    }

    private Context mContext;

    private VariantInfoConnection mVariantInfoConnection;

    /**
     * Constant indicates the value has not obtained.
     * The value -99 is out of range CAE constants.
     *
     * @see #mTBMPresent
     */
    public final static int PROPERTY_NOT_SUPPORTED_VALUE = -99;

    private final String PKG_FCA_CAR_SERVICE =
       "com.mitsubishielectric.ahu.appservice.fcacarservice";
    private final String CLS_FCA_CAR_SERVICE =
       PKG_FCA_CAR_SERVICE +".LidDataProviderService";
    private final String PKG_FCA_TBM_CONTROL_SERVICE =
       "com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice";
    private final String CLS_FCA_TBM_CONTROL_SERVICE =
       PKG_FCA_TBM_CONTROL_SERVICE +".FcaTbmControlService";

    private final String PKG_TBM_FOTA_SERVICE =
       "com.mitsubishielectric.ahu.appservice.tbmfotaservice";

    private final String CLS_TBM_FOTA_SERVICE =
       PKG_TBM_FOTA_SERVICE + ".TBMFotaService";

    private boolean mESMServiceBound;
    private boolean mISMServiceBound;
    private boolean mTbmControlServiceBound;
    private boolean mFcaCarServiceBound;
    private boolean mTBMFotaServiceBound;
    private boolean mPersonalAccontServiceBound;

    public void init() {
        mContext = AppManagerService.getContext();
        bindTbmControlService(mContext);
        bindVariantInfoService(mContext);
        bindFcaCarService(mContext);
        bindPersonalAccontService(mContext);
        bindToEsm(mContext);
        bindToIsm(mContext);
    }

    /**
     * Function implements connection with InfortaimentStateManager.
     * After successful connection, function sends Shutdown timer
     * request On or Shutdown timer request Off
     *
     * @param context for binding the service
     */
    private boolean bindToIsm(final Context context) {
        final Intent ismBindIntent = new Intent();
        ismBindIntent.setClassName(Const.ISM_PACKAGE, Const.ISM_SERVICE);
        final ServiceConnection ismConnection = IsmServiceConnection.getInstance();
        try {
            mISMServiceBound = context.bindService(ismBindIntent, ismConnection,
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_ISM_RESULT,
                    Boolean.compare(mISMServiceBound, false));
        } catch (final SecurityException e) {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_ISM_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        return mISMServiceBound;
    }

    private boolean bindToEsm(final Context context) {
        final Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        final ServiceConnection connection = EsmConnection.getInstance();
        try {
            mESMServiceBound = context.bindService(intent, connection,
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_ESM_RESULT,
                    Boolean.compare(mESMServiceBound, false));
        }
        catch (final SecurityException e) {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_ESM_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        return mESMServiceBound;
    }

    private boolean bindFcaCarService(final Context context) {
        final Intent intent = new Intent();
        intent.setComponent(new ComponentName(PKG_FCA_CAR_SERVICE, CLS_FCA_CAR_SERVICE));
        try {
            mFcaCarServiceBound = context.bindService(intent,
                    FcaCarServiceConnection.getInstance(),
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_CAR_SERVICE_RESULT,
                    Boolean.compare(mFcaCarServiceBound, false));
        } catch (final SecurityException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_CAR_SERVICE_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        return mFcaCarServiceBound;
    }

    public boolean bindTbmControlService(final Context context) {
        final Intent intent = new Intent();
        intent.setComponent(new ComponentName(PKG_FCA_TBM_CONTROL_SERVICE,
                CLS_FCA_TBM_CONTROL_SERVICE));
        try {
            mTbmControlServiceBound = context.bindService(intent,
                    TbmControlServiceConnection.getInstance(),
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_TBM_RESULT,
                    Boolean.compare(mTbmControlServiceBound, false));
        } catch (final SecurityException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_TBM_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        return mTbmControlServiceBound;
    }

    public void bindVariantInfoService(final Context context) {
        mVariantInfoConnection = new VariantInfoConnection(context);
        mVariantInfoConnection.connect();
    }

    public boolean bindTBMFotaService(final Context context) {
        final Intent intent = new Intent();
        intent.setComponent(new ComponentName(PKG_TBM_FOTA_SERVICE, CLS_TBM_FOTA_SERVICE));
        try {
            mTBMFotaServiceBound = context.bindService(intent,
                    TbmFotaServiceConnection.getInstance(),
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_TBM_FOTA_RESULT,
                    Boolean.compare(mTBMFotaServiceBound, false));
        } catch (final SecurityException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_FOTA_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
        return mTBMFotaServiceBound;
    }

    private boolean bindPersonalAccontService(final Context context) {
        final Intent intent = new Intent();
        intent.putExtra(
            PersonalAccountListenerConstants.BINDER_TYPE,
            PersonalAccountListenerConstants.BINDER_PERSONAL_ACCOUNT_HMI_TYPE);
        intent.setClassName(PersonalAccountListenerConstants
                .PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        try {
            mPersonalAccontServiceBound = context.bindService(intent,
                    PersonalAccountConnection.getInstance(),
                    Context.BIND_AUTO_CREATE);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_PAS_RESULT,
                    Boolean.compare(mPersonalAccontServiceBound, false));
        } catch (final SecurityException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_BIND_PAS_SECURITY_EXCEPTION,
                    Objects.toString(e.getMessage()));

        }
        return mPersonalAccontServiceBound;
    }

    private boolean lunched = false;

    public void launch(){
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AML_LAUNCHING);
        boolean fcaCarService = new FcaCarServiceManager().isConnected();
        boolean tbmController = new TbmControllerManager().isConnected();
        boolean variantInfo = VarianInfoManager.getInstance().isConnected();
        boolean vehicleConfig = VehicleConfigManagerAdapter.getInstance().isAdapterInitialized();
        if (variantInfo && tbmController && fcaCarService && vehicleConfig && !lunched) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AML_LAUNCHED);
            lunched = true;
            ApplicationManager.getInstance().initEmptyList();
            new Launcher().bootComleteTask();
            bindTBMFotaService(mContext);
        }
    }

    public void terminate(){
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_AML_TERMINATE);
        if (mESMServiceBound) {
            mESMServiceBound = false;
            mContext.unbindService(EsmConnection.getInstance());
        }
        if (mISMServiceBound) {
            mISMServiceBound = false;
            mContext.unbindService(IsmServiceConnection.getInstance());
        }
        if (mVariantInfoConnection != null){
            mVariantInfoConnection.disconnect();
        }
        if(mTbmControlServiceBound){
            mTbmControlServiceBound = false;
            mContext.unbindService(TbmControlServiceConnection.getInstance());
        }
        if(mFcaCarServiceBound){
            mFcaCarServiceBound = false;
            mContext.unbindService(FcaCarServiceConnection.getInstance());
        }
        if(mTBMFotaServiceBound){
            mTBMFotaServiceBound = false;
            mContext.unbindService(TbmFotaServiceConnection.getInstance());
        }
        if (mPersonalAccontServiceBound) {
            mPersonalAccontServiceBound = false;
            mContext.unbindService(PersonalAccountConnection.getInstance());
        }
    }

}
