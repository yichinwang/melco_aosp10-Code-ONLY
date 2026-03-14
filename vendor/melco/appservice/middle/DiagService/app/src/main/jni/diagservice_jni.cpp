/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <string>
#include <memory>

#include "diagservice_jni.h"
#include "diagservice_jni_log.h"

#include "Socket.h"


const std::string diagSocketName = "diagdomainsocket";
const char *reqFNameSS = "getCurrentFileName_SS";
const char *reqFNameSA = "getCurrentFileName_SA";

JNIEXPORT jint JNICALL Java_com_mitsubishielectric_ahu_appservice_diagservice_diagcommon_ComDiagJni_initNative(JNIEnv*, jobject)
{
    InitializeDiagServiceJNILogMessages();
    MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_initNative);
    return 0;
}

JNIEXPORT jint JNICALL Java_com_mitsubishielectric_ahu_appservice_diagservice_diagcommon_ComDiagJni_cleanupNative(JNIEnv*, jobject)
{
    MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_cleanupNative);
    TerminateDiagServiceJNILogMessages();
    return 0;
}

JNIEXPORT jint JNICALL Java_com_mitsubishielectric_ahu_appservice_diagservice_diagcommon_ComDiagJni_sendMessage(JNIEnv *env, jobject, jstring command)
{
    MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_sendMessage);
    std::unique_ptr<com::mitsubishielectric::ahu::common::Socket> diagSocket =
    std::make_unique<com::mitsubishielectric::ahu::common::Socket>();
    jboolean isCopy;
    int returnValue = 0;

    if(!diagSocket->connect(diagSocketName))
    {
        returnValue = -1;
        MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_SocketIsUnreachable);
        return returnValue;
    }
    else
    {
        returnValue = 0;
        MLOGI(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_SocketIsConnected);
    }

    const char* pCommand = env->GetStringUTFChars(command, &isCopy);

    if (pCommand != 0)
    {
        std::string commandString(pCommand);
        const std::vector<uint8_t> vec(commandString.begin(),
                                       commandString.end());
        MLOGD(LogFuncId::DIAG_SRV,
              LogId::diagservice_JNI_CommandIsNotNull,
              commandString);

        if(diagSocket->write(vec) > 0)
        {
            MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_WriteIsOK);

            std::vector<uint8_t> response_vec = diagSocket->read();
            std::string response_str(response_vec.begin(),
                                     response_vec.end());

            if(response_str == "OK")
            {
                 returnValue = 0;
                 MLOGI(LogFuncId::DIAG_SRV,
                       LogId::diagservice_JNI_ServerResponse_OK);
            } 
            else if(response_str == "FUSES_NOT_BLOWN")
            {
                 returnValue = 0;
                 MLOGI(LogFuncId::DIAG_SRV,
                       LogId::diagservice_JNI_ServerResponse_FUSES_NOT_BLOWN);
            }
            else if(response_str == "PRODUCT")
            {
                 returnValue = 1;
                 MLOGD(LogFuncId::DIAG_SRV,
                       LogId::diagservice_JNI_ServerResponse_PRODUCT);
            }
            else if(response_str == "DEVELOPMENT")
            {
                 returnValue = 2;
                 MLOGD(LogFuncId::DIAG_SRV,
                       LogId::diagservice_JNI_ServerResponse_DEVELOPMENT);
            }
            else if(response_str == "FAIL")
            {
                 returnValue = -1;
                 MLOGI(LogFuncId::DIAG_SRV,
                       LogId::diagservice_JNI_ServerResponse_FAIL);
            }
            else
            {
              returnValue = -1;
              MLOGD(LogFuncId::DIAG_SRV,
                    LogId::diagservice_JNI_ServerResponse_ERROR);
            }
        }
        else
        {
            returnValue = -1;
            MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_WriteIsFail);
        }
    }
    else
    {
        returnValue = -1;
        MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_CommandIsNull);
    }
    env->ReleaseStringUTFChars(command, pCommand);
    diagSocket->disconnect();
    return returnValue;
}

JNIEXPORT jstring JNICALL Java_com_mitsubishielectric_ahu_appservice_diagservice_diagcommon_ComDiagJni_getCurrentFileName(JNIEnv *env, jobject, jstring command)
{
    MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_getCurrentFileName);
    std::unique_ptr<com::mitsubishielectric::ahu::common::Socket> diagSocket =
    std::make_unique<com::mitsubishielectric::ahu::common::Socket>();
    jboolean isCopy;
    jstring result = NULL;
    int reqlen;
    const char* reqname;

    const char* pCommand = env->GetStringUTFChars(command, &isCopy);
    if (pCommand == 0)
    {
        MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_CommandIsNull);
        return result;
    }

    if(strncmp(pCommand, "SS", strlen("SS")) == 0)
    {
        reqlen = strlen(reqFNameSS);
        reqname = reqFNameSS;
    }
    else if(strncmp(pCommand, "SA", strlen("SA")) == 0)
    {
        reqlen = strlen(reqFNameSA);
        reqname = reqFNameSA;
    }
    else
    {
        env->ReleaseStringUTFChars(command, pCommand);
        return result;
    }

    if(diagSocket->connect(diagSocketName))
    {
        MLOGI(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_SocketIsConnected);

        std::vector<uint8_t> data(reqlen);
        memcpy(&data[0], &reqname[0], reqlen);

        if(diagSocket->write(data) > 0)
        {
            MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_WriteIsOK);
        
            std::vector<uint8_t> response_vec = diagSocket->read();
            std::string response_str(response_vec.begin(), response_vec.end());

            if(response_str.length() > 0)
            {
                result = env->NewStringUTF(response_str.data());
            }
            else
            {
                MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_ServerResponse_ERROR);
            }
        }
        else
        {
            MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_WriteIsFail);
        }
    }
    else
    {
        MLOGD(LogFuncId::DIAG_SRV, LogId::diagservice_JNI_SocketIsUnreachable);
    }

    env->ReleaseStringUTFChars(command, pCommand);
    diagSocket->disconnect();
    return result;
}
