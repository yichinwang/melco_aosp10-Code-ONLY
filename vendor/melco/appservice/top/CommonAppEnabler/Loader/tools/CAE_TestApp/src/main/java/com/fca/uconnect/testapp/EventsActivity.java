/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import static com.fca.uconnect.managers.IAppEventManager.ACTION_ACTIVATE_TOUCH_EVENTS;
import static com.fca.uconnect.managers.IAppEventManager.ACTION_DEACTIVATE_TOUCH_EVENTS;
import static com.fca.uconnect.managers.IAppEventManager.ACTION_ACTIVATE_KEY_EVENTS;
import static com.fca.uconnect.managers.IAppEventManager.ACTION_DEACTIVATE_KEY_EVENTS;
import static com.fca.uconnect.managers.IAppEventManager.ACTION_ACTIVATE_SCREEN_EVENTS;
import static com.fca.uconnect.managers.IAppEventManager.ACTION_DEACTIVATE_SCREEN_EVENTS;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import java.util.HashSet;
import java.util.Set;

public class EventsActivity extends Activity {

    private final static String switchExtraEventName = "eventName";

    private enum EVENTS {
        TOUCH,
        KEY,
        SCREEN
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initNavButtonsView();
    }

    private void initNavButtonsView() {
        final LinearLayout navButtonsLayout = findViewById(R.id.navButtonsLayout);

        final LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        final Button returnToMainActivity = new Button(this);
        returnToMainActivity.setLayoutParams(layoutParams);

        final Button eventsStatus = new Button(this);
        eventsStatus.setLayoutParams(layoutParams);

        returnToMainActivity.setText("Return to MainActivity");
        returnToMainActivity.setOnClickListener(view -> {
            startActivity(new Intent(this, MainActivity.class));
        });

        eventsStatus.setText("Events status");
        eventsStatus.setOnClickListener(view -> {
            initSwitches();
        });

        navButtonsLayout.addView(returnToMainActivity);
        navButtonsLayout.addView(eventsStatus);
    }

    private void initSwitches() {
        final LinearLayout guiListLayout = findViewById(R.id.GuiListLayout);

        // remove all content of layout in order to reinitialize
        guiListLayout.removeAllViews();

        // create the layout params that will be used to define how your
        // button will be displayed
        final LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        for (EVENTS event : EVENTS.values()) {
            LinearLayout switchesLayout = new LinearLayout(this);
            switchesLayout.setOrientation(LinearLayout.HORIZONTAL);
            switchesLayout.setLayoutParams(layoutParams);

            LinearLayout swText = new LinearLayout(this);

            final Switch sw = new Switch(this);
            sw.setLayoutParams(layoutParams);

            final TextView text = new TextView(this);
            text.setText(event.toString());

            // put key name of the list element (manager or method name) to extras in order to
            // retrieve it when button is pressed.
            Bundle bundle = sw.getInputExtras(true);
            bundle.putString(switchExtraEventName, event.toString());

            sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                    // TODO: consider moving to separate thread (at least)
                    Intent intent = new Intent();
                    String action = "";
                    String activeSwitch = compoundButton.getInputExtras(false).getString(
                            switchExtraEventName);
                    if (EVENTS.TOUCH.toString().equals(activeSwitch)) {
                        action = b ? ACTION_ACTIVATE_TOUCH_EVENTS : ACTION_DEACTIVATE_TOUCH_EVENTS;
                    } else if (EVENTS.KEY.toString().equals(activeSwitch)) {
                        action = b ? ACTION_ACTIVATE_KEY_EVENTS : ACTION_DEACTIVATE_KEY_EVENTS;
                    } else if (EVENTS.SCREEN.toString().equals(activeSwitch)) {
                        action = b ? ACTION_ACTIVATE_SCREEN_EVENTS : ACTION_DEACTIVATE_SCREEN_EVENTS;
                    }
                    intent.setAction(action);
                    sendBroadcast(intent);
                }
            });

            swText.addView(sw);
            swText.addView(text);

            switchesLayout.addView(swText);
            guiListLayout.addView(switchesLayout);
        }
    }
}
