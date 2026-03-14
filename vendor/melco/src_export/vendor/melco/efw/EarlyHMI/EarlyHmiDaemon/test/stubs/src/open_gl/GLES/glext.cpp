/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <GLES/glext.h>

namespace mockExtData {
static int glPixelStoreiCounter = 0;
static int glTexImage2DCounter = 0;
static int glTexParameterxCounter = 0;
static int glTexParameterivCounter = 0;

}  // namespace mockExtData

void glPixelStorei(GLenum, GLint) { mockExtData::glPixelStoreiCounter++; }
void glTexImage2D(GLenum, GLint, GLint, GLsizei, GLsizei, GLint, GLenum, GLenum, const void*)
{
    mockExtData::glTexImage2DCounter++;
}
void glTexParameterx(GLenum, GLenum, GLfixed) { mockExtData::glTexParameterxCounter++; }
void glTexParameteriv(GLenum, GLenum, const GLint*) { mockExtData::glTexParameterivCounter++; }

int glExtMock::getGlPixelStoreiTimesCalled(void) { return mockExtData::glPixelStoreiCounter; }
int glExtMock::getGlTexImage2DTimesCalled(void) { return mockExtData::glTexImage2DCounter; }
int glExtMock::getGlTexParameterxTimesCalled(void) { return mockExtData::glTexParameterxCounter; }
int glExtMock::getGlTexParameterivTimesCalled(void) { return mockExtData::glTexParameterivCounter; }
void glExtMock::resetCounters(void)
{
    mockExtData::glPixelStoreiCounter = 0;
    mockExtData::glTexImage2DCounter = 0;
    mockExtData::glTexParameterxCounter = 0;
    mockExtData::glTexParameterivCounter = 0;
}
