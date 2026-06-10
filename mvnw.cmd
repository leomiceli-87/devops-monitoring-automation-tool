@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements. See the NOTICE file
@REM distributed with this work for additional information.
@REM The ASF licenses this file to you under the Apache License, Version 2.0.
@REM ----------------------------------------------------------------------------
@ECHO OFF
@SETLOCAL
@SET "WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar"
@IF NOT EXIST "%WRAPPER_JAR%" (
  @ECHO Maven wrapper JAR not found at %WRAPPER_JAR%
  @EXIT /B 1
)
@"%JAVA_HOME%\bin\java.exe" "-Dmaven.multiModuleProjectDirectory=%~dp0." -classpath "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
@SET "MVNW_EXIT_CODE=%ERRORLEVEL%"
@ENDLOCAL & @EXIT /B %MVNW_EXIT_CODE%
