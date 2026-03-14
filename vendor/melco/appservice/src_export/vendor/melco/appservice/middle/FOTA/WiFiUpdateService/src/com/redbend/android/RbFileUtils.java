/*
 *******************************************************************************
 *
 * RbFileUtils.java
 *
 * Copyright (c) 1999-2018 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.android;

import java.io.*;

import android.content.Context;

public class RbFileUtils {
	
	/**
	 * Copy a file to the specified destination.
	 * 
	 * @param source	The source file
	 * @param dest		The destination file
	 * @return			{@code true} if copying was successful, otherwise {@code false}
	 */
	public static boolean copyFile(File source, File dest) {

		try(BufferedInputStream bis = new BufferedInputStream(new FileInputStream(source));
				BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dest, false))) {
			copyFile(bis, bos);
			
		} catch (IOException e) {
			return false;
		}
		return true;
	}

	/**
	 * Copy a stream to the specified destination.
	 * 
	 * @param in	The source stream
	 * @param out	The destination stream
	 * @return		{@code true} if copying was successful, otherwise {@code false}
	 */

     public static boolean copyFile(InputStream in, OutputStream out) throws IOException {
                               
         if (in == null || out == null) {
			 return false;
		 }

         byte[] buf = new byte[1024];
         int bytesRead = in.read(buf);
                                
         do {
            out.write(buf, 0, bytesRead);
            } while ((bytesRead = in.read(buf)) != -1);

         return true;
         }

	/**
	 * Copy file from assets into the application's private 'files' dir. The
	 * name of the file to write is the same as the file name that will be
	 * written.
	 * 
	 * @param filename
	 *            Name of the file to copy from assets
	 * @param isOverwriteExisting
	 *            Whether to overwrite an existing file
	 * @return
	 */
	public static boolean copyFileFromAssets(Context context, String filename, 
			boolean isOverwriteExisting) throws IOException {
		boolean result = true;
		File file = context.getFileStreamPath(filename);
		
		if ( isOverwriteExisting || !file.exists()) {
			InputStream in = context.getAssets().open(filename);
			OutputStream out = new FileOutputStream(file);
			RbFileUtils.copyFile(in, out);
			if (in != null) {
				in.close();
			}
			if (out != null) {
				out.close();
			}
		}
		return result;
	}
}
