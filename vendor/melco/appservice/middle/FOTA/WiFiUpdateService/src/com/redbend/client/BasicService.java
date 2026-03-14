/*
 *******************************************************************************
 *
 * BasicService.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * Sends and receives events using intents to and from the BLL. Initializes the
 * SMM service and sets up the relevant resources.
 */

package com.redbend.client;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.TreeSet;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import android.content.ComponentName;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;

import com.redbend.app.EventIntentService;
import com.redbend.app.Event;
import com.redbend.app.EventVar;
import com.redbend.vdm.comm.VdmComm;
import com.redbend.vdm.comm.VdmCommException;
import com.redbend.vdm.comm.VdmCommFactory;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

/**
 * Send and receive events using intents to and from the BLL. Initialize the
 * SMM service and setup the relevant resources. Invoked after the device boots
 * up.
 */
public class BasicService extends EventIntentService
{
	private static final String INTENT_START_ACTION = "com.redbend.client.START_CLIENT";

	public static final String CLEAR_DATA_EVENT = "DMA_MSG_USER_CLEAR_DATA";
	public static final String STOP_CLIENT_EVENT = "DMA_MSG_STOP_CLIENT_SERVICE";
	
	private final static String LOG_TAG = "BasicService";
	
	private static final String INTENT_SET_ALARM = "com.redbend.client.SET_ALARM";
	private VdmComm m_comm;
	private static final int START_SMM_DELAY_MSEC = 5*1000; //5 seconds
	private static final String ALARM_ID = "alarmId";
	private AlarmManager m_alarmManager;
	
	private Map<String,Event> m_docEventsToSmm;
	private Map<String,Event> m_docEventsFromSmm;
	private AssetManager m_assets;
	private boolean m_enforceEventVarsValidate = false;

	private native void ipcSendEvent(byte msg[]);
	private native int initEngine(String filesDir, String configFile);
	private native void startSmm();	
	private native void destroyEngine();
	private native void stopSmm();
	private int m_initEngineResult = -1;

	private static List<Event> m_eventQueueBeforeEngineInit = new ArrayList<>();
	
	public static final String ASSETS_DIR = "files";
	public static final int BYTE_ARRAY_SIZE = 1024;
	public static final int SYS_CLOCK_MAX_COUNTER = 180;
	public static final int ERR_CODE_INVALID_SYS_TIME = 0x0014;//20;
	public static final String[] EXCLUDED_ASSET_FILES_FROM_REWRITE = new String[] { "tree.xml" };
	public static final String[] EXCLUDED_ASSET_FILES_FROM_COPY = new String[] { "tree.xml.txt" };
	public static final String[] ASSET_FILES_FOR_DELETE = new String[] { "L0.DEV_FCA_ROOT_CA.pem",
										"before_dm_conditions.xml",
										"cauth.bks",
										"libconfirmationevents.so",
										"installation_order.json",
										"installation_order.txt", // legacy config, switched to .json in 5fbbfb20
										"rollback_installation_order.json",
										"rollback_installation_order.txt", // legacy config, switched to .json in 5fbbfb20
										"dma_config.txt",
										"melcoca.bks",
										"tree.xml.txt"
										};

	private static Thread m_startupThread = null;

	/*
		This list is using as a white list of optional variables that not exist in the events.xml.
		1. DMA_VAR_EVENT_ID - This variable created by the Events Sync plugin. the plugin able to attach this variable to every event that sent from the Client to the DIL.
	 */
	public static List<String> optionalVariables = new ArrayList<>(
			Arrays.asList("DMA_VAR_EVENT_ID")
	);

	/**
	 * native function that is called by alarm receiver to inform SMM of expired alarm
	 * @param alarmId
	 */
	private native void alarmExpire(int alarmId);
	
	/**
	 * Alarm receiver - SMM uses alarms that identifies that a timeout occurred. This is not used by the 
	 * TIMEOUT SMM macro, but rather is used by the sync events.
	 * If an alarm was registered and expired then this receiver will be called by the OS. 
	 */
	private final BroadcastReceiver alarmReceiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			if(m_initEngineResult != 0) {
				return;
			}
			int alarmId = intent.getIntExtra(ALARM_ID, 0);

			if (alarmId != 0) {
				Log.i(LOG_TAG, "Alarm ID " + alarmId + " expired");
				alarmExpire(alarmId);
			}
		}
	};

	private final static Intent getAlarmIntent() {
		return new Intent(INTENT_SET_ALARM);
	}

	/** Called from JNI in order to set RTC alarm */
	protected void setAlarm(int id, int secs) {
		Intent i = getAlarmIntent();

		i.putExtra(ALARM_ID, id);
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.SECOND, secs);
		Log.i(LOG_TAG, "Setting Alarm ID " + id +" for " + cal.getTime());
		m_alarmManager.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
				PendingIntent.getBroadcast(this, id, i, PendingIntent.FLAG_UPDATE_CURRENT));
	}

	/** Called from JNI in order to reset RTC alarm */
	protected void resetAlarm(int id) {
		Intent i = getAlarmIntent();

		Log.i(LOG_TAG, "Resetting Alarm ID " + id);
		m_alarmManager.cancel(
			PendingIntent.getBroadcast(getApplicationContext(), id, i, PendingIntent.FLAG_UPDATE_CURRENT));
	}
	
	/**
	 * Initialize alarm mechanism which is used later by SMM 
	 */
	private void initializeAlarm() {
		m_alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
		registerReceiver(alarmReceiver, new IntentFilter(INTENT_SET_ALARM));
	}

	/**
	 * Will start SMM in a few seconds
	 */
	private void startDelayedSmm() {
		
		// In order to start SMM we need the IMEI (CR 177)
		// Sometimes in boot the IMEI is not ready
		// so wait a few seconds before inquire the IMEI and start the SMM
		try {
			Thread.sleep(START_SMM_DELAY_MSEC);
		} catch (InterruptedException e) {
			e.printStackTrace();
			// Restore interrupted state.
			Thread.currentThread().interrupt();
		}

		Log.d(LOG_TAG,"Running after delay:" + START_SMM_DELAY_MSEC);
				
		if (m_initEngineResult != 0) {
			return;
		}

		Context ctx = getApplicationContext();

		startSmm();

		// set Event Vars Validation
		Resources res = ctx.getResources();
		m_enforceEventVarsValidate = res.getBoolean(R.bool.enforceEventVarsValidation);
		Log.d(LOG_TAG,"Event vars validation is: " + m_enforceEventVarsValidate);
	}
	
	boolean validateEventVars(Map<String, Event> hash, Event ev) {
		
		/* return true for release version*/
		if (m_enforceEventVarsValidate == true)
		{
			Event docEvent = hash.get(ev.getName());
			if (ev.varsCount() == 0 && docEvent.varsCount() == 0) {
				return true;
			}
			
			// Validate all vars documented exist in event
			if (!validateEvents(ev, docEvent)) {
				Log.e(LOG_TAG,"##### Should this variable be optional??");
				return false;
			}				
			
			// Validate all vars in event are documented
			if (!validateEvents(docEvent, ev)) {
				Log.e(LOG_TAG,"##### Is this variable missing in document (events.xml) ??");
				return false;
			}
			
			Log.d(LOG_TAG, hash.getClass() + " " + ev.getClass());
		}
		return true;
	}

	private void doSendEvent(Event ev) {
		try {
			if (!validateEventVars(m_docEventsToSmm, ev)) {
				throw new IOException("The event is not validated");
			}
			ipcSendEvent(ev.toByteArray());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Send event from DIL to BLL 
	 */
	@Override
	protected void sendEvent(Event ev) {
		synchronized(this){
			if (m_initEngineResult != 0) {
				Log.e(LOG_TAG, "Engine is not initialized yet, keeping event " + ev.getName() + " in queue");
				m_eventQueueBeforeEngineInit.add(ev);
			} else {
				doSendEvent(ev);
			}
		}
	}
	
	/**
	 * Method called from JNI on UI event receive
	 * @param ev the event coming from the SMM
	 */
	protected void recvEvent(byte ev[])
	{
		if (m_initEngineResult != 0) {
			Log.d(LOG_TAG, "recvEvent will be skipped");
			return;
		}
		try {
			Event event = new Event(ev);
			if (!validateEventVars(m_docEventsFromSmm, event)) {
				throw new IOException("The event is not validated");
			}
			super.recvEvent(event);
		} catch (IOException e) {
			Log.e(LOG_TAG, "Error decoding received UI event");
		}
	}

	private static String[] getStringsArray(Map<String, Event> inArrayName){
		String[] array = new String[inArrayName.size()];
		inArrayName.keySet().toArray(array);
		return array;
	}
	
	private static TreeSet<String> parseXML(XmlResourceParser parser,
			String inArrayName) throws XmlPullParserException, IOException {
		
		String arrayName = null;
		TreeSet<String> outTreeSet = new TreeSet<String>();		
		int eventType = parser.getEventType();
		
		while (eventType != XmlPullParser.END_DOCUMENT) {
			String name = null;
			if (eventType == XmlPullParser.START_TAG) {
				name = parser.getName();
				if (name.equals("array")) {
					arrayName = parser.getAttributeValue(null, "name");
					Log.d(LOG_TAG, "parseXML::START_TAG->arrayName: "
							+ arrayName);
				} else if (arrayName != null && arrayName.equals(inArrayName)) {
					if (name.equals("eventName")) {
						String currentEventName = parser.nextText();
						outTreeSet.add(currentEventName);
						Log.d(LOG_TAG,
								"parseXML::START_TAG->add currentEventName: "
										+ currentEventName + " to String array");
					}
				} else {
					Log.d(LOG_TAG, "parseXML::START_TAG->unexpected condition");
				}
			}
			eventType = parser.next();
		}
		return outTreeSet;
	}
	
	private static boolean validateEvents(Event inEvent, Event inEventToValidate) {
		for (EventVar var : inEventToValidate.getVars()) {
			try	{
				if (var.getIsMandatory() == true) {
					inEvent.getVar(var.getName());
				}
			}catch(Exception e){
				Log.e(LOG_TAG,"##### Failed to find variable <" + var.getName() + "> in event <" + inEvent.getName() + ">.");
				return false;
			}
		}
		return true;
	}

	@Override
	public void onCreate()
	{

		int clockSyncCount = 0;
		m_startupThread = new Thread(){
			public void run(){
				onCreateThreadFunc();
			}
		};
		super.onCreate();
		// Update events coming and going from the service
		Resources res = getResources();
		XmlResourceParser parser =res.getXml(R.xml.events);
		XmlResourceParser parser2 =res.getXml(R.xml.events);
		m_docEventsToSmm = initDocumentedVars("eventsToSmm", parser);
		m_docEventsFromSmm = initDocumentedVars("eventsFromSmm", parser2);
		parser.close();
		parser2.close();

		String[] array = getStringsArray(m_docEventsFromSmm);
		for (String event : array)
			addEventFromSmm(event);

		array = getStringsArray(m_docEventsToSmm);
		for (String event : array)
			addEventToSmm(event);

		m_startupThread.start();
	}

	private void onCreateThreadFunc()
	{
		int clockSyncCount = 0;

		Log.d(LOG_TAG, "+onCreate");	
		Context context = getApplicationContext();
		// Init Eng mode service before use
		MelcoPL.connectEngModeService(context);
		if(!shouldCreateService(this))
		{
			Log.w(LOG_TAG, "********************************************************************");
			Log.w(LOG_TAG, "onCreate: running under Jsystem and file " + context.getExternalFilesDir(null) + "/stop_smm exists - not creating the service!!!");
			Log.w(LOG_TAG, "********************************************************************");
			Log.d(LOG_TAG, "-onCreate");
			return;
		}
		
		Log.d(LOG_TAG, "onCreate: creating the service!!!");
		m_assets = getAssets();
		try {
			createAssets(this);
		} catch (IOException e) {
			Log.e(LOG_TAG, "onCreate::Error reading the assets");
		}

		// load the needed shared libraries
		System.loadLibrary("smm");
		
		// initialize alarm mechanism which is used later by SMM  
		initializeAlarm();

		// initialize the engine
		String fileDir = MelcoPL.getFilesDir(this).toString();
		String dma_config_path = new File(fileDir, "dma_config.txt").toString();
		Log.d(LOG_TAG, "Initing SMM engine: " + fileDir + ", " + dma_config_path);
		m_initEngineResult = initEngine(fileDir, dma_config_path);
		/* Sometimes the system boots with the default time (1970), or a pre-defined time
		 * determined by the build and the correct time is updated after a few seconds delay.
		 * This causes the SWM client to stop working properly, and to some of the operations that started
		 * before the reboot to fail, therefore we check the time before the SMM starts:
		 * If the current system time doesn't seem reasonable (VDM_ERR_INVALID_SYS_TIME),
		 * we wait for a second and then check again, we do this in a loop 30 times
		 * to give a chance for the time to be updated. If it's still invalid after finishing
		 * the loop we fail the initialization and the client won't start.
		 * */
		while (m_initEngineResult == ERR_CODE_INVALID_SYS_TIME && clockSyncCount++ < SYS_CLOCK_MAX_COUNTER) {
			Log.w(LOG_TAG, "-onCreate::initEngine - invalid system time, waiting for clock synchronization, attempt=" + clockSyncCount);
			try{
				Thread.sleep(1000);
			}
			catch(InterruptedException e){
				e.printStackTrace();
				// Restore interrupted state.
				Thread.currentThread().interrupt();
			}
			
			m_initEngineResult = initEngine(fileDir, dma_config_path);
		}
		if (m_initEngineResult != 0) {
			Log.e(LOG_TAG, "-onCreate::initEngine - 0x" + Integer.toHexString(m_initEngineResult) + 
					" failed, return");
			stopSelf();
			return;
		}

		// initialize the communication PL
		try
		{
			m_comm = new VdmComm(new VdmCommFactory());
			m_comm.setConnectionTimeout(60);
		}
		catch (VdmCommException e)
		{
			e.printStackTrace();
		}
				
		// Start SMM
		startDelayedSmm();

		synchronized(this) {
			for (Event ev : m_eventQueueBeforeEngineInit) {
				doSendEvent(ev);
			}

			m_eventQueueBeforeEngineInit.clear();
		}

		Log.d(LOG_TAG, "-onCreate");

	}	

	private static Map<String, Event> initDocumentedVars(String inArrayName, XmlResourceParser parser) {
		Log.d(LOG_TAG, "+getStringsArray=>" + inArrayName);
		Map<String, Event> map = new HashMap<>();

		try {
			map = parseXML2(parser, inArrayName);
		} catch (XmlPullParserException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}		
		if(map.isEmpty()){
			Log.e(LOG_TAG, "-initDocumentedVars=>returns empty map");
		}
		Log.d(LOG_TAG, "-initDocumentedVars");
		return map;
	}
	
	private static HashMap<String, Event> parseXML2(XmlResourceParser parser,
			String inArrayName) throws XmlPullParserException, IOException {
		
		String arrayName = null;
		HashMap<String, Event> outTreeSet = new HashMap<String, Event>();		
		int eventType = parser.getEventType();
		Event event = null;
		while (eventType != XmlPullParser.END_DOCUMENT) {
			String name = null;
			if (eventType == XmlPullParser.START_TAG) {
				name = parser.getName();
				if (name.equals("array")) {
					arrayName = parser.getAttributeValue(null, "name");
					Log.d(LOG_TAG, "parseXML arrayName: "
							+ arrayName);
				} else if (arrayName != null && arrayName.equals(inArrayName)) {
					switch (name) {
					case "eventName":
						if (event != null) {
							outTreeSet.put(event.getName(), event);
						}
						String currentEventName = parser.nextText();
						event = new Event(currentEventName);
					    break;
					case "varName":
						String isValidate = parser.getAttributeValue(null, "validate");
						String varName = parser.nextText();
						if (event != null) {
							if (isValidate == null || isValidate.equals("true")){ 
								event.addVar(new EventVar(varName, 0, true));
							}
							else {
								event.addVar(new EventVar(varName, 0, false));
							}
						}
						break;
					default:
						break;
					}
				}
					
			}
			eventType = parser.next();
		}
		if (event != null) {
			outTreeSet.put(event.getName(), event);
		}
		return outTreeSet;
	}

	/**
	 * Stop the service and the engine/SMM
	 */
    @Override
	protected void shutdown() {
    	if (m_initEngineResult == 0)
    	{
    		destroyEngine();
    		stopSmm();
    	}
    	Log.d("BasicService", "-shutdown()");
 	}
    
	@Override
	public void onDestroy() {
		super.onDestroy();
		try {
			unregisterReceiver(alarmReceiver);
		} catch (IllegalArgumentException e) {
			// we dont really care if there was exception or not - we just 
			// dont want to crash. An exception could occur if the receiver 
			// was not register before calling the unregisterReceiver method.
		}
		Log.d("BasicService", "-onDestroy()");
	}
	
	private static void copyFiles(InputStream in, File outFile) throws IOException
	{
		try(FileOutputStream out = new FileOutputStream(outFile))//open file in files dir
		{
			byte[] buffer = new byte[BYTE_ARRAY_SIZE];
			int count;
			while ((count = in.read(buffer)) != -1) {
				out.write(buffer, 0, count);
			}
		} catch (FileNotFoundException e) {
			Log.d(LOG_TAG, new Exception().initCause(e).getCause().toString());
			throw e;
		} catch (IOException e) {
			Log.d(LOG_TAG, new Exception().initCause(e).getCause().toString());
			throw e;
		}
	}

	/**
	 * Look in the assets folder in the APK -
	 * remove ASSET_FILES_FOR_DELETE files in the application working folder
	 * and then copy all files from assets to the working folder (excluding files
	 * specified by EXCLUDED_ASSET_FILES_FROM_COPY).
	 * @param ctx application context
	 * @throws IOException
	 */
	public void createAssets(Context ctx) throws IOException
	{
		final String FUNC_NAME = new Exception().getStackTrace()[0].getMethodName() + ":: ";

		UAHelper.setUAType(UAHelper.UAType.WIFI);
		File dstDir = MelcoPL.getFilesDir(ctx);
		String dstPath = dstDir.getAbsolutePath();

		Log.d(LOG_TAG, FUNC_NAME + "Delete files: " + ASSET_FILES_FOR_DELETE);
		deleteFiles(dstDir, false);

		List<String> excludedFilesFromCopy = Arrays.asList(EXCLUDED_ASSET_FILES_FROM_COPY);
		List<String> excludedFilesFromRewrite = Arrays.asList(EXCLUDED_ASSET_FILES_FROM_REWRITE);

		String assetsFiles[] = m_assets.list(ASSETS_DIR);
		for (String assetsFileName : assetsFiles) {

			Log.d(LOG_TAG, FUNC_NAME + "Found assets file: " + assetsFileName);

			if (excludedFilesFromCopy.contains(assetsFileName)) {
				Log.d(LOG_TAG, FUNC_NAME + "Assets file '" + assetsFileName +
						"' is excluded from coping process");
				continue;
			}

			File dstFile = new File(dstPath, assetsFileName);

			boolean isDstFileExists = dstFile.exists();
			Log.d(LOG_TAG, FUNC_NAME + "File: '" + assetsFileName + "' " +
					(isDstFileExists ?  "" : "not") + " exists on the disk" +
					(isDstFileExists ?  " and was not changed" : ""));
			if (isDstFileExists) {
				// file exists and it was not deleted
				if (excludedFilesFromRewrite.contains(assetsFileName)) {
					Log.d(LOG_TAG, FUNC_NAME + "Assets file '" + assetsFileName +
							"' is excluded from copy process (rewrite is prohibited)");
					continue;
				}
			}

			try (InputStream srcFile = m_assets.open(ASSETS_DIR + File.separator + assetsFileName) ) {
				copyFiles(srcFile, dstFile);
				Log.d(LOG_TAG, FUNC_NAME + "File: '" + assetsFileName +"' copied");
			}
		}
	}

	private static void deleteFiles(File inDir, boolean FullCleanup) {	
		if (inDir == null) {
			return;
		}
		List<String> filesForDelete = Arrays.asList(ASSET_FILES_FOR_DELETE);

		Log.d(LOG_TAG, "+deleteFiles::dir name is " + inDir.getName());
		if (inDir.isDirectory()) {
			Log.d(LOG_TAG, "Is a dir");
			String[] children = inDir.list();
			for (int i = 0; i < children.length; i++) {
				if (FullCleanup || filesForDelete.contains(children[i])) {
					boolean isDeleted = new File(inDir, children[i]).delete();
					Log.d(LOG_TAG, "deleteFiles:: " + children[i] + (isDeleted ? " " : " not ") + "deleted");
				}
			}
		}
		Log.d(LOG_TAG, "-deleteFiles");
	}

	private void sendStopClientServiceEvent(){
		Event event = new Event(STOP_CLIENT_EVENT);
		Intent i = event.createIntent();
		i.setComponent(new ComponentName(getApplicationContext(), "com.redbend.client.ClientService"));
		startService(i);
	}

	@Override
	protected boolean processEvent(Event ev) {
		String eventName = ev.getName();

		if (!CLEAR_DATA_EVENT.equals(eventName)) {
			return false;
		}

		shutdown();
		//now stop client service
		sendStopClientServiceEvent();	
		deleteUserData();
		stopSelf();
		return true;
	}

	private void deleteUserData()
	{
		Log.d(LOG_TAG, "+deleteUserData");
		deleteFiles(MelcoPL.getFilesDir(this), true);
		Log.d(LOG_TAG, "-deleteUserData");
	}
	
	
	/**
	 * Check if swmc_settings::isJsystem is true, if so - check if the back door file stop_smm exist in the SD card - if the file exists 
	 * don't create the service. This code is is used by automation in order to be able to stop the services, without this method the services will start again 
	 * after every process kill.
	 * 
	 * @param  ctx  application context
	 * @return      true if service should be started, else the service will be stopped
	 */
	static public boolean shouldCreateService(Context ctx){
		Resources res = ctx.getResources();
		boolean isJsystem = res.getBoolean(R.bool.isJsystem);
		Log.d(LOG_TAG, "is" + (isJsystem ? " " : " NOT ") + "running under Jsystem");
		if(isJsystem) 
		{
			File file = new File(ctx.getExternalFilesDir(null),
				"stop_smm");
			if(file.exists()) {
				return false;
			}
		}
		return true;
	}
}
