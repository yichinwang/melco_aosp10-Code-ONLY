package com.sxm.sxedl.remote.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.EventStream;

import com.sxm.sxedl.remote.Executor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;

public class HttpEventStream extends EventStream {

    private final Executor mExecutor;
    private final HttpConnectionFactory mConnectionFactory;
    private final ObjectMapper mMapper;
    private BufferedReader mReader;
    private InputStream mInputStream;
    private boolean mClosed = false;
    private Integer mID = null;
    private HttpURLConnection mConnection;
    
    public HttpEventStream(Executor executor, HttpConnectionFactory factory, String name, Class<?>[] eventClasses) {
        super(name, eventClasses);
        mExecutor = executor;
        mConnectionFactory = factory;
        mMapper = new ObjectMapper();
        mMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private void checkClosed() throws DlException {
        if (mClosed) {
            throw new DlException("Stream closed");
        }
    }

    private static final String NAME_PREFIX = "event:";
    private static final String DATA_PREFIX = "data:";

    public SxmEvent read() throws DlException {
        checkClosed();

        try {
            synchronized (this) {
                if(mReader == null) {
                    mConnection = mConnectionFactory.getConnection(mStreamName + "/events");
                    mConnection.setRequestMethod("GET");
                    mConnection.setRequestProperty("Accept", "text/event-stream");
                    mConnection.connect();

                    switch (mConnection.getResponseCode()) {
                        case HttpURLConnection.HTTP_OK:
                            mInputStream = mConnection.getInputStream();
                            mReader = new BufferedReader(new InputStreamReader(mInputStream));
                            break;
                        default:
                            throw new IOException("Server error. Status = " + mConnection.getResponseCode());
                    }
                }
            }

            String nameLine;
            do {
                nameLine = mReader.readLine();
            } while (nameLine != null && !nameLine.startsWith(NAME_PREFIX));
            if (nameLine == null) {
                mClosed = true;
                throw new IOException("Stream closed");
            }
            String eventName = nameLine.substring(NAME_PREFIX.length()).trim();

            StringBuilder databuf = new StringBuilder();
            for(;;) {
                String dataLine = mReader.readLine();
                if(dataLine == null) {
                    mClosed = true;
                    throw new IOException("Stream closed");
                }
                if(dataLine.startsWith(DATA_PREFIX)) {
                    databuf.append(dataLine.substring(DATA_PREFIX.length()).trim());
                } else {
                    break;
                }
            }
            String data = databuf.toString();

            SxmEvent e = createEvent(eventName);
            if (e == null) {
                e = new SxmEvent.UntypedEvent(eventName, data);
            } else {
                Object objData = e.getData();
                ObjectReader reader = mMapper.readerForUpdating(objData);
                reader.readValue(data);
            }

            if (mID == null) {
                synchronized (this) {
                    if (e.getName().equals(SxmEvent.StreamID.NAME)) {
                        SxmEvent.StreamID streamID = (SxmEvent.StreamID)e;
                        mID = streamID.getData().id;
                    }
                }
            }

            return e;
        } catch(IOException e) {
            throw new DlException(e);
        }
    }

    @Override
    public synchronized void close() {
        if (mID != null) {
            try {
                disconnect(mID.intValue());
            } catch (IOException e) {
            }
            mID = null;
        }
        try {
            if (mReader != null) {
                mReader.close();
            }
        } catch (IOException e) {
        }
        try {
            if(mInputStream != null) {
                mInputStream.close();
            }
        } catch (IOException e) {
        }

        mClosed = true;
    }

    private synchronized void disconnect(int id) throws IOException {
        com.sxm.sxedl.CObject output = null;
        SxmEvent.EvtStreamIdData input = new SxmEvent.EvtStreamIdData();
        input.id = id;
        mExecutor.doPost(mStreamName + "/disconnect", input, output, com.sxm.sxedl.CObject.class);
    }
}
