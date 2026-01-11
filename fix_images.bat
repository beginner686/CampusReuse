@echo off
set "ROOT=c:\Users\黄裔雄\Desktop\论文1\xiaoyuan\20251223104749\CampusReuse"
cd /d "%ROOT%"
if not exist "my_uploads\upload\2026\01\10" mkdir "my_uploads\upload\2026\01\10"
if exist "my_uploads\Nike.png" (
    copy /y "my_uploads\Nike.png" "my_uploads\upload\2026\01\10\Nike_20260110233426A002.png"
)
if exist "my_uploads\iPhone Watch.png" (
    copy /y "my_uploads\iPhone Watch.png" "my_uploads\upload\2026\01\10\iPhone Watch_20260110190518A001.png"
)
echo Fix completed.
