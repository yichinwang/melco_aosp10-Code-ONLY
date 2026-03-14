/*
 *******************************************************************************
 *
 * DeviceUpdateReceiver.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Handles OEM settings of device update commands:
 * - Enable, disable, or change the periodic check for updates
 * - Check for updates now
 *
 * Sends BL events:
 * D2B_SCOMO_DEVINIT_POLLING_ENABLE
 * D2B_SCOMO_DEVINIT_POLLING_DISABLE
 * D2B_SCOMO_DEVINIT_POLLING_CHANGE
 * D2B_CLIENT_STARTED
 * D2B_SESS_INITIATOR_USER_SCOMO
 */

package com.redbend.client;

import java.util.Iterator;
import java.util.Set;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;

import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.app.SmmReceive;
import com.redbend.app.CommonUtils;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;
/**
 * Handle intents coming from OEM regarding device update
 */
public class DeviceUpdateReceiver extends SmmReceive {

	public static final String INTENT_PREFIX = "SwmClient.";
	private static final String ENABLE_PERIODIC_CHECK_FOR_UPDATES = INTENT_PREFIX + "ENABLE_PERIODIC_CHECK_FOR_UPDATES";
	private static final String DISABLE_PERIODIC_CHECK_FOR_UPDATES = INTENT_PREFIX + "DISABLE_PERIODIC_CHECK_FOR_UPDATES";
	private static final String CHANGE_PERIODIC_CHECK_FOR_UPDATES = INTENT_PREFIX + "CHANGE_PERIODIC_CHECK_FOR_UPDATES";
	public static final String CHECK_FOR_UPDATES_NOW = INTENT_PREFIX + "CHECK_FOR_UPDATES_NOW";
	private static final String START_APPLICATION = INTENT_PREFIX + "START_APPLICATION";
	private static final String START_DATA_UPLOAD_EXT_TOOL = INTENT_PREFIX + "START_DATA_UPLOAD_EXT_TOOL";
	private static final String DEVICE_SPECIFIC_DATA_ERROR = INTENT_PREFIX + "DEVICE_SPECIFIC_DATA_ERROR";
	private static final String KEY_INTERVAL = "interval";
	private static final int INVALID_VALUE = -1;
	private static final String DATA_UPLOAD_INFORMATION_FILE = "data_upload.txt";

	private enum EmulatedEvent {
		INSERT_USB {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_USBUPD_USB_STATUS_RES");
				e.addVar(new EventVar("VAR_USB_STATUS", 1));
				String path = getFromIntent(intent, "Location");
				if(path != null) {
					e.addVar(new EventVar("VAR_USB_ROOT_PATH", path));
					sendEvent(ctx, ClientService.class, e);
				} else {
					Log.d(getClass().getSimpleName(), "Path to usb not provided");
				}
			}
		},
		UNPLUG_USB {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_USBUPD_USB_STATUS_RES");
				e.addVar(new EventVar("VAR_USB_STATUS", 0));
				e.addVar(new EventVar("VAR_USB_ROOT_PATH", ""));
				sendEvent(ctx, ClientService.class, e);
			}
		},
		SEND_VIN {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_DEV_ID_RESPONSE");
				String vin = getFromIntent(intent, "Vin");
				if(vin != null) {
					e.addVar(new EventVar("DMA_VAR_DEV_ID", vin));
					sendEvent(ctx, ClientService.class, e);
				} else {
					Log.d(getClass().getSimpleName(), "Vin not provided");
				}
			}
		},
		USB_INSTALL {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_USBUPD_UPDATE_REQ");
				sendEvent(ctx, ClientService.class, e);
			}
		},
		SCHEDULE {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_SCOMO_SCHEDULE");
				String date = getFromIntent(intent, "Date");
				if(date != null) {
					e.addVar(new EventVar("VAR_SCHEDULE_DATETIME", date));
				} else {
					Log.d(getClass().getSimpleName(), "Date not provided");
				}

				String endDate = getFromIntent(intent, "EndDate");
				if(endDate != null) {
					e.addVar(new EventVar("VAR_SCHEDULE_END_DATETIME", endDate));
				} else {
					Log.d(getClass().getSimpleName(), "EndDate not provided");
				}

				String immediate = getFromIntent(intent, "Immediate");
				if(immediate != null) {
					e.addVar(new EventVar("VAR_SCHEDULE_IMMEDIATE", Integer.parseInt(immediate)));
				} else {
					Log.d(getClass().getSimpleName(), "Information about immediate installation not provided");
				}
				sendEvent(ctx, ClientService.class, e);
			}
		},
        CANCEL_SCHEDULE {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_SCOMO_SCHEDULE_CANCEL");
                sendEvent(ctx, ClientService.class, e);
            }
        },
        GET_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_SCOMO_GET_ERC");
                String compId = getFromIntent(intent, "CompId");
                if (compId != null) {
                    e.addVar(new EventVar("VAR_SCOMO_DC_ID", compId));
                    sendEvent(ctx, ClientService.class, e);
                } else {
                    Log.d(getClass().getSimpleName(), "ComponentId not provided");
                }
            }
        },
        SET_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_SCOMO_SET_ERC");
                String compId = getFromIntent(intent, "CompId");
                String erc = getFromIntent(intent, "ExtCode");
                if (compId != null) {
                    e.addVar(new EventVar("VAR_SCOMO_DC_ID", compId));
                    if (erc == null) {
                        erc = "";
                    }
                    e.addVar(new EventVar("VAR_SCOMO_ERC", erc));
                    sendEvent(ctx, ClientService.class, e);
                } else {
                    Log.d(getClass().getSimpleName(), "ComponentId not provided");
                }
            }
        },
        GET_DP_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_SCOMO_GET_DP_ERC");
                sendEvent(ctx, ClientService.class, e);
            }
        },
        SET_DP_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_SCOMO_SET_DP_ERC");
                String erc = getFromIntent(intent, "ExtCode");
                if (erc == null) {
                    erc = "";
                }
                e.addVar(new EventVar("VAR_SCOMO_ERC", erc));
                sendEvent(ctx, ClientService.class, e);
            }
        },
        GET_DESCMO_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_DESCMO_GET_ERC");
                sendEvent(ctx, ClientService.class, e);
            }
        },
        SET_DESCMO_ERC {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new  Event("D2B_DESCMO_SET_ERC");
                String erc = getFromIntent(intent, "ExtCode");
                if (erc == null) {
                    erc = "";
                }
                e.addVar(new EventVar("VAR_DESCMO_ERC", erc));
                sendEvent(ctx, ClientService.class, e);
            }
        },
        MSG_STSTRK_REQUEST {
            @Override
            public void send(Context ctx, Intent intent) {
                Event e = new Event("D2B_MSG_STSTRK_REQUEST");
                String statusName = getFromIntent(intent, "StatusName");
                String statusData = getFromIntent(intent, "StatusData");

                if (statusName == null) {
                    statusName = "";
                }
                if (statusData == null) {
                    statusData = "";
                }

                e.addVar(new EventVar("VAR_STATUS_NAME", statusName));
                e.addVar(new EventVar("VAR_STATUS_DATA", statusData));
                sendEvent(ctx, ClientService.class, e);
           }
        },
		START_SELF_REPAIR {
			@Override
			public void send(Context ctx, Intent intent) {
				sendEvent(ctx, ClientService.class,
						new Event("D2B_SELF_REPAIR_HEALTH_CHECK_START")
						.addVar(new EventVar("DMA_VAR_HEALTH_CHECK_INITIATOR", 1)));

			}
		},
		POST_SETTINGS_STATUS {
			@Override
			public void send(Context ctx, Intent intent) {
				Event event = new Event("D2B_POST_SETTINGS_STATUS_RES");
				String result = getFromIntent(intent, "Result");

				if (result == null) result = "";


				int resultInt = 1; // 1 mean not valid
				try {
					resultInt = Integer.parseInt(result);
				} catch (NumberFormatException e) {
					e.printStackTrace();
				}

				event.addVar(new EventVar("VAR_POST_SETTINGS_STATUS_RESULT", resultInt));
				sendEvent(ctx, ClientService.class, event);
			}
		},
		CREATE_SNAPSHOT {
			@Override
			public void send(Context ctx, Intent intent) {
				sendEvent(ctx, ClientService.class,
						new Event("D2B_SNAPSHOT_REQ"));
			}
		},
		NIA {
			@Override
			public void send(Context ctx, Intent intent) {
				Event event = new Event("D2B_NET_NIA");
				String value = getFromIntent(intent, "Value");
				if(value != null) {
					event.addVar(new EventVar("DMA_VAR_NIA_MSG", value));
				} else { // Default value is NIA suspend
					event.addVar(new EventVar("DMA_VAR_NIA_MSG",//This is synchronica NIA. TODO: add option for callup NIA
							"010603C4AF870000000000000000000000000000000002F800400000010B73796E6368726F6E6963610104"));
				}
				sendEvent(ctx, ClientService.class, event);
			}
		},
        UNKNOWN {
        @Override
        public void send(Context ctx, Intent intent) {
            Log.d(getClass().getSimpleName(), "Unknown emulation event!");
        }
		},
		SCOMO_ACCEPT {
		@Override
		public void send(Context ctx, Intent intent) {
			Event e = new Event("D2B_SCOMO_ACCEPT");
			sendEvent(ctx, ClientService.class, e);
				}
		},
		SCOMO_CANCEL {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_SCOMO_CANCEL");
				sendEvent(ctx, ClientService.class, e);
			}
		},
		DATA_UPLOAD_CANCEL {
			@Override
			public void send(Context ctx, Intent intent) {
				Event e = new Event("D2B_DATA_UPLOAD_CANCEL");
				sendEvent(ctx, ClientService.class, e);
			}
		};

		public static EmulatedEvent fromEvent(String action) {
			if (action.equals("Emulation.InsertUsb"))
			{
				return EmulatedEvent.INSERT_USB;
			}
			if (action.equals("Emulation.UnplugUsb"))
			{
				return EmulatedEvent.UNPLUG_USB;
			}
			if (action.equals("Emulation.UsbInstall"))
			{
				return EmulatedEvent.USB_INSTALL;
			}
			if (action.equals("Emulation.Schedule"))
			{
				return EmulatedEvent.SCHEDULE;
			}
			if (action.equals("Emulation.CancelSchedule"))
			{
				return EmulatedEvent.CANCEL_SCHEDULE;
			}
			if (action.equals("Emulation.GetERC"))
			{
				return EmulatedEvent.GET_ERC;
			}
			if (action.equals("Emulation.SetERC"))
			{
				return EmulatedEvent.SET_ERC;
			}
			if (action.equals("Emulation.GetDpERC"))
			{
				return EmulatedEvent.GET_DP_ERC;
			}
			if (action.equals("Emulation.SetDpERC"))
			{
				return EmulatedEvent.SET_DP_ERC;
			}
			if (action.equals("Emulation.GetDescmoERC"))
			{
				return EmulatedEvent.GET_DESCMO_ERC;
			}
			if (action.equals("Emulation.SetDescmoERC"))
			{
				return EmulatedEvent.SET_DESCMO_ERC;
			}
			if (action.equals("Emulation.RequestDST"))
			{
				return EmulatedEvent.MSG_STSTRK_REQUEST;
			}
			if (action.equals("Emulation.StartSelfRepair"))
			{
				return EmulatedEvent.START_SELF_REPAIR;
			}
			if (action.equals("Emulation.PostSettingsStatus"))
			{
				return EmulatedEvent.POST_SETTINGS_STATUS;
			}
			if (action.equals("Emulation.ScomoAccept"))
			{
				return EmulatedEvent.SCOMO_ACCEPT;
			}
			if (action.equals("Emulation.ScomoCancel")) {
				return EmulatedEvent.SCOMO_CANCEL;
			}
			if (action.equals("Emulation.CreateSnapshot"))
			{
				return EmulatedEvent.CREATE_SNAPSHOT;
			}
			if (action.equals("Emulation.Nia"))
			{
				return EmulatedEvent.NIA;
			}
			if (action.equals("Emulation.DataUploadCancel"))
			{
				return EmulatedEvent.DATA_UPLOAD_CANCEL;
			}


			return EmulatedEvent.UNKNOWN;
		}

		protected String getFromIntent(Intent intent, String keyToFind ) {
			String toReturn = null;
			Bundle bundle = intent.getExtras();
			if (bundle != null) {
				Set<String> keys = bundle.keySet();
				Iterator<String> it = keys.iterator();
				while (it.hasNext()) {
					String key = it.next();
					if(key.equals(keyToFind)) {
						toReturn = "" + bundle.get(key);
					}
				}
			}
			return toReturn;
		}

		public abstract void send(Context ctx, Intent intent);
	}

	private static boolean isEmulatedEvent(String action)
	{
		return (action.equals("Emulation.InsertUsb")          ||
				action.equals("Emulation.UnplugUsb")          ||
				action.equals("Emulation.UsbInstall")         ||
				action.equals("Emulation.Schedule")           ||
				action.equals("Emulation.CancelSchedule")     ||
				action.equals("Emulation.GetERC")             ||
				action.equals("Emulation.SetERC")             ||
				action.equals("Emulation.GetDpERC")           ||
				action.equals("Emulation.SetDpERC")           ||
				action.equals("Emulation.GetDescmoERC")       ||
				action.equals("Emulation.SetDescmoERC")       ||
				action.equals("Emulation.RequestDST")	      ||
				action.equals("Emulation.PostSettingsStatus") ||
				action.equals("Emulation.ScomoAccept")        ||
				action.equals("Emulation.ScomoCancel")        ||
				action.equals("Emulation.StartSelfRepair")    ||
				action.equals("Emulation.CreateSnapshot")     ||
				action.equals("Emulation.Nia")				  ||
				action.equals("Emulation.DataUploadCancel"));
	}

	@Override
	public void onReceive(Context context, Intent intent) {
		String action = intent.getAction();

		if (action == null) {
			Log.d(LOG_TAG, "No action found!");
			return;
		}

		if(isEmulatedEvent(action)) {
			EmulatedEvent.fromEvent(action).send(context, intent);
		}

		Log.d(LOG_TAG, "onReceive action:" + action);
		if (!action.equals(ENABLE_PERIODIC_CHECK_FOR_UPDATES) &&
			!action.equals(DISABLE_PERIODIC_CHECK_FOR_UPDATES) &&
			!action.equals(CHANGE_PERIODIC_CHECK_FOR_UPDATES) &&
			!action.equals(START_APPLICATION) &&
			!action.equals(START_DATA_UPLOAD_EXT_TOOL) &&
			!action.equals(DEVICE_SPECIFIC_DATA_ERROR)) {
			return;
		}
		Log.d(LOG_TAG, "onReceive: "+ action);

		Event event = null;
		switch (action){
		case ENABLE_PERIODIC_CHECK_FOR_UPDATES:
			event = new Event("D2B_SCOMO_DEVINIT_POLLING_ENABLE");
			break;
		case DISABLE_PERIODIC_CHECK_FOR_UPDATES:
			event = new Event("D2B_SCOMO_DEVINIT_POLLING_DISABLE");
			break;
		case CHANGE_PERIODIC_CHECK_FOR_UPDATES:
			event = new Event("D2B_SCOMO_DEVINIT_POLLING_CHANGE");
			event.addVar(new EventVar("DMA_VAR_SCOMO_DEVINIT_NEW_POLLING_INTERVAL", intent.getIntExtra(KEY_INTERVAL, INVALID_VALUE)));
			break;
		case START_APPLICATION:
			event = new Event("D2B_CLIENT_STARTED");
			break;
		case START_DATA_UPLOAD_EXT_TOOL:
			String fileName = EmulatedEvent.fromEvent(action).getFromIntent(intent, "data_upload_file_name");
			if (fileName == null) {
				fileName = CommonUtils.readValueFromFile(LOG_TAG, DATA_UPLOAD_INFORMATION_FILE, "data_upload_file_name", "data_upload.zip");
			}
			String type = EmulatedEvent.fromEvent(action).getFromIntent(intent, "data_upload_type");
			if (type == null) {
				type = CommonUtils.readValueFromFile(LOG_TAG, DATA_UPLOAD_INFORMATION_FILE, "data_upload_type", "Data.Collection.1");
			}
			event = new Event("D2B_DATA_UPLOAD_START");
			event.addVar(new EventVar("DMA_VAR_DATA_UPLOAD_FILE_NAME", fileName));
			event.addVar(new EventVar("DMA_VAR_DATA_UPLOAD_TYPE", type));
			Log.d(LOG_TAG, "send event: D2B_DATA_UPLOAD_START, file name: " + fileName + ", file type: " + type);
			break;
		case DEVICE_SPECIFIC_DATA_ERROR:
			event = new Event("D2B_DEVICE_SPECIFIC_DATA_ERROR");
			break;
		default:
			break;
		}

		if (event != null) {
			sendEvent(context, ClientService.class,event);
		}
	}
}
