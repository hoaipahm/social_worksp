# Chat controls and file actions

Scope: the final archived request from 12 December 2026. Extend the current
conversation rhythm layout without adding a new navigation destination.

```text
Appearance                         Conversation header
  Transparency                       Back | Avatar | Name | Palette | More
  Panels                40%          More:
  0 ----o--------------- 100            Mute / Unmute in Hop Nhat
  Bubbles               20%            Block / Unblock in Hop Nhat
  0 --o----------------- 100            Delete from this device
  Text/icons remain opaque.            Local scope explanation

Attachment bubble                  Delete confirmation
  Existing media preview             Delete from this device?
  Sample file label                  Messages removed locally;
  [Save to Downloads] [Share]         original platform unchanged.
  Progress / result / retry          [Cancel] [Delete]
```

- Both transparency controls use 0–100 in steps of 10; 100 means a transparent
  fill. Foreground text/icons retain full alpha. Save only after dragging ends.
- Avoid stacking two translucent fills on grouped inbox rows. Retain touch
  feedback and platform labels. Menus/dialogs remain opaque for readability.
- Block/mute are persisted local preferences in M0, with explicit local labels.
  Blocking disables the local composer. No remote success state exists without
  a verified connector. Deletion requires confirmation and removes local rows.
- File actions require an existing attachment in app-owned storage. Demo files
  are visibly identified. Incomplete upload illustrations have no file action.
- Android 10+ saves through MediaStore into Download/HopNhat; Android 8–9 uses
  the system Save As picker. Sharing uses a read-only content URI and the system
  chooser. No recipient is selected automatically.
- Launcher: two interlocking conversation shapes on an ink background with a
  terracotta accent; adaptive and monochrome variants share the same geometry.

References: [MediaStore](https://developer.android.com/training/data-storage/shared/media),
[FileProvider](https://developer.android.com/reference/androidx/core/content/FileProvider),
[system document picker](https://developer.android.com/training/data-storage/shared/documents-files).
