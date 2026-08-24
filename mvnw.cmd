@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.
@REM Maven wrapper CMD script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET DP0=%~dp0
@SET MAVEN_PROJECTBASEDIR=%DP0%
@SET MVNW_REPOURL=https://repo.maven.apache.org/maven2
@SET MVNW_VERBOSE=false

@java -cp "%DP0%.mvn\wrapper\maven-wrapper.jar" ^
"-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" ^
"-Dmaven.wrapper.launcherClass=org.apache.maven.wrapper.MavenWrapperMain" ^
org.apache.maven.wrapper.MavenWrapperMain %*
