/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

/**
 * Mock of AsyncTask class from android.os SDK
 */
public class AsyncTask<Arg, Progress, Result> {
    protected void onPreExecute() {
    }

    protected Result doInBackground(Arg... args) {
        return null;
    }

    protected void onPostExecute(Result result) {
    }

    protected void onProgressUpdate(Progress value) {
    }

    public void execute(Arg... args) {
        onPreExecute();
        Result res = doInBackground(args);
        onPostExecute(res);
    }
}
