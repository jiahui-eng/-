@echo off
setlocal

REM 设置Java环境变量
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_381
set PATH=%JAVA_HOME%\bin;%PATH%

REM 创建目录
if not exist "bin" mkdir bin
if not exist "lib" mkdir lib

REM 编译Java源文件
echo 正在编译Java源文件...
javac -d bin -cp lib src\com\library\util\DBUtil.java src\com\library\model\*.java src\com\library\dao\*.java src\com\library\ui\*.java

if %errorlevel% equ 0 (
    echo 编译成功！
    echo.
    echo 运行命令：java -cp bin;lib com.library.ui.LoginFrame
) else (
    echo 编译失败！
    pause
)

endlocal
