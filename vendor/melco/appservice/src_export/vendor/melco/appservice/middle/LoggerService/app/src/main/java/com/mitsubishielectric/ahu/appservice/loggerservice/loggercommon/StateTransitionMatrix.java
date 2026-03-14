package com.mitsubishielectric.ahu.appservice.loggerservice.loggercommon;

import android.os.Handler;
//import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class StateTransitionMatrix {
    /*! @brief  現状態ID保持変数 */
    protected int statId;

    /*! @brief  入力イベントID保持変数 */
    protected int eventId;

    /*! @brief  スレッドID保持変数 */
    protected int threadId;

    /*! @brief  Handler保持変数 */
    private Handler handler;

    protected MatrixCell[][] jumpTable = new MatrixCell[1][1];

    public StateTransitionMatrix() {
        statId = 0;
        eventId = 0;
        useEventQue = true;
        eventData = new ArrayList<EventData>();
        threadId = android.os.Process.myTid();
        handler = new Handler();
        OutputLog("StateTransitionMatrix: threadId = " + threadId);
    }

    private boolean isRecursiveMatrixFunc = false;

    class EventData {
        int eventId;
        int param1;
        List<Byte> param2;
    }

    /*! @brief  イベントキュー */
    private List<EventData> eventData;

    protected boolean useEventQue;

    public boolean MatrixFunc(int eventId, int param1, List<Byte> param2) {
        boolean result = false;
//        OutputLog("MatrixFunc:" + threadId + "," + android.os.Process.myTid());
        if (threadId != android.os.Process.myTid()) {
            final int eventIdPost = eventId;
            final int param1Post = param1;
            final List<Byte> param2Post = new ArrayList<Byte>(param2);
            OutputLog("MatrixFunc: call over handler : " + android.os.Process.myTid() + " --> " + threadId);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    MatrixFunc(eventIdPost, param1Post, param2Post);
                }
            });
            return true;
        }

        if (useEventQue) {
            // イベントをイベントキューに積む
            EventData newEvent = new EventData();
            newEvent.eventId = eventId;
            newEvent.param1 = param1;
            if (param2 != null) {
                newEvent.param2 = new ArrayList<Byte>(param2);
            } else {
                newEvent.param2 = null;
            }
            eventData.add(newEvent);

            if (!isRecursiveMatrixFunc) {
                isRecursiveMatrixFunc = true;
                // イベントキューからイベントを取り出す
                while (!eventData.isEmpty()) {
                    EventData getEvent = eventData.get(0);
                    int eventIdToExec = getEvent.eventId;
                    int param1ToExec = getEvent.param1;
                    List<Byte> param2ToExec = null;
                    if (getEvent.param2 != null) {
                        param2ToExec = new ArrayList<Byte>(getEvent.param2);
                    }
                    // イベント配信
                    result = JumpTableFunc(eventIdToExec, param1ToExec, param2ToExec);
                    // イベント削除
                    eventData.remove(0);
                }
                isRecursiveMatrixFunc = false;
            } else {
                result = true;
            }
        } else {
            // そのまま直接イベント配信
            result = JumpTableFunc(eventId, param1, param2);
        }

        return result;
    }

    protected boolean JumpTableFunc(int eventIdNow, int param1, List<Byte> param2) {
        boolean result = false;
        if ((0 <= eventIdNow )&&(eventIdNow < jumpTable.length)) {
            eventId = eventIdNow;
            if (jumpTable[eventId][statId] != null) {
                OutputLog("JumpTable:" + statId + "_" + eventId);
                jumpTable[eventId][statId].func(param1, param2);
                result = true;
            } else {
                MatrixNullFunc(param1, param2);
            }
        }
        return result;
    }

    protected void MatrixNullFunc(int param1, List<Byte> param2) {
        return;
    }

    protected void SetState(int newState) {
        if ((0 <= newState)&&(newState < jumpTable[0].length)) {
            statId = newState;
        }
    }

    public int GetState() {
        return statId;
    }
	
	public String GetDebugInfo() {
		return "TBD: Debug data string";
	}
	
	protected boolean OutputLog(String logString) {
        //Log.d("Matix", logString);
        return true;
	}

    protected void SetJumpTable(MatrixCell[][] jumpTableNew) {
        jumpTable = jumpTableNew;
    }

    protected boolean SetUseEventQue(boolean useValue) {
        useEventQue = useValue;
        return useEventQue;
    }
}
