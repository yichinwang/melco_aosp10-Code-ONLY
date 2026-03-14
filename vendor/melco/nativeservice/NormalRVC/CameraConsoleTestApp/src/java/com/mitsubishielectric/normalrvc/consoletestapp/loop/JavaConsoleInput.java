/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.loop;

import java.util.Scanner;

public class JavaConsoleInput implements AutoCloseable, IConsoleInput  {
    private Scanner mScanner;

    public JavaConsoleInput() {
        mScanner = new Scanner(System.in);
    }

    @Override
    public String getLine() {
        return mScanner.nextLine().trim();
    }

    @Override
    public void close() throws Exception {
        mScanner.close();
    }
}
