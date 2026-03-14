/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DEFAULT_JUDGMENT_STATE_VALUE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DIAGNOSTIC_PERMISSION;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.IS_DDC_ENABLED_BY_DEFAULT;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDCSA_SUBSCRIBE_JUDGMENTLISTENER_NULL;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDCSA_SUBSCRIBE_JUDGMENTTYPE_NULL;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_DISABLE_PERM_DENIED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_ENABLE_PERM_DENIED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_EXCEPTION_CAUGHT;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DISABLE_CALLED_FROM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ENABLE_CALLED_FROM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.GET_JUDGMENT_STATE_CALLED_FROM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.GET_JUDGMENT_STATE_RESPONDED_WITH;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.SUBSCRIBED_LISTENER;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.SUBSCRIBE_CALLED_FROM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.UNSUBSCRIBE_CALLED_FROM;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.UNSUBSCRIBE_LISTENER;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentStateProviderInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentSubscriptionInterface;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IDdControlService;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** IDDControlService binder interface implementation */
public class DdControlServiceAdapter extends IDdControlService.Stub {
    private final JudgmentSubscriptionInterface mJudgmentSubscription;
    private final JudgmentStateProviderInterface mJudgmentStateProvider;
    private final JudgmentDisableInterface mJudgmentDisabler;
    private final Context mContext;
    private final ExecutorService mExecutorService;

    public DdControlServiceAdapter(
            JudgmentSubscriptionInterface judgmentSubscription,
            JudgmentStateProviderInterface judgmentStateProvider,
            JudgmentDisableInterface judgmentDisabler,
            Context context,
            ExecutorService executorService) {
        mJudgmentDisabler =
                Objects.requireNonNull(
                        judgmentDisabler, "DdControlServiceAdapter: judgmentDisabler is null");
        mJudgmentSubscription =
                Objects.requireNonNull(
                        judgmentSubscription,
                        "DdControlServiceAdapter: judgmentSubscription is null");
        mJudgmentStateProvider =
                Objects.requireNonNull(
                        judgmentStateProvider,
                        "DdControlServiceAdapter: judgmentStateProvider is null");
        mContext = Objects.requireNonNull(context, "DdControlServiceAdapter: context is null");
        mExecutorService =
                Objects.requireNonNull(
                        executorService, "DdControlServiceAdapter: executorService is null");
    }

    @Override
    public ERestrictionState getJudgmentState(EJudgmentType judgmentType) throws RemoteException {
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                GET_JUDGMENT_STATE_CALLED_FROM,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + ";\n\tCaller PID: "
                        + Binder.getCallingPid());
        Future<ERestrictionState> future =
                mExecutorService.submit(
                        () -> {
                            ERestrictionState returnValue =
                                    mJudgmentStateProvider.getState(judgmentType);
                            MLog.i(
                                    DDC_SRV_FUNCTION_ID,
                                    GET_JUDGMENT_STATE_RESPONDED_WITH,
                                    returnValue.toString()
                                            + " for judgment "
                                            + judgmentType.toString());
                            return returnValue;
                        });
        ERestrictionState taskResult = DEFAULT_JUDGMENT_STATE_VALUE;
        try {
            taskResult = future.get();
        } catch (Exception e) {
            MLog.e(DDC_SRV_FUNCTION_ID, DDC_EXCEPTION_CAUGHT, e.getMessage());
        }
        return taskResult;
    }

    @Override
    public int subscribe(EJudgmentType judgmentType, IJudgmentListener listener)
            throws RemoteException {
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                SUBSCRIBE_CALLED_FROM,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + ";\n\tCaller PID: "
                        + Binder.getCallingPid());
        Future<Integer> future =
                mExecutorService.submit(
                        () -> {
                            final int retCode;
                            if (judgmentType != null) {
                                if (listener != null) {
                                    final int binderHashCode =
                                            getBinderHashCode(listener.asBinder());
                                    MLog.i(
                                            DDC_SRV_FUNCTION_ID,
                                            SUBSCRIBED_LISTENER,
                                            binderHashCode);
                                    mJudgmentSubscription.subscribe(judgmentType, listener);
                                    listener.onStateChanged(
                                            judgmentType,
                                            mJudgmentStateProvider.getState(judgmentType));
                                    retCode = ERR_SUCCESS;
                                } else {
                                    MLog.w(
                                            DDC_SRV_FUNCTION_ID,
                                            DDCSA_SUBSCRIBE_JUDGMENTLISTENER_NULL);
                                    retCode = ERR_FAILED;
                                }
                            } else {
                                MLog.w(DDC_SRV_FUNCTION_ID, DDCSA_SUBSCRIBE_JUDGMENTTYPE_NULL);
                                retCode = ERR_FAILED;
                            }
                            return retCode;
                        });
        int taskResult = ERR_FAILED;
        try {
            taskResult = future.get().intValue();
        } catch (Exception e) {
            MLog.e(DDC_SRV_FUNCTION_ID, DDC_EXCEPTION_CAUGHT, e.getMessage());
        }
        return taskResult;
    }

    @Override
    public void unsubscribe(EJudgmentType judgmentType, IJudgmentListener listener)
            throws RemoteException {
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                UNSUBSCRIBE_CALLED_FROM,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + ";\n\tCaller PID: "
                        + Binder.getCallingPid());
        final int binderHashCode = getBinderHashCode(listener.asBinder());
        MLog.i(DDC_SRV_FUNCTION_ID, UNSUBSCRIBE_LISTENER, binderHashCode);
        mExecutorService.execute(
                () -> {
                    mJudgmentSubscription.unsubscribe(judgmentType, listener);
                });
    }

    @Override
    public void disable() throws RemoteException {
        if (permissionGranted(Binder.getCallingPid(), Binder.getCallingUid())) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    DISABLE_CALLED_FROM,
                    mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                            + "; Caller PID: "
                            + Binder.getCallingPid());
            mExecutorService.execute(
                    () -> {
                        mJudgmentDisabler.toggleDisable(true);
                    });
        } else {
            MLog.w(
                    DDC_SRV_FUNCTION_ID,
                    DDC_DISABLE_PERM_DENIED,
                    mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                            + "; Caller PID: "
                            + Binder.getCallingPid());
        }
    }

    @Override
    public void enable() throws RemoteException {
        if (permissionGranted(Binder.getCallingPid(), Binder.getCallingUid())) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    ENABLE_CALLED_FROM,
                    mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                            + "; Caller PID: "
                            + Binder.getCallingPid());
            mExecutorService.execute(
                    () -> {
                        mJudgmentDisabler.toggleDisable(false);
                    });
        } else {
            MLog.w(
                    DDC_SRV_FUNCTION_ID,
                    DDC_ENABLE_PERM_DENIED,
                    mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                            + "; Caller PID: "
                            + Binder.getCallingPid());
        }
    }

    @Override
    public boolean isDdControlEnabled() throws RemoteException {
        Future<Boolean> future =
                mExecutorService.submit(
                        () -> {
                            return mJudgmentDisabler.isDdControlEnabled();
                        });
        try {
            return future.get().booleanValue();
        } catch (Exception e) {
            MLog.e(DDC_SRV_FUNCTION_ID, DDC_EXCEPTION_CAUGHT, e.getMessage());
        }
        return IS_DDC_ENABLED_BY_DEFAULT;
    }

    private int getBinderHashCode(IBinder binder) {
        return binder == null ? 0 : binder.hashCode();
    }

    private boolean permissionGranted(int pid, int uid) {
        return mContext.checkPermission(DIAGNOSTIC_PERMISSION, pid, uid)
                == PackageManager.PERMISSION_GRANTED;
    }
}
