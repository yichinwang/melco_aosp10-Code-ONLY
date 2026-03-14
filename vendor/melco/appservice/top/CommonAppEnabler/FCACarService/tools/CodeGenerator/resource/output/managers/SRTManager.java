/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.ISRTManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class SRTManager extends Manager implements ISRTManager {

    public SRTManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public float getSRT_1000ftTm_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTm_B);
    }

    @Override
    public boolean registerSRT_1000ftTm_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTm_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTm_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTm_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTm_B, callback);
    }

    @Override
    public float getSRT_1000ftTm_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTm_C);
    }

    @Override
    public boolean registerSRT_1000ftTm_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTm_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTm_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTm_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTm_C, callback);
    }

    @Override
    public float getSRT_1000ftTm_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTm_L);
    }

    @Override
    public boolean registerSRT_1000ftTm_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTm_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTm_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTm_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTm_L, callback);
    }

    @Override
    public float getSRT_1000ftTmB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTmB);
    }

    @Override
    public boolean registerSRT_1000ftTmBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTmB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTmBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTmBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTmB, callback);
    }

    @Override
    public float getSRT_1000ftTmC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTmC);
    }

    @Override
    public boolean registerSRT_1000ftTmCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTmC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTmCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTmCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTmC, callback);
    }

    @Override
    public float getSRT_1000ftTmL() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_1000ftTmL);
    }

    @Override
    public boolean registerSRT_1000ftTmLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_1000ftTmL, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_1000ftTmLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_1000ftTmLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_1000ftTmL, callback);
    }

    @Override
    public float getSRT_100MPHTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTM_B);
    }

    @Override
    public boolean registerSRT_100MPHTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTM_B, callback);
    }

    @Override
    public float getSRT_100MPHTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTM_C);
    }

    @Override
    public boolean registerSRT_100MPHTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTM_C, callback);
    }

    @Override
    public float getSRT_100MPHTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTM_L);
    }

    @Override
    public boolean registerSRT_100MPHTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTM_L, callback);
    }

    @Override
    public float getSRT_100MPHTMB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTMB);
    }

    @Override
    public boolean registerSRT_100MPHTMBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTMB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTMBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTMBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTMB, callback);
    }

    @Override
    public float getSRT_100MPHTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTMC);
    }

    @Override
    public boolean registerSRT_100MPHTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTMC, callback);
    }

    @Override
    public float getSRT_100MPHTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_100MPHTML);
    }

    @Override
    public boolean registerSRT_100MPHTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_100MPHTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_100MPHTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_100MPHTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_100MPHTML, callback);
    }

    @Override
    public float getSRT_330ftTm_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTm_B);
    }

    @Override
    public boolean registerSRT_330ftTm_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTm_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTm_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTm_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTm_B, callback);
    }

    @Override
    public float getSRT_330ftTm_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTm_C);
    }

    @Override
    public boolean registerSRT_330ftTm_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTm_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTm_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTm_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTm_C, callback);
    }

    @Override
    public float getSRT_330ftTm_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTm_L);
    }

    @Override
    public boolean registerSRT_330ftTm_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTm_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTm_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTm_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTm_L, callback);
    }

    @Override
    public float getSRT_330ftTmB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTmB);
    }

    @Override
    public boolean registerSRT_330ftTmBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTmB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTmBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTmBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTmB, callback);
    }

    @Override
    public float getSRT_330ftTmC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTmC);
    }

    @Override
    public boolean registerSRT_330ftTmCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTmC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTmCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTmCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTmC, callback);
    }

    @Override
    public float getSRT_330ftTmL() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_330ftTmL);
    }

    @Override
    public boolean registerSRT_330ftTmLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_330ftTmL, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_330ftTmLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_330ftTmLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_330ftTmL, callback);
    }

    @Override
    public float getSRT_60FTTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTM_B);
    }

    @Override
    public boolean registerSRT_60FTTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTM_B, callback);
    }

    @Override
    public float getSRT_60FTTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTM_C);
    }

    @Override
    public boolean registerSRT_60FTTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTM_C, callback);
    }

    @Override
    public float getSRT_60FTTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTM_L);
    }

    @Override
    public boolean registerSRT_60FTTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTM_L, callback);
    }

    @Override
    public float getSRT_60FTTMB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTMB);
    }

    @Override
    public boolean registerSRT_60FTTMBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTMB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTMBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTMBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTMB, callback);
    }

    @Override
    public float getSRT_60FTTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTMC);
    }

    @Override
    public boolean registerSRT_60FTTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTMC, callback);
    }

    @Override
    public float getSRT_60FTTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60FTTML);
    }

    @Override
    public boolean registerSRT_60FTTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60FTTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60FTTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60FTTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60FTTML, callback);
    }

    @Override
    public float getSRT_60MPHTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTM_B);
    }

    @Override
    public boolean registerSRT_60MPHTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTM_B, callback);
    }

    @Override
    public float getSRT_60MPHTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTM_C);
    }

    @Override
    public boolean registerSRT_60MPHTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTM_C, callback);
    }

    @Override
    public float getSRT_60MPHTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTM_L);
    }

    @Override
    public boolean registerSRT_60MPHTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTM_L, callback);
    }

    @Override
    public float getSRT_60MPHTMB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTMB);
    }

    @Override
    public boolean registerSRT_60MPHTMBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTMB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTMBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTMBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTMB, callback);
    }

    @Override
    public float getSRT_60MPHTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTMC);
    }

    @Override
    public boolean registerSRT_60MPHTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTMC, callback);
    }

    @Override
    public float getSRT_60MPHTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_60MPHTML);
    }

    @Override
    public boolean registerSRT_60MPHTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_60MPHTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_60MPHTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_60MPHTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_60MPHTML, callback);
    }

    @Override
    public int getSRT_BrkDistB_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BrkDistB_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BrkDistB_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkDistB_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BrkDistB_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BrkDistB_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkDistB_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkDistB_M, callback);
    }

    @Override
    public int getSRT_BrkDistB_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BrkDistB_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BrkDistB_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkDistB_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BrkDistB_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BrkDistB_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkDistB_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkDistB_US, callback);
    }

    @Override
    public int getSRT_BRKDISTC_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKDISTC_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKDISTC_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKDISTC_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKDISTC_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKDISTC_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKDISTC_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKDISTC_M, callback);
    }

    @Override
    public int getSRT_BRKDISTC_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKDISTC_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKDISTC_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKDISTC_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKDISTC_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKDISTC_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKDISTC_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKDISTC_US, callback);
    }

    @Override
    public int getSRT_BRKDISTL_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKDISTL_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKDISTL_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKDISTL_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKDISTL_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKDISTL_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKDISTL_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKDISTL_M, callback);
    }

    @Override
    public int getSRT_BRKDISTL_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKDISTL_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKDISTL_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKDISTL_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKDISTL_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKDISTL_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKDISTL_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKDISTL_US, callback);
    }

    @Override
    public int getSRT_BrkSpdB_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BrkSpdB_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BrkSpdB_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkSpdB_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BrkSpdB_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BrkSpdB_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkSpdB_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkSpdB_M, callback);
    }

    @Override
    public int getSRT_BrkSpdB_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BrkSpdB_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BrkSpdB_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkSpdB_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BrkSpdB_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BrkSpdB_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkSpdB_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkSpdB_US, callback);
    }

    @Override
    public int getSRT_BRKSPDC_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKSPDC_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKSPDC_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKSPDC_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKSPDC_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKSPDC_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKSPDC_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKSPDC_M, callback);
    }

    @Override
    public int getSRT_BRKSPDC_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKSPDC_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKSPDC_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKSPDC_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKSPDC_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKSPDC_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKSPDC_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKSPDC_US, callback);
    }

    @Override
    public int getSRT_BRKSPDL_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKSPDL_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKSPDL_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKSPDL_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKSPDL_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKSPDL_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKSPDL_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKSPDL_M, callback);
    }

    @Override
    public int getSRT_BRKSPDL_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_BRKSPDL_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_BRKSPDL_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BRKSPDL_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_BRKSPDL_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_BRKSPDL_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_BRKSPDL_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BRKSPDL_US, callback);
    }

    @Override
    public float getSRT_BrkTm_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_BrkTm_B);
    }

    @Override
    public boolean registerSRT_BrkTm_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkTm_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_BrkTm_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkTm_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkTm_B, callback);
    }

    @Override
    public float getSRT_BrkTm_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_BrkTm_C);
    }

    @Override
    public boolean registerSRT_BrkTm_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkTm_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_BrkTm_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkTm_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkTm_C, callback);
    }

    @Override
    public float getSRT_BrkTm_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_BrkTm_L);
    }

    @Override
    public boolean registerSRT_BrkTm_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_BrkTm_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_BrkTm_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_BrkTm_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_BrkTm_L, callback);
    }

    @Override
    public int getSRT_CTRL3() throws PropertyNotSupported {
        return getInt(CAEStatic.SRT_CTRL3);
    }

    @Override
    public boolean registerSRT_CTRL3Change(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SRT_CTRL3, new ManagerIntChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaISRTManagerCallback callback, int lid, int value) {
                callback.onSRT_CTRL3Change(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_CTRL3Change(FcaISRTManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SRT_CTRL3, callback);
    }

    @Override
    public float getSRT_EIGHTHTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTM_B);
    }

    @Override
    public boolean registerSRT_EIGHTHTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTM_B, callback);
    }

    @Override
    public float getSRT_EIGHTHTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTM_C);
    }

    @Override
    public boolean registerSRT_EIGHTHTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTM_C, callback);
    }

    @Override
    public float getSRT_EIGHTHTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTM_L);
    }

    @Override
    public boolean registerSRT_EIGHTHTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTM_L, callback);
    }

    @Override
    public float getSRT_EIGHTHTMB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTMB);
    }

    @Override
    public boolean registerSRT_EIGHTHTMBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTMB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTMBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTMBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTMB, callback);
    }

    @Override
    public float getSRT_EIGHTHTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTMC);
    }

    @Override
    public boolean registerSRT_EIGHTHTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTMC, callback);
    }

    @Override
    public float getSRT_EIGHTHTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_EIGHTHTML);
    }

    @Override
    public boolean registerSRT_EIGHTHTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_EIGHTHTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_EIGHTHTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_EIGHTHTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_EIGHTHTML, callback);
    }

    @Override
    public int getSRT_ETHSPDB_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDB_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDB_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDB_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDB_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDB_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDB_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDB_M, callback);
    }

    @Override
    public int getSRT_ETHSPDB_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDB_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDB_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDB_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDB_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDB_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDB_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDB_US, callback);
    }

    @Override
    public int getSRT_ETHSPDC_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDC_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDC_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDC_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDC_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDC_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDC_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDC_M, callback);
    }

    @Override
    public int getSRT_ETHSPDC_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDC_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDC_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDC_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDC_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDC_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDC_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDC_US, callback);
    }

    @Override
    public int getSRT_ETHSPDL_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDL_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDL_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDL_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDL_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDL_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDL_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDL_M, callback);
    }

    @Override
    public int getSRT_ETHSPDL_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_ETHSPDL_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_ETHSPDL_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ETHSPDL_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_ETHSPDL_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_ETHSPDL_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_ETHSPDL_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ETHSPDL_US, callback);
    }

    @Override
    public int getSRT_QRTSPDB_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDB_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDB_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDB_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDB_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDB_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDB_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDB_M, callback);
    }

    @Override
    public int getSRT_QRTSPDB_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDB_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDB_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDB_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDB_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDB_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDB_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDB_US, callback);
    }

    @Override
    public int getSRT_QRTSPDC_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDC_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDC_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDC_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDC_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDC_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDC_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDC_M, callback);
    }

    @Override
    public int getSRT_QRTSPDC_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDC_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDC_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDC_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDC_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDC_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDC_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDC_US, callback);
    }

    @Override
    public int getSRT_QRTSPDL_M() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDL_M);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDL_MChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDL_M, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDL_MChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDL_MChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDL_MChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDL_M, callback);
    }

    @Override
    public int getSRT_QRTSPDL_US() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.SRT_QRTSPDL_US);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerSRT_QRTSPDL_USChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QRTSPDL_US, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onSRT_QRTSPDL_USChange(Integer.MAX_VALUE);
                } else {
                    callback.onSRT_QRTSPDL_USChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterSRT_QRTSPDL_USChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QRTSPDL_US, callback);
    }

    @Override
    public float getSRT_QUARTERTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTM_B);
    }

    @Override
    public boolean registerSRT_QUARTERTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTM_B, callback);
    }

    @Override
    public float getSRT_QUARTERTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTM_C);
    }

    @Override
    public boolean registerSRT_QUARTERTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTM_C, callback);
    }

    @Override
    public float getSRT_QUARTERTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTM_L);
    }

    @Override
    public boolean registerSRT_QUARTERTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTM_L, callback);
    }

    @Override
    public float getSRT_QUARTERTMB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTMB);
    }

    @Override
    public boolean registerSRT_QUARTERTMBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTMB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTMBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTMBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTMB, callback);
    }

    @Override
    public float getSRT_QUARTERTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTMC);
    }

    @Override
    public boolean registerSRT_QUARTERTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTMC, callback);
    }

    @Override
    public float getSRT_QUARTERTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_QUARTERTML);
    }

    @Override
    public boolean registerSRT_QUARTERTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_QUARTERTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_QUARTERTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_QUARTERTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_QUARTERTML, callback);
    }

    @Override
    public float getSRT_REACTTM_B() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_REACTTM_B);
    }

    @Override
    public boolean registerSRT_REACTTM_BChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_REACTTM_B, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_REACTTM_BChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_REACTTM_BChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_REACTTM_B, callback);
    }

    @Override
    public float getSRT_REACTTM_C() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_REACTTM_C);
    }

    @Override
    public boolean registerSRT_REACTTM_CChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_REACTTM_C, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_REACTTM_CChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_REACTTM_CChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_REACTTM_C, callback);
    }

    @Override
    public float getSRT_REACTTM_L() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_REACTTM_L);
    }

    @Override
    public boolean registerSRT_REACTTM_LChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_REACTTM_L, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_REACTTM_LChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_REACTTM_LChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_REACTTM_L, callback);
    }

    @Override
    public float getSRT_ReactTmB() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_ReactTmB);
    }

    @Override
    public boolean registerSRT_ReactTmBChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_ReactTmB, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_ReactTmBChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_ReactTmBChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_ReactTmB, callback);
    }

    @Override
    public float getSRT_REACTTMC() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_REACTTMC);
    }

    @Override
    public boolean registerSRT_REACTTMCChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_REACTTMC, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_REACTTMCChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_REACTTMCChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_REACTTMC, callback);
    }

    @Override
    public float getSRT_REACTTML() throws PropertyNotSupported {
        return getFloat(CAEStatic.SRT_REACTTML);
    }

    @Override
    public boolean registerSRT_REACTTMLChange(FcaISRTManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.SRT_REACTTML, new ManagerFloatChangeCallback<FcaISRTManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaISRTManagerCallback callback, int lid, float value) {
                callback.onSRT_REACTTMLChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSRT_REACTTMLChange(FcaISRTManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.SRT_REACTTML, callback);
    }
}
