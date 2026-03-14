package com.sxm.sxedl.remote.http;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonMerge;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.remote.Executor;

public class HttpExecutor implements Executor {
    private final static String TAG = "HttpExecutor";
    private final ObjectMapper mMapper;
    private final HttpConnectionFactory mConnectionFactory;
    private final static int BINARY_POST_BUFFER_SIZE = 10240;

    private static ArrayList<HttpConnectionFamily> sConnections = new ArrayList<HttpConnectionFamily>();

    private static class StatusResponse <T> {
        public int error;
        @JsonMerge
        public T output;
    };


    static {
        HttpExecutor.registerFamily(new DefaultHttpUrlConnectionFamily());
    };

    public static synchronized void registerFamily(HttpConnectionFamily f) {
        if (sConnections.contains(f) == false) {
            sConnections.add(0, f);
        }
    }

    public static synchronized void unregisterFamily(HttpConnectionFamily f) {
        sConnections.remove(f);
    }

    public static synchronized HttpConnectionFactory getConnectionFactory(String addr) {
        for (HttpConnectionFamily family : sConnections) {
            HttpConnectionFactory f = family.getForAddress(addr);
            if (f != null) {
                return f;
            }
        }
        return null;
    }

    public static HttpExecutor getExecutor(String addr) {
        HttpConnectionFactory f = getConnectionFactory(addr);
        return (f != null)? new HttpExecutor(f) : null;
    }
    
    public static EventStream getEventStream(String addr, String name, Class<?>[] eventClasses) {
        HttpConnectionFactory f = getConnectionFactory(addr);
        return (f != null)? new HttpEventStream(new HttpExecutor(f), f, name, eventClasses) : null;
    }
    
    public HttpExecutor(HttpConnectionFactory factory) {
        mConnectionFactory = factory;
        mMapper = new ObjectMapper();
        mMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
    }

    @Override
    /* this method does not support binary out.
       No need do additional check is 'out' binary or not.
       For binary 'out' should be written new method (interface like as doGet(...)).
     */
    public <T extends CObject> int doPost(String path, Object in, T out, Class<T> c) throws DlException {
        HttpURLConnection conn = null;
        InputStream stream = null;
        OutputStream os = null;
        StatusResponse<T> response = new StatusResponse<T>();

        try {
            conn = mConnectionFactory.getConnection(path);
            if (conn == null) {
                throw new DlException("No connection");
            }
            conn.setRequestProperty("Accept", "application/json");
            //TODO: figure out how to get all the benefits from enabled caching
            conn.setUseCaches(false);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            if(out == null) {
                conn.setRequestProperty("SXM-NoOutput", "true");
            }
            if(in instanceof Binary) {
                Binary b = (Binary)in;
                long size = b.getSize();
                boolean fixedSize = (size != -1);
                if (fixedSize) {                    
                    conn.setFixedLengthStreamingMode((int)size); // FIXME: Android API19 allows long
                    conn.connect();
                }
                byte[] buffer = new byte[BINARY_POST_BUFFER_SIZE];
                int bytesRead;
                InputStream is = b.getInputStream();
                os = conn.getOutputStream();
                while ((bytesRead = is.read(buffer)) != -1) {
                    if (fixedSize) {
                        size -= bytesRead;
                        if (size < 0) {
                            throw new IOException("Declared size is less than actual: " + size);
                        }
                    }
                    os.write(buffer, 0, bytesRead);
                }
                if (fixedSize && size != 0) {
                    throw new IOException("Declared size is greater than actual: " + size);
                }
            } else {
                os = conn.getOutputStream();
                OutputStreamWriter osw = new OutputStreamWriter(os);
                String str = objToJSON(in);
                osw.write(str);
                osw.close();
            }
            os.close();
            os = null;

            int rc = conn.getResponseCode();
            switch (rc) {
                case HttpURLConnection.HTTP_OK:
                    stream = conn.getInputStream();
                    break;
                case HttpURLConnection.HTTP_INTERNAL_ERROR:
                    stream = conn.getErrorStream();
                    break;
                default:
                    throw new DlException("Response code " + rc);
            }
            if (stream != null) {
                JavaType topMost = mMapper.getTypeFactory().constructParametricType(StatusResponse.class, c);
                if (out != null) {
                    response.output = out;
                }
                mMapper.readerForUpdating(response).forType(topMost).readValue(stream);
            }
        } catch (IOException e) {
            if (conn != null) {
                // don't reuse broken connections
                conn.disconnect();
            }
            throw new DlException(e);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException e) {
                }
            }
            if (os != null) {
                try {
                    os.close();
                } catch (IOException e) {
                }
            }
        }
        return response.error;
    }

    @Override
    public <T extends Binary> int doGet(String path, Object in, Binary out, Class<T> o) throws DlException {
        HttpURLConnection conn = null;
        InputStream stream = null;
        StatusResponse<Object> response = new StatusResponse<Object>();
        try {
            String fullPath = path;
            if (in != null) {
                fullPath += objToQuery(in);
            }

            conn = mConnectionFactory.getConnection(fullPath);
            if (conn == null) {
                throw new DlException("No connection");
            }
            //TODO: figure out how to get all the benefits from enabled caching
            conn.setUseCaches(false);
            conn.setRequestMethod("GET");
            if(out == null) {
                conn.setRequestProperty("SXM-NoOutput", "true");
            }

            ObjectReader reader = null;
            int rc = conn.getResponseCode();
            switch (rc) {
                case HttpURLConnection.HTTP_OK:
                    response.error = 0;
                    if(out != null) {
                        out.setInputStream(conn.getInputStream());
                    }
                    break;
                case HttpURLConnection.HTTP_INTERNAL_ERROR:
                    stream = conn.getErrorStream();
                    reader = mMapper.readerForUpdating(response);
                    break;
                default:
                    throw new DlException("Response code " + rc);
            }
            if (stream != null && reader != null) {
                reader.readValue(stream);
            }
        } catch(IOException e) {
            if (conn != null) {
                // don't reuse broken connections
                conn.disconnect();
            }
            throw new DlException(e);
        }
        return response.error;
    }

    @Override
    public <T extends CObject> int doGet(String path, Object in, T out, Class<T> c) throws DlException {
        HttpURLConnection conn = null;
        InputStream stream = null;
        StatusResponse<T> response = new StatusResponse<T>();
        try {
            String fullPath = path;
            if (in != null) {
                fullPath += objToQuery(in);
            }

            conn = mConnectionFactory.getConnection(fullPath);
            if (conn == null) {
                throw new DlException("No connection");
            }
            conn.setRequestProperty("Accept", "application/json");
            //TODO: figure out how to get all the benefits from enabled caching
            conn.setUseCaches(false);
            conn.setRequestMethod("GET");
            if(out == null) {
                conn.setRequestProperty("SXM-NoOutput", "true");
            }

            int rc = conn.getResponseCode();
            switch (rc) {
                case HttpURLConnection.HTTP_OK:
                    stream = conn.getInputStream();
                    break;
                case HttpURLConnection.HTTP_INTERNAL_ERROR:
                    stream = conn.getErrorStream();
                    break;
                default:
                    throw new DlException("Response code " + rc);
            }
            if (stream != null) {
                JavaType topMost = mMapper.getTypeFactory().constructParametricType(StatusResponse.class, c);
                if (out != null) {
                    response.output = out;
                }
                mMapper.readerForUpdating(response).forType(topMost).readValue(stream);
            }
        } catch (IOException e) {
            if (conn != null) {
                // don't reuse broken connections
                conn.disconnect();
            }
            throw new DlException(e);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException e) {
                }
            }
        }
        return response.error;
    }

    private String objToJSON(Object o) throws IOException {
        return mMapper.writeValueAsString(o);
    }

    private String objToQuery(Object o) throws IOException {
        if (o == null) {
            return "";
        }

        return "?json=" + URLEncoder.encode(objToJSON(o), "UTF-8");
    }
}
