/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.genresolver;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.EGeneration;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Class encapsulates the logic of dynamic definition of the current Generation based on
 * the PROXI keys. Dynamic is used mostly in terms that it does not duplicate the source code
 * to distinguish implementation differences. It is possible that the real Generation may not be
 * defined on the moment of the request (in this case the default Generation will be
 * defined/returned and on time of the real Generation detection the callback
 * {@link IGenResolver.IGenSwitchCallback} will be triggered).
 */
public class DynamicGenResolver implements IGenResolver {
    private static final EGeneration DEF_GEN = EGeneration.GEN4;
    private final Object LOCK = new Object();
    private final VehicleConfigManagerAdapter mVcm;
    private final IGenSwitchCallback mCallback;
    private AtomicReference<EGeneration> mGen = new AtomicReference<>(null);
    private CompletableResponse<ECanArchi> mCanArchi = null;
    private CompletableResponse<EVehicleLine> mVehLine = null;

    private final CompletableResponse.IPostponedResult<EVehicleLine> mVehicleLinePostponedCb =
            new CompletableResponse.IPostponedResult<EVehicleLine>() {
                @Override
                public void receive(@NonNull EVehicleLine value) {
                    processProxiKeys();
                }
            };

    private final CompletableResponse.IPostponedResult<ECanArchi> mCanArchiPostponedCb =
            new CompletableResponse.IPostponedResult<ECanArchi>() {
                @Override
                public void receive(@NonNull ECanArchi value) {
                    processProxiKeys();
                }
            };

    DynamicGenResolver(@NonNull VehicleConfigManagerAdapter vcm,
                       @NonNull IGenSwitchCallback callback) {
        mVcm = vcm;
        mCallback = callback;
        initialize();
    }

    /**
     * Instance initialization.
     * Should be called once per instance.
     */
    private void initialize() {
        mCanArchi = mVcm.getCanArchi();
        mVehLine = mVcm.getVehicleLine();
        final ECanArchi canArchi = mCanArchi.getNow();
        final EVehicleLine vehLine = mVehLine.getNow();
        if (vehLine != null && canArchi != null) {
            resolveGeneration(canArchi, vehLine);
        } else {
            // Request postponed result for any not available key
            if (vehLine == null) {
                mVehLine.getPostponed(mVehicleLinePostponedCb);
            }
            if (canArchi == null) {
                mCanArchi.getPostponed(mCanArchiPostponedCb);
            }
        }
    }

    @NonNull
    @Override
    public EGeneration getGeneration() {
        EGeneration genResult = null;
        synchronized (LOCK) {
            genResult = mGen.get();
            if (genResult == null) {
                // By default always the DEF_GEN even if gen is not resolved yet
                genResult = DEF_GEN;
            }
        }
        MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_DYNAMIC_GEN_RESOLVER_RESULT,
                    String.valueOf(genResult));
        return genResult;
    }

    @NonNull
    private EGeneration resolveGeneration(@NonNull ECanArchi canArchi,
                                            @NonNull EVehicleLine vehLine) {

        EGeneration gen = DEF_GEN;
        if (canArchi == ECanArchi.ATL_H && vehLine == EVehicleLine.DT25) {
            gen = EGeneration.GEN5;
        }
        // to cache the generation when known finally
        mGen.set(gen);

        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_DYNAMIC_GEN_RESOLVER_SETTINGS,
                canArchi.name() + UtilLibraryLog.STR_WORD_DELIMITER
                        + vehLine.name() + UtilLibraryLog.STR_WORD_DELIMITER + String.valueOf(gen));
        return gen;
    }

    private void processProxiKeys() {
        EGeneration genBefore = null;
        EGeneration gen = null;
        boolean isGenSwitched = false;
        final ECanArchi canArchi = mCanArchi.getNow();
        final EVehicleLine vehLine = mVehLine.getNow();
        if (canArchi == null || vehLine == null) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_DYNAMIC_GEN_PROXI_KEYS_INVALID);
            return;
        }

        synchronized (LOCK) {
            // synchronize the postponed Gen detection
            genBefore = mGen.get();
            gen = resolveGeneration(canArchi, vehLine);
            // The actual Gen is detected
            if (genBefore == null && gen == DEF_GEN) {
                // skip: the client is already know the Gen
                MLog.i(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_DYNAMIC_GEN_IS_ALREADY_KNOWN);
                return;
            }
            if (gen != genBefore) {
                // Notify only if the known by a client Generation is changed
                isGenSwitched = true;
            }
        }
        if (isGenSwitched) {
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_DYNAMIC_GEN_SWITCHING_NOTIFICATION);
            mCallback.onGenSwitch(gen);
        }
    }
}
