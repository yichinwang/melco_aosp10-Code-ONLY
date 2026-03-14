/*
 *******************************************************************************
 *
 * GenericInstallerIpl.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.io.Reader;

import android.content.Context;
import android.content.res.Resources;

import com.redbend.ComponentInfo;
import com.redbend.SwmcInstallerHelper;
import com.redbend.client.GenericInstallerHandler.GenericInstallDCInfo;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class GenericInstallerIpl {

	public final static String TAG = "GenericInstallerIpl";

	private SwmcInstallerHelper m_helper = null;
	public static String GenericInstallerProp = "com.redbend.client.gi";
	private static boolean m_giEnabled;
	public GenericInstallerIpl(Context ctx) {
		m_helper = new SwmcInstallerHelper(ctx);
		Resources res = ctx.getResources();
		m_giEnabled= res.getBoolean(R.bool.isGenericInstallerSimEnabled);
	}

	public String getNextComponent(int type, int[] iter) {
		if (!m_giEnabled) {
			return null;
		}
		Log.d(TAG, "getNextComponent type=" + type + " index=" + iter[0]);
		return m_helper.getNextComponent(iter);
	}

	public ComponentInfo getComponentAttribute(int type, String componentId) {
		if (!m_giEnabled) {
			return null;
		}
	    Log.d(TAG, "getComponentAttribute type=" + type + "componentId=" + componentId);
		return m_helper.getComponentAttribute(componentId);
	}

	public static int moveDC(GenericInstallDCInfo info) {
	
		Log.d(TAG, "moveDC");
		int ret = 0;
		String dcPath = getDCfile(info);
		if (dcPath != null){
			String dcTargetPath = "tmp"; // For this demo target location is tmp in CWD.
			
			Log.d(TAG, "Moving " + dcPath + " to " + dcTargetPath);
			
			ret = runProcess("mkdir", dcTargetPath) ? 0 : 0x0201;
			ret = runProcess("mv", dcPath, dcTargetPath) ? 0 : 0x0202;
		}
		else{
			ret = 0x0202;
		}

		return ret;
	}

	public static String getDCfile(GenericInstallDCInfo info) {
		int readBytes = 0;
		int bufferSize = 8192;
		byte[] buf = new byte[bufferSize];
		long bytesToCopy = info.dcLength;
		String dpLocation = info.dpLocation;
		int index = dpLocation.lastIndexOf("/");
		String dcPath = dpLocation.substring(0, index) + "/" + info.dcId;
		File f = new File(dpLocation);
		long availableSpace = f.getUsableSpace(); 

		Log.d(TAG, "DC path = " + dcPath + "DC length = " + bytesToCopy
				+ " bufferSize = " + bufferSize + "Available usable space on device = " + availableSpace);
		
		if (bytesToCopy >= availableSpace) {
			Log.e(TAG, "there isn't enough space on the device");
			return null;
		}

		try(RandomAccessFile fin = new RandomAccessFile(info.dpLocation, "r");
			RandomAccessFile fout = new RandomAccessFile(dcPath, "rw")) {
			fin.seek(info.dcOffset);

			//Start copy component from DP into the target file
			while (bytesToCopy > 0) {
				readBytes = fin.read(buf);
				if (readBytes != -1) {
					fout.write(buf,0,(int)(bytesToCopy < readBytes ? bytesToCopy : readBytes));
					bytesToCopy -= readBytes;
				} else {
					Log.e(TAG, "unexpected end of file");
				}
			}
			File file = new File(dcPath);
			file.setReadable(true, false);
			file.setExecutable(true, false);

		} catch (Exception e) {
			Log.d(TAG, Log.getStackTraceString(e));
			return null;
		}

		Log.d(TAG, "-getDCfile ");
		return dcPath;
	}

	private static boolean runProcess(String... cmd) {
		boolean ret = true;
		StringBuilder command = new StringBuilder();

		for (String c : cmd) {
			command.append(' ');
			command.append(c);
		}
		command.deleteCharAt(0);

		try {
			Process process = new ProcessBuilder().command(cmd)
					.redirectErrorStream(true).start();

			Reader reader = new InputStreamReader(process.getInputStream());
			int chr;
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			while ((chr = reader.read()) != -1) {
				out.write(chr);
			}
			String str = out.toString("UTF-8");
			out.close();
			reader.close();
			Log.d(TAG, "runProcess buffer: " + str);
			ret = str.contains("Failure") ? false : true;

			Log.i(TAG, "Finished executing '" + command + "', ret=" + ret);
			process.destroy();

		} catch (IOException e) {
			// TODO Auto-generated catch block
			Log.e(TAG, Log.getStackTraceString(e));
		}
		return ret;
	}
}
