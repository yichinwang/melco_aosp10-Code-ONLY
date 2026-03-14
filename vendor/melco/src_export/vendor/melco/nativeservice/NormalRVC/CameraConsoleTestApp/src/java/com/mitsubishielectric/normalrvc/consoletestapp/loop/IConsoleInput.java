/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.loop;

import java.io.IOException;

public interface IConsoleInput extends AutoCloseable {
    String getLine() throws IOException;
}
