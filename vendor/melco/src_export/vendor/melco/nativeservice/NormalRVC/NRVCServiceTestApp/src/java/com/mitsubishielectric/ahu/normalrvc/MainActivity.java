/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.Handler;

import android.text.method.ScrollingMovementMethod;

import android.util.Log;

import android.view.MotionEvent;
import android.view.View;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.Runnable;
import java.lang.reflect.Method;

/**
 * NormalRVCServiceTestApp
 *
 * Test application to check NRVCService functionality.
 *
 */
public final class MainActivity extends Activity {

    public static final String TAG = "JAVABINDERDEBUG";
    TextView mTextViewLogger = null;

    private static final String bindablePackageName = "com.mitsubishielectric.ahu.normalrvc";
    private static final String bindableServiceName = bindablePackageName + ".NormalRVCService";
    private INormalRVCService mNRVCDaemonBinder = null;

    private NormalTester mNormalTester = null;
    private DTCTester mDTCTester = null;
    private DiagTester mDiagTester = null;
    private EMTester mEMTester = null;
    private TouchTester mTouchTester = null;
    private IconTester mIconTester = null;
    private SettingTest mSettingTest = null;
    private ZoomTester mZoomTester = null;

    private final int BRIGHTNESS_99_51_1[] = {99, 51, 1};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Instantiate testers' classes:
        mNormalTester = new NormalTester(this, null, TAG);
        mDTCTester = new DTCTester(this,null, TAG);
        mDiagTester = new DiagTester(this, null, TAG);
        mEMTester = new EMTester(this, null, TAG);
        mTouchTester = new TouchTester(this, null, TAG);
        mIconTester = new IconTester(this, null, TAG);
        mSettingTest = new SettingTest(this, null, TAG);
        mZoomTester = new ZoomTester(this, null, TAG);
        // Initialize UI:
        setContentView(R.layout.activity_main);
        mTextViewLogger = (TextView)findViewById(R.id.textViewLogger);
        mTextViewLogger.setMovementMethod(new ScrollingMovementMethod());
        mNormalTester.setTextViewLogger(mTextViewLogger);
        mDTCTester.setTextViewLogger(mTextViewLogger);
        mDiagTester.setTextViewLogger(mTextViewLogger);
        mEMTester.setTextViewLogger(mTextViewLogger);
        mTouchTester.setTextViewLogger(mTextViewLogger);
        mIconTester.setTextViewLogger(mTextViewLogger);
        mSettingTest.setTextViewLogger(mTextViewLogger);
        mZoomTester.setTextViewLogger(mTextViewLogger);

        Button btnServiceBind = (Button)findViewById(R.id.btnServiceBind);
        Button btnServiceUnbind = (Button)findViewById(R.id.btnServiceUnbind);
        Button btnServiceBindIntent = (Button)findViewById(R.id.btnServiceBindIntent);
        Button btnServiceUnbindIntent = (Button)findViewById(R.id.btnServiceUnbindIntent);

        // Normal mode testing:
        Button btnClearLogViewer = (Button)findViewById(R.id.btnClearLogViewer);
        Button btnActivate = (Button)findViewById(R.id.btnActivate);
        Button btnPreviewStart = (Button)findViewById(R.id.btnPreviewStart);
        Button btnPreviewStop = (Button)findViewById(R.id.btnPreviewStop);
        Button btnGetSurface = (Button)findViewById(R.id.btnGetSurface);
        Button btnGetCameraType = (Button)findViewById(R.id.btnGetCameraType);
        Button btnVideoInputStatus = (Button)findViewById(R.id.btnVideoInputStatus);
        Button btnChangeDelaySetting = (Button)findViewById(R.id.btnChangeDelaySetting);
        Button btnGetDelaySetting = (Button)findViewById(R.id.btnGetDelaySetting);
        Button btnAddCameraStatusListener = (Button)findViewById(R.id.btnAddCameraStatusListener);
        Button btnRemoveCameraStatusListener = (Button)findViewById(
                R.id.btnRemoveCameraStatusListener);
        Button btnAddSettingsListener = (Button)findViewById(R.id.btnAddSettingsListener);
        Button btnRemoveSettingsListener = (Button)findViewById(R.id.btnRemoveSettingsListener);
        Button btnGetHatchOpenedStatus = (Button)findViewById(R.id.btnGetHatchOpenedStatus);
        Button btnChangeGuidelineSetting = (Button)findViewById(R.id.btnChangeGuidelineSetting);
        Button btnGetGuidelineSetting = (Button)findViewById(R.id.btnGetGuidelineSetting);
        Button btnAddHatchStatusListener = (Button)findViewById(R.id.btnAddHatchStatusListener);
        Button btnRemoveHatchStatusListener = (Button)findViewById(
                R.id.btnRemoveHatchStatusListener);
        Button btnAddTouchControlListener = (Button)findViewById(R.id.btnAddTouchControlListener);
        Button btnRemoveTouchControlListener = (Button)findViewById(
                R.id.btnRemoveTouchControlListener);

        // DTC testing:
        Button btnAddDTCListener = (Button)findViewById(R.id.btnAddDTCListener);
        Button btnRemoveDTCListener = (Button)findViewById(R.id.btnRemoveDTCListener);
        Button btnGetVideoSignalStatus = (Button)findViewById(R.id.btnGetVSS);

        // Diag mode testing:
        Button btnGetDiag = (Button)findViewById(R.id.btnGetDiag);
        Button btnStartPreviewDiag = (Button)findViewById(R.id.btnStartPreviewDiag);
        Button btnCheckSignalDiag = (Button)findViewById(R.id.btnCheckSignalDiag);

        Button btnEngModeBrightness = (Button)findViewById(R.id.btnEngModeBrightness);

        // Engineering Mode testing:
        Button btnEnableEngMode = (Button)findViewById(R.id.btnEnableEngMode);
        Button btnDisableEngMode = (Button)findViewById(R.id.btnDisableEngMode);
        Button btnGetConfigsEngMode = (Button)findViewById(R.id.btnGetConfigsEngMode);
        Button btnGetInfoEngMode = (Button)findViewById(R.id.btnGetInfoEngMode);
        Button btnGetEngMode = (Button)findViewById(R.id.btnGetEngMode);
        Button btnQuickTestEngMode1 = (Button)findViewById(R.id.btnQuickTestEngMode1);
        Button btnQuickTestEngMode2 = (Button)findViewById(R.id.btnQuickTestEngMode2);
        Button btnQuickTestEngMode3 = (Button)findViewById(R.id.btnQuickTestEngMode3);
        Button btnInitTouchEvent = (Button)findViewById(R.id.btnInitTouchEvent);
        Button btnGetCameraIconManager = (Button)findViewById(R.id.btnGetCameraIconManager);
        Button btnSetCamaraIconListener = (Button)findViewById(R.id.btnSetCamaraIconListener);
        Button btnRemoveCamaraIconListener = (Button)findViewById(R.id.btnRemoveCamaraIconListener);

        // Setting Manager testing
        Button btnInitSettingManager = (Button)findViewById(R.id.btnInitSettingManager);
        Button btnGetSVCGuidelineSetting = (Button)findViewById(R.id.btnGetSVCGuidelineSetting);
        Button btnSetSVCGuidelineSetting = (Button)findViewById(R.id.btnSetSVCGuidelineSetting);
        Button btnGetSVCDelaySetting = (Button)findViewById(R.id.btnGetSVCDelaySetting);
        Button btnSetSVCDelaySetting = (Button)findViewById(R.id.btnSetSVCDelaySetting);
        Button btnGetVirtualWallSetting = (Button)findViewById(R.id.btnGetVirtualWallSetting);
        Button btnSetVirtualWallSetting = (Button)findViewById(R.id.btnSetVirtualWallSetting);
        Button btnGetSwingDoorsSetting = (Button)findViewById(R.id.btnGetSwingDoorsSetting);
        Button btnSetSwingDoorsSetting = (Button)findViewById(R.id.btnSetSwingDoorsSetting);
        Button btnGetFrontGuidelineSetting = (Button)findViewById(R.id.btnGetFrontGuidelineSetting);
        Button btnSetFrontGuidelineSetting = (Button)findViewById(R.id.btnSetFrontGuidelineSetting);
        Button btnGetStaticGuidelineSetting = (Button)findViewById(R.id.btnGetStaticGuidelineSetting);
        Button btnSetStaticGuidelineSetting = (Button)findViewById(R.id.btnSetStaticGuidelineSetting);
        Button btnGetDynamicCHMSLCenterlineSetting = (Button)findViewById(R.id.btnGetDynamicCHMSLCenterlineSetting);
        Button btnSetDynamicCHMSLCenterlineSetting = (Button)findViewById(R.id.btnSetDynamicCHMSLCenterlineSetting);
        Button btnGetCHMSLGuidelineSetting = (Button)findViewById(R.id.btnGetCHMSLGuidelineSetting);
        Button btnSetCHMSLGuidelineSetting = (Button)findViewById(R.id.btnSetCHMSLGuidelineSetting);

        Button btnGetZoomManager = (Button)findViewById(R.id.btnGetZoomManager);
        Button btnZoomHandler = (Button)findViewById(R.id.btnZoomHandler);

        btnClearLogViewer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "btnClearLogViewer: entry\n");
                mTextViewLogger.setText("");
            }
        });

        // Bind button listener (via reflection):
        btnServiceBind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "btnServiceBind (reflection): entry\n");

                if (mNRVCDaemonBinder != null) {
                    Log.d(TAG, "btnServiceBind (reflection): binder already accepted\n");
                    mTextViewLogger.append("btnServiceBind (reflection): binder already accepted\n");
                    return;
                }

                try {
                    Class localClass = Class.forName("android.os.ServiceManager");
                    Method getService = localClass.getMethod("getService", new Class[]{String.class});
                    if (getService == null) {
                        Log.e(TAG, "btnServiceBind (reflection): can`t get getService method\n");
                        mTextViewLogger.append("btnServiceBind (reflection): can`t get getService method\n");
                        return;
                    }

                    Object result = getService.invoke(localClass, new Object[]{ bindableServiceName });
                    if (result == null) {
                        Log.e(TAG, "btnServiceBind (reflection): can`t get binder object\n");
                        mTextViewLogger.append("btnServiceBind (reflection): can`t get binder object\n");
                        return;
                    }

                    IBinder binder = (IBinder) result;
                    mNRVCDaemonBinder = INormalRVCService.Stub.asInterface((IBinder) binder);

                    Log.d(TAG, "btnServiceBind (reflection): binder received\n");
                    mTextViewLogger.append("btnServiceBind (reflection): binder received\n");

                    mNormalTester.setNRVCBinder(mNRVCDaemonBinder);
                    mDTCTester.setNRVCBinder(mNRVCDaemonBinder);
                    mDiagTester.setNRVCBinder(mNRVCDaemonBinder);
                    mEMTester.setNRVCBinder(mNRVCDaemonBinder);
                    mTouchTester.setNRVCBinder(mNRVCDaemonBinder);
                    mIconTester.setNRVCBinder(mNRVCDaemonBinder);
                    mSettingTest.setNRVCBinder(mNRVCDaemonBinder);
                    mZoomTester.setNRVCBinder(mNRVCDaemonBinder);

                } catch (Exception e) {
                    Log.e(TAG, "btnServiceBind: can't get service binder", e);
                    mTextViewLogger.append("btnServiceBind: Exception caught\n" + e.getMessage() + "\n");
                }
            }
        }); // Bind button listener

        // Unbind button listener (via reflection)
        btnServiceUnbind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "btnServiceUnbind (reflection): entry\n");

                if (mNRVCDaemonBinder == null) {
                    Log.e(TAG, "btnServiceUnbind (reflection): service not bound\n");
                    mTextViewLogger.append("btnServiceUnbind (reflection): service not bound\n");
                    return;
                }

                mNRVCDaemonBinder = null;
                mNormalTester.setNRVCBinder(null);
                mDTCTester.setNRVCBinder(null);
                mDiagTester.setNRVCBinder(null);
                mEMTester.setNRVCBinder(null);
                mTouchTester.setNRVCBinder(null);
                mIconTester.setNRVCBinder(null);
                mSettingTest.setNRVCBinder(null);
                mZoomTester.setNRVCBinder(null);

                mTextViewLogger.append("btnServiceUnbind (reflection): unbind\n");
            }
        }); // Unbind button listener

        // Bind button listener (via intents)
        btnServiceBindIntent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "btnServiceBind (intents): entry\n");

                if (mNRVCDaemonBinder != null) {
                    Log.d(TAG, "btnServiceBind (intents): binder already accepted\n");
                    mTextViewLogger.append("btnServiceBind (intents): binder already accepted\n");
                    return;
                }

                Intent daemonBindIntent = new Intent();
                daemonBindIntent.setComponent(new ComponentName(bindablePackageName, bindableServiceName));
                bindService(daemonBindIntent, mNRVCDaemonConnection, 0);

                Log.d(TAG, "btnServiceBind (intents): sent an intent to bind to the service\n");
                mTextViewLogger.append("btnServiceBind (intents): sent an intent to bind to the service\n");
            }
        }); // Bind button listener (intents)

        // Unbind button listener (via intents)
        btnServiceUnbindIntent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "btnServiceUnbind (intents): entry\n");

                if (mNRVCDaemonBinder == null) {
                    Log.e(TAG, "btnServiceUnbind (intents): service not bound\n");
                    mTextViewLogger.append("btnServiceUnbind (intents): service not bound\n");
                    return;
                }

                unbindService(mNRVCDaemonConnection);
                mNormalTester.setNRVCBinder(null);
                mDTCTester.setNRVCBinder(null);
                mDiagTester.setNRVCBinder(null);
                mEMTester.setNRVCBinder(null);
                mTouchTester.setNRVCBinder(null);
                mIconTester.setNRVCBinder(null);
                mSettingTest.setNRVCBinder(null);
                mZoomTester.setNRVCBinder(null);

                mTextViewLogger.append("btnServiceUnbind (intents): unbind via connection\n");
            }
        }); // Unbind button listener (intents)

        btnActivate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.activate();
            }
        });

        btnPreviewStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.startPreview();

                // Camera preview will be stopped automatically in 15 sec:
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        runOnUiThread(() -> { mNormalTester.stopPreview(); });
                    }
                }, 15000);
            }
        });

        btnPreviewStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.stopPreview();
            }
        });

        btnGetSurface.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.getSurface();
            }
        });

        btnGetHatchOpenedStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.getHatchOpenedStatus();
            }
        });

        btnGetCameraType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.getCameraType();
            }
        });

        btnVideoInputStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { mNormalTester.getVideoInputStatus(); }
        });

        btnChangeDelaySetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.changeDelaySetting();
            }
        });

        btnGetDelaySetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.getDelaySetting();
            }
        });


        btnAddCameraStatusListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.addCameraStatusListener();
            }
        });

        btnRemoveCameraStatusListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.removeCameraStatusListener();
            }
        });

        btnAddSettingsListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.addSettingsListener();
            }
        });

        btnRemoveSettingsListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.removeSettingsListener();
            }
        });

        btnGetGuidelineSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.getGuidelineSetting();
            }
        });

        btnChangeGuidelineSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.changeGuidelineSetting();
            }
        });

        btnAddDTCListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDTCTester.addDTCListener();
            }
        });

        btnRemoveDTCListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDTCTester.removeDTCListener();
            }
        });

        btnAddHatchStatusListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.addHatchStatusListener();
            }
        });

        btnRemoveHatchStatusListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.removeHatchStatusListener();
            }
        });

        btnAddTouchControlListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.addTouchControlListener();
            }
        });

        btnRemoveTouchControlListener.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mNormalTester.removeTouchControlListener();
            }
        });

        btnGetVideoSignalStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDTCTester.getVideoSignalStatus();
            }
        });

        btnGetDiag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDiagTester.getDiag();
            }
        });

        btnStartPreviewDiag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDiagTester.showCameraPreview();

                // Camera preview will be stopped automatically in 15 sec:
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mDiagTester.hideCameraPreview();
                            }
                        }, 15000);
                    }
                });
            }
        });

        btnCheckSignalDiag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mDiagTester.startCameraSignalDetection();

                // Signal check results will be requested in 4 sec:
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mDiagTester.getCameraSignalDetectionResults();
                            }
                        }, 4000);

                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mDiagTester.stopCameraSignalDetection();
                            }
                        }, 6000);
                    }
                });
            }
        });

        btnQuickTestEngMode1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.enableEM();

                mEMTester.getEM();
                mEMTester.getControlObjects();

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.quickTestEM(1);
                            }
                        }, 3000);
                    }
                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.disableEM();
                            }
                        }, 7000);
                    }
                });
            }
        });

        btnQuickTestEngMode2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.enableEM();

                mEMTester.getEM();
                mEMTester.getControlObjects();

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.quickTestEM(2);
                            }
                        }, 3000);
                    }
                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.disableEM();
                            }
                        }, 7000);
                    }
                });
            }
        });

        btnQuickTestEngMode3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.enableEM();

                mEMTester.getEM();
                mEMTester.getControlObjects();

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.quickTestEM(3);
                            }
                        }, 3000);
                    }
                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.disableEM();
                            }
                        }, 7000);
                    }
                });
            }
        });

        btnGetEngMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.getEM();
            }
        });

        btnEnableEngMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.enableEM();
            }
        });

        btnDisableEngMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.disableEM();
            }
        });

        btnGetConfigsEngMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.getControlObjects();
            }
        });

        btnGetInfoEngMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mEMTester.printCurrentConfigs();
            }
        });

        btnEngModeBrightness.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mEMTester.enableEM();

                mEMTester.getEM();
                mEMTester.getControlObjects();
                try {
                     new Thread(new Runnable() {
                        @Override
                        public void run()  {
                            try {
                                for(int brightness : BRIGHTNESS_99_51_1) {
                                    mEMTester.setBrightnessTest(brightness);
                                    runOnUiThread(new Runnable() {
                                        public void run() {
                                            Toast.makeText(MainActivity.this,"Brightness is " + brightness, Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                    Thread.sleep(5000);
                                }
                            }catch (InterruptedException ie) {

                            }
                        }
                    }).start();
                } catch (RuntimeException ie) {

                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        final Handler handler = new Handler();
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                mEMTester.setBrightnessTest(BRIGHTNESS_99_51_1[1]);
                                mEMTester.disableEM();
                            }
                        }, 15000);
                    }
                });
            }
        });

        btnInitTouchEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mTouchTester.initTouchEventManager();
            }
        });

        btnGetCameraIconManager.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mIconTester.initCameraIconManager();
            }
        });

        btnSetCamaraIconListener.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mIconTester.addCameraIconListener();
            }
        });

        btnRemoveCamaraIconListener.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mIconTester.removeCameraIconListener();
            }
        });

        btnInitSettingManager.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.initSettingManager();
            }
        });

        btnGetSVCGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getSVCGuidelineSetting();
            }
        });

        btnSetSVCGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setSVCGuidelineSetting();
            }
        });

        btnGetSVCDelaySetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getSVCDelaySetting();
            }
        });

        btnSetSVCDelaySetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setSVCDelaySetting();
            }
        });

        btnGetVirtualWallSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getVirtualWallSetting();
            }
        });

        btnSetVirtualWallSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setVirtualWallSetting();
            }
        });


        btnGetSwingDoorsSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getSwingDoorsSetting();
            }
        });

        btnSetSwingDoorsSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setSwingDoorsSetting();
            }
        });

        btnGetFrontGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getFrontGuidelineSetting();
            }
        });

        btnSetFrontGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setFrontGuidelineSetting();
            }
        });

        btnGetStaticGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getStaticGuidelineSetting();
            }
        });
        btnSetStaticGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setStaticGuidelineSetting();
            }
        });
        btnGetDynamicCHMSLCenterlineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getDynamicCHMSLCenterlineSetting();
            }
        });
        btnSetDynamicCHMSLCenterlineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setDynamicCHMSLCenterlineSetting();
            }
        });
        btnGetCHMSLGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.getCHMSLGuidelineSetting();
            }
        });
        btnSetCHMSLGuidelineSetting.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mSettingTest.setCHMSLGuidelineSetting();
            }
        });

        btnGetZoomManager.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!mZoomTester.isInit()) {
                    mZoomTester.initZoomManager();
                    mZoomTester.setZoomButton(btnZoomHandler);
                    if(mZoomTester.isInit()) {
                        btnGetZoomManager.setText(R.string.zoom_add_listener);
                    }
                } else if(!mZoomTester.haveListener()) {
                    mZoomTester.addZoomButtonStatusListener();
                    if(mZoomTester.haveListener()){
                        btnGetZoomManager.setText(R.string.zoom_remove_listener);
                        btnZoomHandler.setEnabled(true);
                    }
                } else {
                    mZoomTester.removeZoomButtonStatusListener();
                    if(!mZoomTester.haveListener()){
                        btnGetZoomManager.setText(R.string.zoom_add_listener);
                        btnZoomHandler.setEnabled(false);
                    }
                }
            }
        });

        btnZoomHandler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    mZoomTester.changeZoomStatus();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        });
        Log.d(TAG, "onCreate(): finish\n");

    } // onCreate()

    private ServiceConnection mNRVCDaemonConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (binder == null) {
                Log.e(TAG, "onServiceConnected: accepted binder is NULL\n");
                mTextViewLogger.append("onServiceConnected: accepted binder is NULL\n");
                return;
            }

            mNRVCDaemonBinder = INormalRVCService.Stub.asInterface((IBinder) binder);
            mNormalTester.setNRVCBinder(mNRVCDaemonBinder);
            mDTCTester.setNRVCBinder(mNRVCDaemonBinder);
            mDiagTester.setNRVCBinder(mNRVCDaemonBinder);
            mEMTester.setNRVCBinder(mNRVCDaemonBinder);
            mTouchTester.setNRVCBinder(mNRVCDaemonBinder);
            mIconTester.setNRVCBinder(mNRVCDaemonBinder);
            mSettingTest.setNRVCBinder(mNRVCDaemonBinder);
            mZoomTester.setNRVCBinder(mNRVCDaemonBinder);

            Log.i(TAG, "onServiceConnected: binder accepted\n");
            mTextViewLogger.append("onServiceConnected: binder accepted\n");
        }

        public void onServiceDisconnected(ComponentName name) {
            mNRVCDaemonBinder = null;
            mNormalTester.setNRVCBinder(null);
            mDTCTester.setNRVCBinder(null);
            mDiagTester.setNRVCBinder(null);
            mEMTester.setNRVCBinder(null);
            mTouchTester.setNRVCBinder(null);
            mIconTester.setNRVCBinder(null);
            mSettingTest.setNRVCBinder(null);
            mZoomTester.setNRVCBinder(null);

            Log.i(TAG, "onServiceDisconnected: unbind\n");
            mTextViewLogger.append("onServiceDisconnected: unbind\n");
        }

        public void onBindingDied(ComponentName name) {
            Log.d(TAG, "onBindingDied");
            mTextViewLogger.append("onBindingDied\n");
            throw new RuntimeException("Stub!");
        }

        public void onNullBinding(ComponentName name) {
            Log.d(TAG, "onNullBinding");
            mTextViewLogger.append("onNullBinding\n");
            throw new RuntimeException("Stub!");
        }
    };

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mTouchTester.isInit()) {
            int x = (int) event.getX();
            int y = (int) event.getY();
            int action = event.getAction();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    mTouchTester.sendTouchEvent(true, x, y);
                    mTouchTester.converCoords(x, y);
                    break;

                case MotionEvent.ACTION_MOVE:
                    mTouchTester.sendTouchEvent(true, x, y);
                    mTouchTester.converCoords(x, y);
                    break;

                case MotionEvent.ACTION_UP:
                    mTouchTester.sendTouchEvent(false, x, y);
                    mTouchTester.converCoords(x, y);
                    break;
            }
        }
            return true;
    }

}
