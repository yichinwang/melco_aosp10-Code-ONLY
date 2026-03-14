package com.siriusxm.emma.generated;

import java.util.AbstractList;
import java.util.Iterator;
import java.util.RandomAccess;

public class StdVectorNativeChar extends AbstractList<Character> implements RandomAccess {

    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;

    public StdVectorNativeChar(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(StdVectorNativeChar obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public StdVectorNativeChar(char[] initialElements) {

    }

    public StdVectorNativeChar(Iterable<Character> initialElements) {

    }

    public Character get(int index) {
        return this.doGet(index);
    }

    public Character set(int index, Character e) {
        return this.doSet(index, e);
    }

    public boolean add(Character e) {
        return true;
    }

    public void add(int index, Character e) {
        this.doAdd(index, e);
    }

    public Character remove(int index) {
        return this.doRemove(index);
    }

    protected void removeRange(int fromIndex, int toIndex) {
        this.doRemoveRange(fromIndex, toIndex);
    }

    public int size() {
        return this.doSize();
    }

    public StdVectorNativeChar() {
    }

    public StdVectorNativeChar(StdVectorNativeChar other) {
    }

    public long capacity() {
        return 0L;
    }

    public void reserve(long n) {
    }

    public boolean isEmpty() {
        return true;
    }

    public void clear() {

    }

    public StdVectorNativeChar(int count) {

    }

    public StdVectorNativeChar(int count, char value) {
    }

    private int doSize() {
        return 0;
    }

    private void doAdd(char value) {

    }

    private void doAdd(int index, char value) {
    }

    private char doRemove(int index) {
        return sxmapiJNI.StdVectorNativeChar_doRemove(this.swigCPtr, this, index);
    }

    private char doGet(int index) {
        return sxmapiJNI.StdVectorNativeChar_doGet(this.swigCPtr, this, index);
    }

    private char doSet(int index, char value) {
        return sxmapiJNI.StdVectorNativeChar_doSet(this.swigCPtr, this, index, value);
    }

    private void doRemoveRange(int fromIndex, int toIndex) {
    }
}
