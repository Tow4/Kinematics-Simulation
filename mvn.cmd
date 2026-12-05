@echo off
rem Local launcher: finds the Maven copy in %USERPROFILE%\.m2\wrapper\dists and forwards all arguments.
setlocal
for /r "%USERPROFILE%\.m2\wrapper\dists" %%f in (mvn.cmd) do (
    if exist "%%f" (
        call "%%f" %*
        exit /b %ERRORLEVEL%
    )
)
echo Maven not found under %USERPROFILE%\.m2\wrapper\dists. Install Maven and add it to PATH.
exit /b 1
