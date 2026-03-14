/*
 *******************************************************************************
 *
 * EventVar.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

/*
 * The event variable class. An event object contains an EventVar list.
 */

package com.redbend.app;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;

import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

public class EventVar {

	/*
	 * these are the variable types, which are transmitted through IPC
	 */

	/*
	 * VAR_TYPE values correspond to E_VDM_SMM_VAR_TYPE_t enum defined in
	 * vdm_smm_types.h
	 * 
	 * Note: 
	 * ===== 
	 * VAR_TYPE_UINT and VAR_TYPE_UINT64 are treated in Java layer as signed integer.
	 * 
	 * For complete handling, we may want to convent E_VDM_SMM_VAR_TYPE_UINT var
	 * to 'long' (8 bytes) variable instead of 'int' (4 bytes) variable as it is
	 * today.
	 */
	public static final int VAR_TYPE_UINT = 1;
	public static final int VAR_TYPE_STR = 2;
	public static final int VAR_TYPE_BIN = 3;
	public static final int VAR_TYPE_INT = 4;
	public static final int VAR_TYPE_UINT64 = 5;
	private static final String LOG_TAG = "EventVar";

	private String name;
	private boolean isMandatory = true;
	private int value;
	private long longValue;
	private int type;
	private byte data[];

	public EventVar(String name, int value) {
		this.name = name;
		this.value = value;
		type = VAR_TYPE_UINT;
	}
	
	public EventVar(String name, int value, boolean inIsMandatory) {
		this(name, value);
		this.isMandatory = inIsMandatory;
	}

	public EventVar(String name, long longValue) {
		this.name = name;
		this.longValue = longValue;
		type = VAR_TYPE_UINT64;
	}

	/* right now no data type var could be created */
	public EventVar(String name, byte[] data) {
		this.name = name;
		this.data = data;
		String myName = (name == null) ? "NULL name" : name;
		int myLen = (data == null) ? 0 : data.length;
		Log.d(LOG_TAG, "Event Var " + myName + " size: " + myLen);
		type = VAR_TYPE_BIN;
	}

	public EventVar(String name, String str) {
		this(name, (str != null) ? str.getBytes() : null);
		type = VAR_TYPE_STR;
	}

	public EventVar(String name, int value, int type) throws SmmException {
		if (type != VAR_TYPE_UINT && type != VAR_TYPE_INT) {
			throw new SmmException(
					"Trying to create EventVar with int value but with non-integer type");
		}
		this.name = name;
		this.value = value;
		this.type = type;
	}

	public EventVar(DataInputStream in) throws IOException {
		name = new String(Event.readString(in));
		type = in.readInt();

		switch (type) {
		case VAR_TYPE_INT:
		case VAR_TYPE_UINT:
			value = in.readInt();
			break;
		case VAR_TYPE_UINT64:
			longValue = in.readLong();
			break;
		/*
		 * in Java we are using byte array, which is not zero terminated, so
		 * there's no difference between string and data
		 */
		case VAR_TYPE_STR:
		case VAR_TYPE_BIN:
			data = Event.readString(in);
			break;
		default:
			throw new IOException("Invalid type " + type
					+ " received, when reading an event variable");
		}
	}

	public EventVar(String name, Bundle b) {
		Object content = b.get(name);

		this.name = name;
		if (content instanceof String) {
			type = VAR_TYPE_STR;
			data = ((String) content).getBytes();
		} else if (content instanceof byte[]) {
			type = VAR_TYPE_BIN;
			data = (byte[]) content;
		} else if (content instanceof Integer) {
			type = VAR_TYPE_UINT;
			value = (Integer) content;
		} else if (content instanceof Long) {
			type = VAR_TYPE_UINT64;
			longValue = (Long) content;
		} else if (content instanceof Boolean) {
			type = VAR_TYPE_UINT;
			value = ((Boolean) content == true ? 1 : 0);
		} else {
			Log.d(LOG_TAG, "unexpected content type");
		}
	}

	public void addToIntent(Intent i) {
		switch (type) {
		case VAR_TYPE_INT:
		case VAR_TYPE_UINT:
			i.putExtra(name, value);
			break;
		case VAR_TYPE_UINT64:
			i.putExtra(name, longValue);
			break;
		case VAR_TYPE_BIN:
			i.putExtra(name, data);
			break;
		default: /* VAR_TYPE_STR */
			i.putExtra(name, data != null ? new String(data) : "");
			break;
		}
	}

	public String getName() {
		return name;
	}
	
	public boolean getIsMandatory() {
		return isMandatory;
	}

	public int getValue() {
		return value;
	}

	public long getLongValue() {
		return longValue;
	}

	public byte[] getStrValue() {
		return data;
	}

	public void send(DataOutputStream out) throws IOException {
		out.writeInt(name.length());
		out.write(name.getBytes());
		out.writeInt(type);
		switch (type) {
		case VAR_TYPE_INT:
		case VAR_TYPE_UINT:
			out.writeInt(value);
			break;
		case VAR_TYPE_UINT64:
			out.writeLong(longValue);
			break;
		case VAR_TYPE_STR:
		case VAR_TYPE_BIN:
			/*
			 * if no data or zero-length data, then no data to send, send just
			 * the zero length
			 */
			if (data == null || data.length == 0) {
				out.writeInt(0);
				break;
			}
			out.writeInt(data.length);
			out.write(data);
			break;
		default:
			/* shouldn't happen */
			break;
		}
	}

	@Override
	public boolean equals(Object o) {
                // Self check
               if (o == this) {
			return true;
		}
                // null check
               if (o == null) {
			return false;
		}
               // Type check
               if (o.getClass() != this.getClass()) {
			return false;
		}

		EventVar varO = (EventVar) o;

		if (!varO.name.equals(name) || varO.type != type) {
			return false;
		}

		switch (type) {
		case VAR_TYPE_INT:
		case VAR_TYPE_UINT:
			return varO.value == value;
		case VAR_TYPE_UINT64:
			return varO.longValue == longValue;
		case VAR_TYPE_STR:
		case VAR_TYPE_BIN:
			if (varO.data == null && data == null) {
				return true;
			} else if (varO.data == null || data == null) {
				return false;
			} else {
				/* if there's data, then both should have the same data */
				return Arrays.equals(varO.data, data);
			}
		default:
			return false;
		}
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}
}
