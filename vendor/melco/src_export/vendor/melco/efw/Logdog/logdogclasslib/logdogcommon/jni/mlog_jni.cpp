/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "mlog_jni.h"
#include "Log.h"
#include "Macros.h"
#include "impl/LogMessage.h"
#include "StringUTFChars.h"

#include <fstream>
#include <map>

using namespace com::mitsubishielectric::ahu::common;

namespace {
jfieldID paramSizeField;
jfieldID paramNameField;
jfieldID paramTypeField;
}  // namespace

jint JNI_OnLoad(JavaVM* jvm, void*)
{
    JNIEnv* env = nullptr;
    jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6);

    jclass cls = env->FindClass("com/mitsubishielectric/ahu/efw/lib/logdogcommonclasslib/MLog$DisplayType");
    paramSizeField = env->GetFieldID(cls, "mSize", "I");
    paramNameField = env->GetFieldID(cls, "mName", "Ljava/lang/String;");
    paramTypeField = env->GetFieldID(cls, "mType", "I");

    return JNI_VERSION_1_6;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeInitialize(JNIEnv* env,
                                                                     jobject object,
                                                                     jint functionID)
{
    _UNUSED(env);
    _UNUSED(object);
    LogMessageFormats empty;
    InitializeFunctionID(static_cast<FunctionID>(functionID), empty);
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeTerminate(JNIEnv* env,
                                                                    jobject object,
                                                                    jint functionID)
{
    _UNUSED(env);
    _UNUSED(object);
    TerminateFunctionID(static_cast<FunctionID>(functionID));
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeDumpToCsv(JNIEnv* env,
                                                                    jobject,
                                                                    jint functionID,
                                                                    jstring filePath)
{
    StringUTFChars outPath(env, filePath);
    if (const char* outPathStr = outPath.c_str()) {
        std::ofstream fout(outPathStr);
        if (fout.is_open()) {
            DumpToCsvConfig(FunctionID(functionID), fout);
        }
    }
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeAddLogMessageFormat__IILjava_lang_String_2(
    JNIEnv* env,
    jobject object,
    jint functionID,
    jint logID,
    jstring logMessageFormat)
{
    _UNUSED(object);
    const char* s = env->GetStringUTFChars(logMessageFormat, nullptr);
    if (s != nullptr) {
        impl::LogMessage::addFormats(static_cast<FunctionID>(functionID),
                                     {{static_cast<uint32_t>(logID), s}});
    }
    env->ReleaseStringUTFChars(logMessageFormat, s);
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeAddLogMessageFormat__IILjava_lang_String_2_3Lcom_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_00024DisplayType_2(
    JNIEnv* env,
    jobject object,
    jint functionID,
    jint logID,
    jstring logMessageFormat,
    jobjectArray logParams)
{
    _UNUSED(object);
    StringUTFChars logMessage(env, logMessageFormat);
    if (const char* logMessageStr = logMessage.c_str()) {
        DisplayTypes params;
        if (logParams) {
            jsize size = env->GetArrayLength(logParams);
            for (jsize i = 0; i < size; ++i) {
                jobject param = env->GetObjectArrayElement(logParams, i);
                int paramSize = env->GetIntField(param, paramSizeField);
                int paramType = env->GetIntField(param, paramTypeField);
                StringUTFChars paramName(env, (jstring)env->GetObjectField(param, paramNameField));
                if (const char* paramNameStr = paramName.c_str()) {
                    params.push_back({paramSize, paramNameStr, DisplayType::Type(paramType), 1});
                }
            }
        }
        impl::LogMessage::addFormats(
            static_cast<FunctionID>(functionID),
            {{static_cast<uint32_t>(logID), logMessageStr, std::move(params)}});
    }
}

JNIEXPORT jlong JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageStart(JNIEnv* env,
                                                                       jobject object,
                                                                       jint functionID,
                                                                       jint logID)
{
    _UNUSED(env);
    _UNUSED(object);

    auto message = new impl::LogMessage(functionID, logID);
    return reinterpret_cast<long>(message);
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageEnd(JNIEnv* env,
                                                                     jobject object,
                                                                     jlong p,
                                                                     jint logLevel)
{
    _UNUSED(env);
    _UNUSED(object);

    static std::map<jint, LogLevel> logLevels = {
        {0, LogLevel::Fatal}, {1, LogLevel::Error}, {2, LogLevel::Warning},
        {3, LogLevel::Info},  {4, LogLevel::Debug}, {5, LogLevel::Verbose},
    };

    auto message = reinterpret_cast<impl::LogMessage*>(p);
    message->log(logLevels[logLevel]);
    delete message;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageIntArg(JNIEnv* env,
                                                                        jobject object,
                                                                        jlong p,
                                                                        jint value)
{
    _UNUSED(env);
    _UNUSED(object);

    auto message = reinterpret_cast<impl::LogMessage*>(p);
    message->putArgument(static_cast<int>(value));
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageFloatArg(JNIEnv* env,
                                                                          jobject object,
                                                                          jlong p,
                                                                          jfloat value)
{
    _UNUSED(env);
    _UNUSED(object);

    auto message = reinterpret_cast<impl::LogMessage*>(p);
    message->putArgument(static_cast<float>(value));
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_lib_logdogcommonclasslib_MLog_nativeMessageStringArg(JNIEnv* env,
                                                                           jobject object,
                                                                           jlong p,
                                                                           jstring value)
{
    _UNUSED(env);
    _UNUSED(object);

    auto message = reinterpret_cast<impl::LogMessage*>(p);
    const char* s = env->GetStringUTFChars(value, nullptr);
    if (s == nullptr) {
        message->putArgument("");
    }
    else {
        message->putArgument(s);
    }
    env->ReleaseStringUTFChars(value, s);
}
