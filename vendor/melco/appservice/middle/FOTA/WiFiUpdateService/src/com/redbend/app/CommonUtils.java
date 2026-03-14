/*
 *******************************************************************************
 *
 * CommonUtils.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * General common utilities
 */

package com.redbend.app;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;


public class CommonUtils {
		
	public static String readValueFromFile(String logTag, String fileName, String inKey, String defaultValue) {
		String value = null;
		try(FileReader file = new FileReader(fileName)) {

			Properties props = new Properties();
			props.load(file);

			value = props.getProperty(inKey);
			if (value == null) {
				Log.d(logTag, "key not found - using default value.");
				value = defaultValue;
			}
			Log.d(logTag, "key is: " + inKey + ",  value is: " + value);

		} catch (FileNotFoundException e) {
			value = defaultValue;
			Log.d(logTag, "file : " + fileName + " was not found - using default value.");
		} catch (IOException e) {
			e.printStackTrace();
		}
		return value;
	}

}
