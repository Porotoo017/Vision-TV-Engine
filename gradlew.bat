@rem
@echo off
set DIR=%~dp0
set APP_BASE_NAME=gradlew
gradle --project-dir "%DIR%\..\.." %*
