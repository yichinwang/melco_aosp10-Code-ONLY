/*
 *******************************************************************************
 *
 * RbDebugUtils.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;

import java.io.*;

public class RbDebugUtils {

	
	/**
	 * Read entire file content into a string.
	 *  
	 * @param filename file containing the string value
	 * 
	 * @return 	file content as string (empty string if file is empty) or
	 * 			null on error
	 */
	public static String readStringValue(String filename) {
		try  {
			char[] buf = new char[1024];
			int count = readFile(filename, buf);
			return String.valueOf(buf, 0, count).trim();

		} catch (IOException e) {
			return null;
		}
	}
	
	/**
	 * Read file content containing an integer value.
	 *  
	 * @param filename file containing the integer value
	 * 
	 * @return 	file content as string (empty string if file is empty) or
	 * 			null on error
	 * 
	 * @throws IOException if file not found or an error has occurred
	 */
	public static int readIntValue(String filename) throws IOException {	
		char[] buf = new char[32];
		int count = readFile(filename, buf);
		return Integer.parseInt(String.valueOf(buf, 0, count).trim());
	}

	/**
	 * Read file content containing an integer value.
	 *  
	 * @param filename file containing the long integer value
	 * 
	 * @return 	file content as string (empty string if file is empty) or
	 * 			null on error
	 * 
	 * @throws IOException if file not found or an error has occurred
	 */
	public static long readLongValue(String filename) throws IOException {	
		char[] buf = new char[32];
		int count = readFile(filename, buf);
		return Long.parseLong(String.valueOf(buf, 0, count).trim());
	}
	
	private static int readFile(String filename, char buf[]) throws IOException {
		int count = 0;
		try(InputStreamReader reader = new InputStreamReader(new FileInputStream(filename))) {
			count = reader.read(buf);
		} catch (FileNotFoundException e) {
			throw e;
		} catch (IOException e) {
			throw e;
		}
		return count;
	}
}
