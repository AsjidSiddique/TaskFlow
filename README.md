<!--
  HOW TO USE THIS FILE
  1. Copy it to the root of the TaskFlow repo as README.md.
  2. Search for "EDIT:" and fix every spot that needs your real details.
  3. Put screenshots in docs/screenshots/ using the names below.
-->

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0A2342,50:0E7C8B,100:1E7A4C&height=190&section=header&text=TaskFlow&fontSize=62&fontColor=FFFFFF&animation=fadeIn&fontAlignY=36&desc=Java%20Task%20Management%20System%20%C2%B7%20JavaFX%20%C2%B7%20Git%20%C2%B7%20Windows%20Installer&descAlignY=58&descSize=17" width="100%" alt="TaskFlow banner" />

<a href="https://github.com/AsjidSiddique/TaskFlow">
  <img src="https://readme-typing-svg.demolab.com?font=JetBrains+Mono&weight=600&size=21&duration=3000&pause=900&color=13A8B8&center=true&vCenter=true&width=900&lines=A+desktop+to-do+app+built+with+Java+and+JavaFX;Add+%C2%B7+view+%C2%B7+update+%C2%B7+delete+%C2%B7+filter+tasks;Tasks+saved+to+a+text+file+and+reloaded+on+startup;Packaged+as+a+Windows+installer+with+Launch4j+and+Inno+Setup" alt="Typing SVG" />
</a>

<br/>

<a href="https://github.com/AsjidSiddique/TaskFlow/releases/download/v1.0/TaskFlow_Setup.exe"><img src="https://img.shields.io/badge/%E2%AC%87%20Download-TaskFlow__Setup.exe-1E7A4C?style=for-the-badge&labelColor=0A2342" alt="Download installer" /></a>
<a href="https://github.com/AsjidSiddique/TaskFlow"><img src="https://img.shields.io/badge/Source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source" /></a>
<a href="https://github.com/AsjidSiddique/TaskFlow/releases/tag/v1.0"><img src="https://img.shields.io/badge/Release-v1.0-0E7C8B?style=for-the-badge&labelColor=0A2342" alt="Release v1.0" /></a>
<a href="https://asjid-siddique-chi.vercel.app"><img src="https://img.shields.io/badge/Built%20by-Asjid%20Siddique-1E7A4C?style=for-the-badge&labelColor=0A2342" alt="Author" /></a>

<br/>

<img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
<img src="https://img.shields.io/badge/JavaFX-GUI-0E7C8B?style=flat-square" alt="JavaFX" />
<img src="https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven" />
<img src="https://img.shields.io/badge/NetBeans-1B6AC6?style=flat-square&logo=apachenetbeanside&logoColor=white" alt="NetBeans" />
<img src="https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white" alt="Git" />
<img src="https://img.shields.io/badge/Javadoc-docs-1E7A4C?style=flat-square" alt="Javadoc" />
<br/>
<img src="https://img.shields.io/github/last-commit/AsjidSiddique/TaskFlow?style=flat-square&color=0E7C8B" alt="Last commit" />
<img src="https://img.shields.io/github/repo-size/AsjidSiddique/TaskFlow?style=flat-square&color=0E7C8B" alt="Repo size" />
<img src="https://img.shields.io/github/languages/top/AsjidSiddique/TaskFlow?style=flat-square&color=0E7C8B" alt="Top language" />
<img src="https://img.shields.io/github/stars/AsjidSiddique/TaskFlow?style=flat-square&color=0E7C8B" alt="Stars" />

</div>

---

## 📑 Table of contents

[About](#-about) · [At a glance](#-at-a-glance) · [Download](#-download) · [Screenshots](#-screenshots) · [Features](#-features) · [Architecture](#-architecture) · [File handling](#-file-handling) · [Tech stack](#-tech-stack) · [Getting started](#-getting-started) · [Project structure](#-project-structure) · [Build the installer](#-build-the-installer) · [Git workflow](#-git-workflow) · [Testing](#-testing) · [Links](#-links) · [Author](#-author)

---

## 🧭 About

**TaskFlow** is a desktop task manager written in **Java** with a **JavaFX** interface. It was built as an Open-Ended Lab for the *Software Construction* course at the Military College of Signals, NUST. The goal was to build a working application with modern construction tools: an IDE, Git version control, Javadoc documentation and a packaged Windows release.

> **What it demonstrates:** object-oriented design, a JavaFX GUI, file-based persistence, a clean Git history, generated Javadoc and a downloadable installer.

---

## ⚡ At a glance

| | |
|---|---|
| **Type** | Desktop application (JavaFX) |
| **Language** | Java 21 |
| **Storage** | Plain text file (`tasks.txt`), loaded at startup |
| **Build tool** | Maven |
| **IDE** | NetBeans |
| **Version control** | Git + GitHub (7 commits) |
| **Docs** | Javadoc |
| **Packaging** | Launch4j (`.exe`) + Inno Setup (installer) |
| **Release** | [v1.0](https://github.com/AsjidSiddique/TaskFlow/releases/tag/v1.0) |

---

## ⬇️ Download

| | |
|---|---|
| **Windows installer** | [TaskFlow_Setup.exe](https://github.com/AsjidSiddique/TaskFlow/releases/download/v1.0/TaskFlow_Setup.exe) |
| **All releases** | [github.com/AsjidSiddique/TaskFlow/releases](https://github.com/AsjidSiddique/TaskFlow/releases) |

Run the installer and launch **TaskFlow** from the Start menu or desktop shortcut. A separate Java install is not needed if the installer bundles the runtime.
<!-- EDIT: delete the last sentence if your installer does NOT bundle Java. -->

---

## 📸 Screenshots

<!-- EDIT: add your screenshots to docs/screenshots/ with these names (PNG, about 1200px wide). -->

<div align="center">

| Main window | Add task | Edit task |
|:-:|:-:|:-:|
| <img src="docs/screenshots/app.png" width="260" alt="Main window" /> | <img src="docs/screenshots/add.png" width="260" alt="Add task" /> | <img src="docs/screenshots/edit.png" width="260" alt="Edit task" /> |

| Delete task | Category filter | Validation error |
|:-:|:-:|:-:|
| <img src="docs/screenshots/del.png" width="260" alt="Delete task" /> | <img src="docs/screenshots/filter.png" width="260" alt="Filter" /> | <img src="docs/screenshots/empty-title.png" width="260" alt="Title cannot be empty" /> |

</div>

---

## ✨ Features

- **Add tasks** from a simple form
- **View all tasks** in a list
- **Edit tasks** and save the changes
- **Delete tasks** you no longer need
- **Filter by category** to see only the tasks you want
- **Input validation** with clear messages, for example *Title cannot be empty.*
- **Persistent storage** in `tasks.txt`, so tasks are still there after you close the app
- **Windows installer** for one-click setup

---

## 🏗️ Architecture

```mermaid
flowchart LR
    U([User]) --> G[JavaFX UI<br/>forms · list · filter]
    G --> L[Task logic<br/>add · edit · delete · filter]
    L <--> F[(tasks.txt<br/>file storage)]
```

<!-- EDIT: replace the box names with your real class names (for example Task, TaskManager, FileHandler, MainApp). -->

---

## 💾 File handling

Tasks are stored in a readable text file. Each task is one `[task]` block of `key=value` lines. The file is **created automatically if it is missing** and **loaded when the app starts**. Every add, edit or delete is written back to it.

```text
[task]
title=Finish OEL report
category=Study
<!-- EDIT: paste a real block copied from your tasks.txt -->
```

---

## 🧰 Tech stack

<div align="center">

<img src="https://skillicons.dev/icons?i=java,maven,git,github,idea&theme=dark" alt="Tech stack icons" />

</div>

| Layer | Technology |
|---|---|
| Language | Java 21 |
| GUI | JavaFX |
| Build | Maven |
| IDE | NetBeans |
| Storage | Text file (`tasks.txt`) |
| Documentation | Javadoc |
| Version control | Git, Git Bash, GitHub |
| Packaging | Launch4j (exe), Inno Setup (installer) |

---

## 🚀 Getting started

### Prerequisites

- **JDK 21**
- **Maven** (or open the project in NetBeans)

### 1 · Clone

```bash
git clone https://github.com/AsjidSiddique/TaskFlow.git
cd TaskFlow
```

### 2 · Run

```bash
mvn clean javafx:run
```

<!-- EDIT: use the exact command that works for your pom.xml. -->

### 3 · Generate the Javadoc

```bash
mvn javadoc:javadoc
```

The HTML docs are created under `target/site/apidocs/`.

---

## 🗂️ Project structure

<!-- EDIT: run `tree -L 3 -I target` in the repo and paste the real tree here. -->

```text
TaskFlow/
├── src/main/java/      # application source (UI, logic, storage)
├── src/main/resources/ # FXML / CSS / images, if used
├── docs/screenshots/   # README images
├── tasks.txt           # saved tasks (created at first run)
├── pom.xml             # Maven build file
└── README.md
```

---

## 📦 Build the installer

1. Build the runnable JAR with Maven: `mvn clean package`
2. Wrap the JAR into `TaskFlow.exe` with **Launch4j**.
3. Create `TaskFlow_Setup.exe` from the exe with **Inno Setup**.
4. Upload `TaskFlow_Setup.exe` to a GitHub Release (tag `v1.0`).

---

## 🌿 Git workflow

The project was built in small steps, with one commit per change. Check the full list with:

```bash
git log --oneline
```

| Step | Command |
|---|---|
| Start the repo | `git init` |
| Stage changes | `git add .` |
| Save a commit | `git commit -m "message"` |
| See changes | `git diff` |
| Connect to GitHub | `git remote add origin https://github.com/AsjidSiddique/TaskFlow.git` |
| Upload | `git push -u origin main` |

---

## 🧪 Testing

| # | Test | Expected result |
|---|---|---|
| 1 | Add a task | Task appears in the list |
| 2 | Add a task with an empty title | Message: *Title cannot be empty.* |
| 3 | View the task list | All saved tasks are shown |
| 4 | View an empty list | Empty list, no crash |
| 5 | Update a task | Changes are saved |
| 6 | Update a task that does not exist | Handled without crashing |
| 7 | Delete a task | Task is removed |
| 8 | Filter by category | Only matching tasks are shown |

<!-- EDIT: keep only the tests you actually ran. -->

---

## 🔗 Links

| | |
|---|---|
| **⬇️ Installer** | [TaskFlow_Setup.exe](https://github.com/AsjidSiddique/TaskFlow/releases/download/v1.0/TaskFlow_Setup.exe) |
| **💻 Source code** | [github.com/AsjidSiddique/TaskFlow](https://github.com/AsjidSiddique/TaskFlow) |
| **📦 Release v1.0** | [Release page](https://github.com/AsjidSiddique/TaskFlow/releases/tag/v1.0) |
| **🧑‍💻 My portfolio** | [asjid-siddique-chi.vercel.app](https://asjid-siddique-chi.vercel.app) |
| **📑 Resume** | [asjid-siddique-chi.vercel.app/resume](https://asjid-siddique-chi.vercel.app/resume) |
| **💼 LinkedIn** | [linkedin.com/in/asjidsiddique469](https://www.linkedin.com/in/asjidsiddique469/) |
| **🐙 GitHub profile** | [github.com/AsjidSiddique](https://github.com/AsjidSiddique) |

### 🚀 More projects

| Project | What it is | Source |
|---|---|---|
| **Viro.pk** | Live e-commerce platform and PWA | [GitHub](https://github.com/AsjidSiddique/VIRO) |
| **PCBDefect-X** | Deep-learning PCB defect detection | [GitHub](https://github.com/AsjidSiddique/PCBDefect-X) |
| **FraudShield** | Explainable fraud detection | [GitHub](https://github.com/AsjidSiddique/Fraudshield) |
| **OS Kernel Simulator** | CPU scheduling and paging simulator | [GitHub](https://github.com/AsjidSiddique/OS-Kernel-Simulator) |

---

## 👨‍💻 Author

<div align="center">

**Asjid Siddique** — Software Engineering student @ NUST · Full-stack developer · Building toward AI/ML research

<a href="https://asjid-siddique-chi.vercel.app"><img src="https://img.shields.io/badge/Portfolio-0A2342?style=for-the-badge&logo=vercel&logoColor=13A8B8" alt="Portfolio" /></a>
<a href="https://github.com/AsjidSiddique"><img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub" /></a>
<a href="https://www.linkedin.com/in/asjidsiddique469/"><img src="https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white" alt="LinkedIn" /></a>
<a href="mailto:asjadsaddique4@gmail.com"><img src="https://img.shields.io/badge/Email-EA4335?style=for-the-badge&logo=gmail&logoColor=white" alt="Email" /></a>

<br/><br/>

⭐ If this project helped you, consider giving the repo a star.

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:1E7A4C,50:0E7C8B,100:0A2342&height=110&section=footer" width="100%" alt="footer" />

</div>
