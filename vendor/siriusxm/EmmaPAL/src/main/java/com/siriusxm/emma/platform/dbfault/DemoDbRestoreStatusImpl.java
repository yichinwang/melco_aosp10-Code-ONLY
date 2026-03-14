package com.siriusxm.emma.platform.dbfault;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.os.Environment;
import android.util.Log;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.io.InputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;

public class DemoDbRestoreStatusImpl implements IDbRestoreStatus {
    public static final String TAG = DemoDbRestoreStatusImpl.class.getSimpleName();

    private Context mContext;
    private DbRestoreState m_dbRestoreStatus = DbRestoreState.NOT_STARTED;
    private String m_currentService;
    private Status m_status = Status.OPERATION_OK;
    private Deque<String> m_restoreServiceQueue = new LinkedList<String>();
    private Map<String, DbRestoreState> s_restoreMap = new HashMap<String, DbRestoreState>();
    private String m_serviceInProcess;
    private AtomicBoolean m_listeningForChanges = new AtomicBoolean(false);
    private AtomicBoolean m_listeningForRestoreRequest = new AtomicBoolean(false);
    private Thread m_changeRefresher;
    private Thread m_restoreRefresher;
    private static final int s_statusRefreshTime = 1000;
    private static final int s_restoreRefreshTime = 3000;
	
    public DemoDbRestoreStatusImpl(Context context) {
        mContext = context;
    }

    private void startRefreshThread() {
        Log.d(TAG,"startRefreshThread");
        if (m_changeRefresher == null) {
            m_changeRefresher = new Thread() {
                @Override
                public void run() {
                    while(m_listeningForChanges.get()) {
                        Log.d(TAG,"ListeningForChanges changed: val " + m_listeningForChanges.get());

                        if (isRestoreStatusChanged()) {
                            Log.d(TAG,"Calling onSXeDbStatusChanged");
                            onSXeDbStatusChanged();
                        } else {
                            // publish current status periodically
                            DbRestoreStatus.INSTANCE.updateProgress(m_currentService);
                        }
                        // statusRefreshTimes
                        try {
                           Thread.sleep(s_statusRefreshTime);
                        } catch (InterruptedException e) {
                           Log.e(TAG, "StatusRefreshTime Exception: " + e);
                        }
                    }
                    Log.d(TAG,"Stopping the ChangeRefresher Thread");
                    m_changeRefresher = null;
                }
            };
            m_changeRefresher.start();
        }
    }

    private void stopRefreshThread() {
        Log.d(TAG,"stopRefreshThread");
        m_listeningForChanges.set(false);
        if (m_changeRefresher != null) {
            m_changeRefresher.interrupt();
        }
    }

    private void startRestoreThread() {
        Log.d(TAG,"startRestoreThread");
        if (m_restoreRefresher == null) {
            m_restoreRefresher = new Thread() {
                @Override
                public void run() {
                    while(m_listeningForRestoreRequest.get()) {
                        Log.d(TAG,"m_listeningForRestoreRequest changed: val " + m_listeningForRestoreRequest.get());

                        if (m_currentService != null && !m_currentService.isEmpty() && m_dbRestoreStatus == DbRestoreState.NOT_STARTED) {
                            Log.d(TAG,"Calling handleRestoreRequest");
                            handleRestoreRequest();
                        }
                        // statusRefreshTimes
                        try {
                            Thread.sleep(s_restoreRefreshTime);
                        } catch(InterruptedException e) {
                            Log.d(TAG,"RestoreRefreshTime Exception: " + e);
                        }
                    }
                    Log.d(TAG,"Stopping the RestoreRefresher Thread");
                    m_restoreRefresher = null;
                }
            };
            m_restoreRefresher.start();
        }
    }

    private void stopRestoreThread() {
        Log.d(TAG,"stopRestoreThread");
        m_listeningForRestoreRequest.set(false);
         if (m_restoreRefresher != null) {
            m_restoreRefresher.interrupt();
        }
    }
	
    @Override
    public DbRestoreState getSXeDbStatus(byte[] service) {
        Log.d(TAG, "getSXeDbStatus");
        DbRestoreState outRestoreStatus = DbRestoreState.NOT_STARTED;

        // convert service in byte array to String.
        String inputService = new String(service);
        Log.d(TAG, "getSXeDbStatus:: InputService = " + inputService);

        // if current service is same as the given service, then pass current status
        if (m_currentService.equalsIgnoreCase(inputService)) {
            outRestoreStatus = m_dbRestoreStatus;
            return outRestoreStatus;
        }

        // if current service is not same as the given service, then check RestoreServiceQueue and return the status
        Iterator iterator = m_restoreServiceQueue.iterator();
        while(iterator.hasNext()) {
            String svc = (String) iterator.next();
            if (svc.equalsIgnoreCase(inputService)) {
                return outRestoreStatus;
            }
        }
        return DbRestoreState.FAILURE;
    }

    @Override
    public Status restoreSXeDb(byte[] service) {
        String inputService = new String(service);
        Log.d(TAG, "restoreSXeDb:: InputService = " + inputService);
        return addServiceToQueue(inputService);
    }

    private boolean isRestoreStatusChanged() {
        Log.d(TAG,"isRestoreStatusChanged()");
        if (m_status != Status.OPERATION_OK) {
            Log.d(TAG,"isRestoreStatusChanged() returning false because m_status");
            return false;
        }

        DbRestoreState old = m_dbRestoreStatus;

	if (m_serviceInProcess != null && (!m_serviceInProcess.isEmpty())) {
            if (!m_currentService.equalsIgnoreCase(m_serviceInProcess)) {
                // was the file updated after restoration finish?
                Log.d(TAG,"isRestoreStatusChanged() returning false because currentService and serviceInProcess doesn't match");
                return false;
            }

            // read restoration status
            if (!m_serviceInProcess.isEmpty()) {
                if (s_restoreMap.containsKey(m_serviceInProcess)) {
                    m_dbRestoreStatus = s_restoreMap.get(m_serviceInProcess);
                    Log.d(TAG,"isRestoreStatusChanged() serviceInProcess = " + m_serviceInProcess + ", restoreStatus: " + m_dbRestoreStatus);
                }
            }
	}
        Log.d(TAG,"isRestoreStatusChanged() oldStatus = " + old + ", restoreStatus: " + m_dbRestoreStatus);
        return old != m_dbRestoreStatus;
    }

    private Status addServiceToQueue(final String service) {
        Log.d(TAG, "addServiceToQueue:: InputService = " + service);
        if ((!m_restoreServiceQueue.isEmpty()) && isServiceInQueue(service)) {
            return Status.OPERATION_ERROR;
        }

        if ((m_restoreServiceQueue.isEmpty()) && ((m_currentService == null) || ((m_currentService != null) && (m_currentService.isEmpty())))) {
            m_currentService = service;
            updateStatusFile(m_currentService, DbRestoreState.NOT_STARTED);
        }
        else {
            m_restoreServiceQueue.add(service); //This should be catched by listenForRestoreRequestThread.
        }
        m_listeningForChanges.set(true);
        m_listeningForRestoreRequest.set(true);
        startRefreshThread();
        startRestoreThread();
        return Status.OPERATION_OK;
    }

    private boolean isServiceInQueue(final String service) {
        Iterator iterator = m_restoreServiceQueue.iterator();
        while(iterator.hasNext()) {
            String svc = (String) iterator.next();
            if (svc.equalsIgnoreCase(service)) {
                return true;
            }
        }

        if (m_currentService != null && (!m_currentService.isEmpty()) && m_currentService.equalsIgnoreCase(service)) {
            return true;
        } else {
            return false;
        }
    }

    private void onSXeDbStatusChanged() {
        Log.d(TAG, "onSXeDbStatusChanged");

        DbRestoreStatus.INSTANCE.statusChanged(m_currentService);

        if (m_dbRestoreStatus == DbRestoreState.COMPLETED) {
            shiftQueue();
        }
    }

    private void shiftQueue() {
        m_dbRestoreStatus = DbRestoreState.NOT_STARTED;
        s_restoreMap.remove(m_currentService);
        if (m_restoreServiceQueue.isEmpty()) {
            stopRefreshThread();
            stopRestoreThread();
            m_currentService = "";
        }
        else {
            m_currentService = m_restoreServiceQueue.peekFirst();
            m_restoreServiceQueue.pollFirst();
        }
        updateStatusFile(m_currentService, m_dbRestoreStatus);
    }

    private void updateStatusFile(String service, DbRestoreState restoreStatus) {
        s_restoreMap.put(service, restoreStatus);
        Log.d(TAG, "updateStatusFile:: CurrentService: " + m_currentService + ",Restored Service: " + service + ", and status is " + restoreStatus);
    }

    private void handleRestoreRequest() {
        // some mapping for service name
        m_serviceInProcess = m_currentService;
        updateStatusFile(m_currentService, DbRestoreState.IN_PROGRESS);
        // Implement your own logic to handle the db restoration.
        // unzip the SXeBaselines and set the DbRestoreStatus as COMPLETED. This should be catched by listenForRestoreRequestThread.
        String zipFile = mContext.getExternalFilesDir(null).getAbsolutePath() + "/sirius-xm/resources.zip"; //your zip file location
        String unzipLocation =  mContext.getExternalFilesDir(null).getAbsolutePath() + "/sirius-xm/"; // destination folder location
        boolean unzipStatus = unpackZip(unzipLocation, zipFile);
        //boolean unzipStatus = untar(unzipLocation, zipFile);
        Log.d(TAG,"UnZip Status: " + unzipStatus);
        if (unzipStatus) {
            updateStatusFile(m_currentService, DbRestoreState.COMPLETED);
            m_status = Status.OPERATION_OK;
        } else {
            m_status = Status.OPERATION_ERROR;
            updateStatusFile(m_currentService, DbRestoreState.FAILURE);
        }
    }

    private static boolean unpackZip(String path, String zipname)
    {       
        InputStream is;
        ZipInputStream zis;
        try 
        {
            is = new FileInputStream(zipname);
            zis = new ZipInputStream(new BufferedInputStream(is));          
            ZipEntry ze;

            ze = zis.getNextEntry();

            while((ze = zis.getNextEntry()) != null) 
            {
                Log.d(TAG, "Decompress-Unzipping " + ze.getName());
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int count;

                String filename = ze.getName();
                FileOutputStream fout = new FileOutputStream(path + filename);

                // reading and writing
                while((count = zis.read(buffer)) != -1) 
                {
                    baos.write(buffer, 0, count);
                    byte[] bytes = baos.toByteArray();
                    fout.write(bytes);             
                    baos.reset();
                }

                fout.close();               
                zis.closeEntry();
            }
            zis.close();
        } 
        catch(IOException e)
        {
            e.printStackTrace();
            return false;
        }
        return true;
    }
}
