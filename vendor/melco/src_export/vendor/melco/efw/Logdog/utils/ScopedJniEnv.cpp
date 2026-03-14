/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * Created by sergiiromantsov on 11.08.20.
 */

#include "ScopedJniEnv.h"

ScopedJniEnv::ScopedJniEnv(JavaVM* vm)
    : m_vm(vm)
    , m_env(nullptr)
    , m_toDetach(false)
{
    jint status = m_vm->GetEnv((void**)m_env, JNI_VERSION_1_6);
    if (status != JNI_OK) {
        JavaVMAttachArgs args = {JNI_VERSION_1_6, 0, 0};
        status = m_vm->AttachCurrentThread(&m_env, &args);
        if (status == JNI_OK)
            m_toDetach = true;
        else
            m_env = nullptr;
    }
    else if (status != JNI_OK) {
        m_env = nullptr;
    }
}

ScopedJniEnv::~ScopedJniEnv()
{
    if (m_toDetach)
        m_vm->DetachCurrentThread();
}

