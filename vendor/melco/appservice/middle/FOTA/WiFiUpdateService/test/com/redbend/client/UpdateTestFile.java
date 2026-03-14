package com.redbend.client;

import java.util.Objects;

class UpdateTestFile implements Comparable<UpdateTestFile>
{
    public final String mFileName;
    public final String mFileContent;

    public UpdateTestFile() {
        mFileName = "";
        mFileContent = "";
    }

    public UpdateTestFile(String fn) {
        mFileName = fn;
        mFileContent = "";
    }

    public UpdateTestFile(String fn, String content) {
        mFileName = fn;
        mFileContent = content;
    }

    @Override
    public int compareTo(UpdateTestFile obj) {
        return this.mFileName.compareTo(obj.mFileName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UpdateTestFile obj = (UpdateTestFile) o;
        return Objects.equals(mFileName, obj.mFileName) && Objects.equals(mFileContent, obj.mFileContent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mFileName, mFileContent);
    }
}
