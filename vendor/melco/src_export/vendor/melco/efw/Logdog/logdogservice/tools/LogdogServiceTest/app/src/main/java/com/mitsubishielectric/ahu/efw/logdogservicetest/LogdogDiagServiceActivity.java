package com.mitsubishielectric.ahu.efw.logdogservicetest;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.IExtSrvMngService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagService;

import androidx.appcompat.app.AppCompatActivity;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class LogdogDiagServiceActivity extends AppCompatActivity {
  public static final String FW_SERVICE_PREFIX = "com.mitsubishielectric.ahu.efw";
  public static final String LOGDOG_DIAG_SERVICE =
      FW_SERVICE_PREFIX + ".logdogservice.LogdogDiagService";
  public static final String ESM_PACKAGE =
      FW_SERVICE_PREFIX + ".extendedservicemanager";
  public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

  private static final String TAG = "LogdogDiagServiceTest";
  private static final int OUTPUT_KIND_NONE                = 0;
  private static final int OUTPUT_KIND_EXTERNALLOGGER      = 1;
  private static final int OUTPUT_KIND_USB_MEMORY          = 2;
  private static final int OUTPUT_KIND_SD_CARD             = 3;
  private static final int OUTPUT_KIND_UFS                 = 4;
  private static final int OUTPUT_KIND_STANDARD            = 9;

  private static final int PRIORITY_RESET                  = 1;
  private static final int PRIORITY_HIGH                   = 2;
  private static final int PRIORITY_LOW                    = 3;

  private boolean isListenerRegistered = false;
  private ILogdogDiagService mService = null;
  private static  Toast toast;
  private TextView toast_msg;

  private final ILogdogDiagNotificationListener mListener =
      new ILogdogDiagNotificationListener.Stub() {
          @Override
          public void notifyLogStartResult(boolean result, int kindExtraInfo,
              boolean isShowPopup) throws RemoteException {
                final String msgStr = "notifyLogStartResult" + "\n" +
                  "\tresult => " + result + "\n" +
                  "\tkindExtraInfo => " + kindExtraInfo + "\n" +
                  "\tisShowPopup => " + isShowPopup;
              runOnUiThread(new Runnable() {
                  @Override
                  public void run() {
                      toast_msg.setText(msgStr);
                      toast.show();
                  }
              });
      }

      @Override
      public void notifyLogEndResult(boolean logResult, boolean moveResult,
          int outputKind, int kindExtraInfo, String fileName,
          boolean isShowPopup) throws RemoteException {
              final String msgStr = "notifyLogEndResult" + "\n" +
                  "\tlogResult => " + logResult + "\n" +
                  "\toutputKind => " + outputKind + "\n" +
                  "\tkindExtraInfo => " + kindExtraInfo + "\n" +
                  "\tfileName => " + fileName + "\n" +
                  "\tisShowPopup => " + isShowPopup;
              runOnUiThread(new Runnable() {
                  @Override
                  public void run() {
                      toast_msg.setText(msgStr);
                      toast.show();
                  }
              });
      }

      @Override
      public void notifyScreenCaptureEndResult(boolean result, int outputKind,
          String fileName, boolean isShowPopup) throws RemoteException {
              final String msgStr = "notifyScreenCaptureEndResult" + "\n" +
                  "\tresult => " + result + "\n" +
                  "\toutputKind => " + outputKind + "\n" +
                  "\tfileName => " + fileName + "\n" +
                  "\tisShowPopup => " + isShowPopup;
              runOnUiThread(new Runnable() {
                  @Override
                  public void run() {
                      toast_msg.setText(msgStr);
                      toast.show();
                  }
              });
      }

      @Override
      public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {
          final String msgStr = "notifyExtLoggingEnabled" + "\n" +
              "\tenabled => " + enabled;
          runOnUiThread(new Runnable() {
              @Override
              public void run() {
                  toast_msg.setText(msgStr);
                  toast.show();
              }
          });
      }
  };

  private final ServiceConnection mEsmServiceConnection = new ServiceConnection() {
      @Override
      public void onServiceConnected(ComponentName name, IBinder service) {
          if (service != null) {
              try {
                  IExtSrvMngService esm = IExtSrvMngService.Stub.asInterface(service);
                  // Retrieve LogdogDiagService binder
                  IBinder binder = esm.getService(LOGDOG_DIAG_SERVICE);
                  if (binder != null) {
                      // Get service
                      mService = ILogdogDiagService.Stub.asInterface(binder);
                      final String msgStr = "LogdogDiagService binder has been obtained";
                      runOnUiThread(new Runnable() {
                          @Override
                          public void run() {
                              toast_msg.setText(msgStr);
                              toast.show();
                          }
                      });
                      // Register DiagListener
                      if (!mService.registerListener(mListener)) {
                          Log.e(TAG, "LogdogDiagService.registerListener error");
                          isListenerRegistered = false;
                      } else {
                          isListenerRegistered = true;
                      }
                  } else {
                      final String msgStr = "LogdogDiagService not found in ESM";
                      runOnUiThread(new Runnable() {
                          @Override
                          public void run() {
                              toast_msg.setText(msgStr);
                              toast.show();
                          }
                      });
                      Log.e(TAG, "LogdogDiagService not found in ESM");
                  }
              } catch (RemoteException|NullPointerException|SecurityException e) {
                  Log.e(TAG, "onServiceConnected: " + e.toString());
              }

          } else {
              Log.e(TAG, "onServiceConnected: service is empty");
          }
      }

      @Override
      public void onServiceDisconnected(ComponentName name) {
          try {
              if (isListenerRegistered) {
                  if (!mService.unregisterListener(mListener)) {
                      Log.e(TAG, "LogdogDiagService.unregisterListener error");
                  }
              }
          } catch (RemoteException|NullPointerException|SecurityException e) {
              Log.e(TAG, "onServiceDisconnected: " + e.toString());
          }
       }
  };

  @Override
  protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      setContentView(R.layout.activity_logdogdiagservice);

      isListenerRegistered = false;
      mService = null;
      this.createUI();
      this.bindToESM();
  }

  @Override
  protected void onStop() {
      super.onStop();
      unbindService(mEsmServiceConnection);
      isListenerRegistered = false;
      mService = null;
  }

  private int parseOutputKind(String outputKind) {
      switch (outputKind) {
          case "EXTERNALLOGGER":
              return OUTPUT_KIND_EXTERNALLOGGER;
          case "USB_MEMORY":
              return OUTPUT_KIND_USB_MEMORY;
          case "SD_CARD":
              return OUTPUT_KIND_SD_CARD;
          case "EMMC":
              return OUTPUT_KIND_UFS;
          case "STANDARD":
              return OUTPUT_KIND_STANDARD;
      }
      return OUTPUT_KIND_NONE;
  }

  private int parsePriority(String priority) {
      switch (priority) {
          case "PRIORITY_RESET":
              return PRIORITY_RESET;
          case "PRIORITY_HIGH":
              return PRIORITY_HIGH;
          case "PRIORITY_LOW":
              return PRIORITY_LOW;
      }
      return PRIORITY_RESET;
  }

  private void bindToESM() {
      Intent esmIntent = new Intent();
      esmIntent.setClassName(ESM_PACKAGE, ESM_SERVICE);
      try {
          if (!bindService(esmIntent, mEsmServiceConnection, BIND_AUTO_CREATE)) {
              Log.e(TAG, "bindToESM: bindService error");
          }
      } catch (SecurityException e) {
          Log.e(TAG, "bindToESM: " + e.toString());
      }
  }

  private void createUI() {
      LayoutInflater inflater = getLayoutInflater();
      View layout = inflater.inflate(R.layout.custom_toast,
          (ViewGroup) findViewById(R.id.custom_toast_layout_id));
      toast_msg = layout.findViewById(R.id.text);

      toast = new Toast(LogdogDiagServiceActivity.this);
      toast.setGravity(Gravity.TOP|Gravity.RIGHT, 24, 75);
      toast.setDuration(Toast.LENGTH_LONG);
      toast.setView(layout);

      // ScreenCapture acquisition
      final Spinner spnScreenCaptureOutputKind =
          (Spinner)findViewById(R.id.spnScreenCaptureOutputKind);
      final Button btnRequestScreenshot =
          (Button)findViewById(R.id.btnRequestScreenCapture);
      btnRequestScreenshot.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
              if (mService != null) {
                  try {
                      mService.requestScreenCapture(parseOutputKind(
                          spnScreenCaptureOutputKind.getSelectedItem().toString()));
                  } catch (RemoteException|NullPointerException|SecurityException e) {
                      Log.e(TAG, "RequestScreenCapture: " + e.toString());
                  }
              }
          }
      });

      // SnapshotLog acquisition
      final Spinner spnSnapshotLogOutputKind =
          (Spinner)findViewById(R.id.spnSnapshotLogOutputKind);
      final Spinner spnSnapshotLogPriority =
          (Spinner)findViewById(R.id.spnSnapshotLogPriority);
      final Switch swhSnapshotLogIsInterrupt =
          (Switch)findViewById(R.id.swhSnapshotLogIsInterrupt);
      final EditText txtSnapshotLogTag =
          (EditText)findViewById(R.id.txtSnapshotLogTag);
      final Button btnRequestBackup =
          (Button)findViewById(R.id.btnRequestSnapshotLog);
      btnRequestBackup.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
              if (mService != null) {
                  try {
                      mService.requestSnapshotLog(parseOutputKind(
                          spnSnapshotLogOutputKind.getSelectedItem().toString()),
                          parsePriority(spnSnapshotLogPriority.getSelectedItem().toString()),
                          swhSnapshotLogIsInterrupt.isChecked(),
                          txtSnapshotLogTag.getText().toString());
                  } catch (RemoteException|NullPointerException|SecurityException e) {
                      Log.e(TAG, "LogdogDiagService.requestSnapshotLog error");
                  }
              }
          }
      });

      // Set extLogging enabled
      final Switch swhSetExtLoggingEnabled =
          (Switch)findViewById(R.id.swhSetExtLoggingEnabled);
      final Button btnSetExtLoggingEnabled =
          (Button)findViewById(R.id.btnSetExtLoggingEnabled);
      btnSetExtLoggingEnabled.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
              if (mService != null) {
                  try {
                      mService.setExtLoggingEnabled(swhSetExtLoggingEnabled.isChecked());
                  } catch (RemoteException|NullPointerException|SecurityException e) {
                      Log.e(TAG, "LogdogDiagService.setExtLoggingEnabled error");
                  }
              }
          }
      });

      // Set extLogging enabled
      final Button btnGetExtLoggingEnabled =
          (Button)findViewById(R.id.btnGetExtLoggingEnabled);
      btnGetExtLoggingEnabled.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View v) {
              if (mService != null) {
                  try {
                      mService.getExtLoggingEnabled();
                  } catch (RemoteException|NullPointerException|SecurityException e) {
                      Log.e(TAG, "LogdogDiagService.getExtLoggingEnabled error");
                  }
              }
          }
      });
  }
}