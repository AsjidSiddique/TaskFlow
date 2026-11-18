; =====================================================================
; TaskFlow.iss  -  Inno Setup installer script
; TaskFlow - Task Management System - ( Asjid Siddique 30-C )
;
; Place this file directly in the TaskFlow folder, next to:
;   TaskFlow.exe   taskflow.jar   app.ico   tasks.txt   JRE\   apidocs\
; Then open it in Inno Setup and press Compile (Ctrl+F9).
; The installer is created in:  Output\TaskFlow_Setup.exe
;
; What the installer does
;   - Installs TaskFlow.exe, taskflow.jar and the bundled JRE (no Java needed
;     on the other PC) into C:\Program Files\TaskFlow.
;   - Gives normal users write permission on the install folder, so the app
;     can create and update tasks.txt and the attachments\ folder next to the
;     program. (Without this, Windows blocks writing inside Program Files.)
;   - Installs the demo tasks.txt only if no tasks.txt exists yet, so a
;     reinstall or update never overwrites the user's own tasks.
;   - Creates Start menu + optional desktop shortcut, a link to the
;     documentation (apidocs), and an uninstaller.
;   - On uninstall asks whether the saved tasks and screenshots should be
;     deleted too.
; =====================================================================

; ---- Friendly build-time checks: stop with a clear message if a file is missing ----
#if !FileExists("TaskFlow.exe")
  #error "TaskFlow.exe is missing next to this .iss file (build it with Launch4j first)."
#endif
#if !FileExists("taskflow.jar")
  #error "taskflow.jar is missing next to this .iss file (run Maven package and copy it here)."
#endif
#if !FileExists("app.ico")
  #error "app.ico is missing next to this .iss file."
#endif
#if !DirExists("JRE")
  #error "The JRE folder is missing next to this .iss file (create it with jlink)."
#endif

[Setup]
AppId={{3F7A9C52-8D14-4E6B-A1C3-5B2E9D7F4A10}
AppName=TaskFlow
AppVersion=1.0.0
AppVerName=TaskFlow 1.0.0
AppPublisher=Asjid Siddique (30-C)
VersionInfoVersion=1.0.0.0
VersionInfoDescription=TaskFlow - Task Management System
DefaultDirName={autopf}\TaskFlow
DefaultGroupName=TaskFlow
DisableProgramGroupPage=yes
OutputDir=Output
OutputBaseFilename=TaskFlow_Setup
Compression=lzma2
SolidCompression=yes
PrivilegesRequired=admin
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
MinVersion=10.0
UninstallDisplayName=TaskFlow - Task Management System
UninstallDisplayIcon={app}\app.ico
SetupIconFile=app.ico
WizardStyle=modern
CloseApplications=yes
RestartApplications=no

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "Create a &desktop shortcut"; GroupDescription: "Additional icons:"

; ---------------------------------------------------------------------
; Folders: the app writes tasks.txt and attachments\ here, so normal
; (non-admin) users need modify rights on them.
; ---------------------------------------------------------------------
[Dirs]
Name: "{app}"; Permissions: users-modify
Name: "{app}\attachments"; Permissions: users-modify

; ---------------------------------------------------------------------
; Files
; ---------------------------------------------------------------------
[Files]
Source: "TaskFlow.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "taskflow.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "app.ico"; DestDir: "{app}"; Flags: ignoreversion
Source: "JRE\*"; DestDir: "{app}\JRE"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "apidocs\*"; DestDir: "{app}\apidocs"; Flags: ignoreversion recursesubdirs createallsubdirs skipifsourcedoesntexist
; Demo tasks: only copied when the user has no tasks.txt yet, and never removed by the uninstaller
; (the uninstaller asks about it instead, see [Code]).
Source: "tasks.txt"; DestDir: "{app}"; Flags: onlyifdoesntexist uninsneveruninstall skipifsourcedoesntexist; Permissions: users-modify

; ---------------------------------------------------------------------
; Shortcuts - WorkingDir is the install folder so tasks.txt is always
; found/created next to the program.
; ---------------------------------------------------------------------
[Icons]
Name: "{group}\TaskFlow"; Filename: "{app}\TaskFlow.exe"; WorkingDir: "{app}"; IconFilename: "{app}\app.ico"
Name: "{group}\TaskFlow Documentation"; Filename: "{app}\apidocs\index.html"; Check: DocsInstalled
Name: "{group}\Uninstall TaskFlow"; Filename: "{uninstallexe}"; IconFilename: "{app}\app.ico"
Name: "{autodesktop}\TaskFlow"; Filename: "{app}\TaskFlow.exe"; WorkingDir: "{app}"; IconFilename: "{app}\app.ico"; Tasks: desktopicon

[Run]
Filename: "{app}\TaskFlow.exe"; WorkingDir: "{app}"; Description: "Launch TaskFlow"; Flags: nowait postinstall skipifsilent

; ---------------------------------------------------------------------
; Uninstall: remove temp/backup files the app may have created.
; tasks.txt and attachments\ are handled by the question in [Code].
; ---------------------------------------------------------------------
[UninstallDelete]
Type: files; Name: "{app}\tasks.txt.tmp"

[Code]
// True when the documentation folder was installed (so the Start menu link works).
function DocsInstalled: Boolean;
begin
  Result := FileExists(ExpandConstant('{app}\apidocs\index.html'));
end;

// After the uninstall: ask whether the user's data should be deleted too.
procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
var
  AppDir: String;
begin
  if CurUninstallStep = usPostUninstall then
  begin
    AppDir := ExpandConstant('{app}');
    if FileExists(AppDir + '\tasks.txt') or DirExists(AppDir + '\attachments') then
    begin
      if (not UninstallSilent) and
         (MsgBox('Do you also want to delete your saved tasks and screenshots?' + #13#10 + #13#10 +
                 'Yes = delete everything (tasks.txt and the attachments folder)' + #13#10 +
                 'No  = keep them (they stay in ' + AppDir + ')',
                 mbConfirmation, MB_YESNO or MB_DEFBUTTON2) = IDYES) then
      begin
        DeleteFile(AppDir + '\tasks.txt');
        DeleteFile(AppDir + '\tasks.txt.bak');
        DelTree(AppDir + '\attachments', True, True, True);
        RemoveDir(AppDir);
      end;
    end;
  end;
end;
