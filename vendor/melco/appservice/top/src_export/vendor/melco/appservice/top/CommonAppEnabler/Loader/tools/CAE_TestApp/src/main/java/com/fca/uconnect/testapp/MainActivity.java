/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import android.app.ActionBar.LayoutParams;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.widget.Button;
import android.widget.LinearLayout;

import java.util.Set;

public class MainActivity extends Activity {

    private MainService.MainServiceBinder mService;
    private String lastChosenManagerKeyName = "";

    private static final String btnExtrasKeyName = "keyname";

    private enum GuiListType {
        MANAGERS,
        METHODS,
    }

    private final ServiceConnection mConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className,
                                       IBinder service) {
            mService = (MainService.MainServiceBinder) service;

            // once MainService is bound, we can initialize GUI
            new Thread(() -> {
                Set<String> managers = mService.getAvailableCaeManagers();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        initMainView(managers, GuiListType.MANAGERS);
                    }
                });
            }).start();
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // initialize navigation buttons to be able to return to the list of managers
        initNavButtonsView();

        // start MainService once MainActivity is created
        // MainService is supposed to stop itself when request acquired
        startForegroundService(new Intent(this, MainService.class));
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Bind to MainService
        Intent intent = new Intent(this, MainService.class);
        bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        unbindService(mConnection);
    }

    private void initNavButtonsView() {
        final LinearLayout navButtonsLayout = findViewById(R.id.navButtonsLayout);

        final LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);

        final Button returnToManagersListBtn = new Button(this);
        returnToManagersListBtn.setLayoutParams(layoutParams);

        final Button connectedManagersBtn = new Button(this);
        connectedManagersBtn.setLayoutParams(layoutParams);

        final Button canManagersBtn = new Button(this);
        canManagersBtn.setLayoutParams(layoutParams);

        final Button eventsActivityBtn = new Button(this);
        eventsActivityBtn.setLayoutParams(layoutParams);

        returnToManagersListBtn.setText("Return to managers list");
        returnToManagersListBtn.setOnClickListener(view -> {
            Button pressedBtn = (Button) view;
            initMainView(mService.getAvailableCaeManagers(), GuiListType.MANAGERS);
        });

        connectedManagersBtn.setText("Connected Managers Only");
        connectedManagersBtn.setOnClickListener(view -> {
            Button pressedBtn = (Button) view;
            initMainView(mService.getAvailableConnectedManagers(), GuiListType.MANAGERS);
        });

        canManagersBtn.setText("CAN Managers Only");
        canManagersBtn.setOnClickListener(view -> {
            Button pressedBtn = (Button) view;
            initMainView(mService.getAvailableCANManagers(), GuiListType.MANAGERS);
        });

        eventsActivityBtn.setText("Go to EventsActivity");
        eventsActivityBtn.setOnClickListener(view -> {
            Intent intent = new Intent(this, EventsActivity.class);
            startActivity(intent);
        });

        navButtonsLayout.addView(returnToManagersListBtn);
        navButtonsLayout.addView(connectedManagersBtn);
        navButtonsLayout.addView(canManagersBtn);
        navButtonsLayout.addView(eventsActivityBtn);
    }

    // initialize GUI with list of available uconect managers
    // on click, all declared methods of this managers must be shown
    private void initMainView(Set<String> elementsList, GuiListType guiType) {
        final LinearLayout guiListLayout = findViewById(R.id.GuiListLayout);

        // remove all content of layout in order to reinitialize
        guiListLayout.removeAllViews();

        // create the layout params that will be used to define how your
        // button will be displayed
        final LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);

        for (String element : elementsList) {
            LinearLayout managerButtonsLayout = new LinearLayout(this);
            managerButtonsLayout.setOrientation(LinearLayout.HORIZONTAL);
            managerButtonsLayout.setLayoutParams(layoutParams);

            // add button to start an activity
            final Button btn = new Button(this);
            btn.setLayoutParams(layoutParams);

            // put key name of the list element (manager or method name) to extras in order to
            // retrieve it when button is pressed.
            Bundle bundle = btn.getInputExtras(true);
            bundle.putString(btnExtrasKeyName, element);

            if (guiType == GuiListType.MANAGERS) {
                btn.setText("Open " + element);
                btn.setOnClickListener(view -> {
                    Button pressedBtn = (Button) view;
                    Bundle extras = pressedBtn.getInputExtras(false);
                    lastChosenManagerKeyName = extras.getString(btnExtrasKeyName);
                    // List all available methods (including AIDL) of the chosen manager
                    initMainView(mService.getAvailableMethods(lastChosenManagerKeyName),
                            GuiListType.METHODS);
                });
            } else if (guiType == GuiListType.METHODS) {
                btn.setText("Invoke " + element);
                btn.setOnClickListener(view -> {
                    Button pressedBtn = (Button) view;
                    Bundle extras = pressedBtn.getInputExtras(false);
                    // Invoke the chosen method with default parameters
                    mService.processGuiRequest(lastChosenManagerKeyName,
                            extras.getString(btnExtrasKeyName));
                });
            }

            managerButtonsLayout.addView(btn);
            guiListLayout.addView(managerButtonsLayout);
        }
    }
}
