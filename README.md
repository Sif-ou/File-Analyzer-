# File Analyzer

**File Analyzer** is a multi-threaded desktop application built with **Java** and **JavaFX** for browsing, previewing, and computing text statistics on single files or entire directory trees.

---

## Features

- **Single-File & Recursive Folder Loading**
  - Open individual files (automatically grouped in a virtual `default` folder) or load an entire directory recursively into the explorer tree.
  - Automatically filters for supported text and source file formats and skips symbolic links.
- **Supported File Types**
  - `.txt`, `.cpp`, `.html`, `.css`, `.js`, `.java`, `.xml`
- **Text & Word Statistics**
  - Computes total **characters**, **letters**, **digits**, **word count**, **most frequent word(s)**, and **unique words**.
- **Multi-Analysis Mode**
  - Enable *Multi-analysis* from the **Edit** menu to select multiple files or folders at once and analyse them together in a dedicated **Multi-analysis** tab.
- **Undo / Redo Support**
  - Undo or redo analyses at any time via **Edit → undo / redo** (a multi-analysis batch is undone in a single step).
- **File Metadata Inspection**
  - View file name, parent directory, absolute path, size (bytes and MB), permissions, URI, and URL in the **details** tab.
- **Responsive Multi-Threaded UI**
  - File reading, recursive folder scanning, single-file analysis, and batch analysis all run on background threads with a live progress bar so the interface never freezes.
- **Workspace Management & Shortcuts**
  - Close folders, remove individual files or sub-folders from the tree, and toggle full-screen mode.

---

## Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Ctrl + L` | Load a file |
| `Ctrl + I` | Analyze selected file |
| `Ctrl + Shift + B` | Toggle full-screen mode |

---

## Project Structure

```text
src/
├── application/      # Entry point (Main, FXapplication), Main.fxml, application.css
├── assets/           # Application and toolbar icons
├── controllers/      # JavaFX Controller for UI events and background tasks
├── services/         # AnalyzerFacade service layer
├── models/           # File/folder tree nodes, node creators, and Statistic model
├── Analysis/         # Character & word analysis logic and undo/redo history
└── Func/             # FileLoader, FileDetails, OutputPanel, MessageStyle, TextUtils, keyboard shortcuts
```

---

## Prerequisites

- **Java Development Kit (JDK) 17** or later
- **JavaFX SDK** (matching your JDK version)

---

## How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/Sif-ou/File-Analyzer-.git
   cd File-Analyzer-
   ```
2. Open the project in your IDE (Eclipse, IntelliJ IDEA, or VS Code) and configure the **JavaFX SDK** library on the module path.
3. Add the VM options pointing to your local JavaFX `lib` directory:
   ```text
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Run `application.Main`.

---
