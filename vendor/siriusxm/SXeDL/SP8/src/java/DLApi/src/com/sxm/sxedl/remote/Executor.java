package com.sxm.sxedl.remote;

import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;

import java.io.IOException;
import java.io.InputStream;

public interface Executor {
    <T extends CObject> int doGet(String path, Object in, T out, Class<T> c) throws DlException;
    <T extends CObject> int doPost(String path, Object in, T out, Class<T> c) throws DlException;
    <T extends Binary> int doGet(String path, Object in, Binary out, Class<T> o) throws DlException;
}
