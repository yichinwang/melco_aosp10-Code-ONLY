/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "stddef.h"
#include <GLES/gl.h>
#include <string.h>

namespace mockData {
static int glGenTexturesTextureIdMock = 0;

static int glClearColorCounter = 0;
static int glClearCounter = 0;
static int glDrawTexiOESCounter = 0;
static int glGenTexturesCounter = 0;
static int glDeleteTexturesCounter = 0;
static int glBindTextureCounter = 0;
static int glTexSubImage2DCounter = 0;
}  // namespace mockData

static char glGetStringString[1024] = "";

void glGenTextures(GLsizei, GLuint* textures)
{
    *textures = mockData::glGenTexturesTextureIdMock;
    mockData::glGenTexturesCounter++;
}
void glBindTexture(GLenum, GLuint) { mockData::glBindTextureCounter++; }

void glDeleteTextures(GLsizei, const GLuint*) { mockData::glDeleteTexturesCounter++; }

const GLubyte* glGetString(GLenum)
{
    GLubyte* retval = NULL;

    if (strlen(glGetStringString) > 0) {
        retval = (GLubyte*)glGetStringString;
    }

    return retval;
}
GLenum glGetError(void) { return 0; }
void glTexSubImage2D(GLenum, GLint, GLint, GLint, GLsizei, GLsizei, GLenum, GLenum, const GLvoid*)
{
    mockData::glTexSubImage2DCounter++;
}

void glClearColor(GLfloat, GLfloat, GLfloat, GLfloat) { mockData::glClearColorCounter++; }

int glClear(int)
{
    mockData::glClearCounter++;
    return 0;
}

void glDrawTexiOES(GLint, GLint, GLint, GLint, GLint) { mockData::glDrawTexiOESCounter++; }

// Mocks
void glMock::resetMocks(void) { mockData::glGenTexturesTextureIdMock = 0; }

void glMock::resetCounters(void)
{
    mockData::glClearColorCounter = 0;
    mockData::glClearCounter = 0;
    mockData::glDrawTexiOESCounter = 0;
    mockData::glGenTexturesCounter = 0;
    mockData::glDeleteTexturesCounter = 0;
    mockData::glBindTextureCounter = 0;
    mockData::glTexSubImage2DCounter = 0;
}

void glMock::setGlGenTexturesTextureId(GLuint mock) { mockData::glGenTexturesTextureIdMock = mock; }

int glMock::getGlClearColorTimesCalled(void) { return mockData::glClearColorCounter; }

int glMock::getGlDeleteTexturesTimesCalled(void) { return mockData::glDeleteTexturesCounter; }

int glMock::getGlClearTimesCalled(void) { return mockData::glClearCounter; }

int glMock::getGlDrawTexiOESTimesCalled(void) { return mockData::glDrawTexiOESCounter; }

int glMock::getGlGenTexturesTimesCalled(void) { return mockData::glGenTexturesCounter; }

int glMock::getGlBindTextureTimesCalled(void) { return mockData::glBindTextureCounter; }

int glMock::getGlTexSubImage2DTimesCalled(void) { return mockData::glTexSubImage2DCounter; }

void glGetStringSetString(const char* string) { strcpy(glGetStringString, string); }
