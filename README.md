Java Undo/Redo Text Editor

A command-line text editor written in Java that supports unlimited undo and redo, built on two stacks. It is a small, readable example of the stack data structure and the Command pattern.

Features
Add text to a document with type <text>
Remove the last word with delete
Unlimited undo and redo
A new edit clears the redo history, like a real editor
history shows the document plus the contents of both stacks, so you can see how they behave
Case-insensitive commands, with friendly messages instead of crashes on empty stacks or bad input
Built-in demo command and a test suite with no external dependencies (no JUnit needed)
Project Structure
.
├── Main.java          Interactive command loop (Scanner) and the demo
├── TextEditor.java    The editor: document + undo stack + redo stack
├── EditorAction.java  One edit as a command (apply / revert)
├── ActionType.java    Enum of edit kinds: TYPE, DELETE
├── EditorTests.java   Self-contained tests
└── README.md
Requirements
JDK 11 or newer (the code uses String.isBlank() and strip())

Check whether Java is installed:

java -version
javac -version

Both commands must print a version number. If either says "not recognized" or "command not found", install a JDK (next section).

Setup
1. Install a JDK
Windows: download the Temurin JDK 21 .msi installer from https://adoptium.net and tick "Add to PATH" during setup. Or run:
winget install EclipseAdoptium.Temurin.21.JDK
macOS: brew install --cask temurin
Linux (Debian/Ubuntu): sudo apt install default-jdk

After installing, close and reopen your terminal, then run java -version and javac -version again to confirm.

2. Get the code

Either clone the repository (replace <your-username> and the repo name with yours):

git clone https://github.com/<your-username>/java-undo-redo-text-editor.git
cd java-undo-redo-text-editor

or click Code → Download ZIP on GitHub, extract it, and open a terminal in the extracted folder.

Tip (Windows): open the folder in File Explorer, click the address bar, type cmd, and press Enter. A terminal opens already inside the folder.

3. Compile

From inside the project folder:

javac *.java

If *.java isn't expanded by your shell, list the files instead:

javac ActionType.java EditorAction.java TextEditor.java Main.java EditorTests.java

This creates .class files next to the sources. No output means success.

Run
Run the tests
java EditorTests

Expected output:

PASS: typing
PASS: undo
PASS: redo
PASS: new edit clears redo
PASS: delete
PASS: empty stacks
PASS: full undo/redo round trip
All 7 tests passed.
Run the editor
java Main

You will see a > prompt. Type a command and press Enter.

Commands

Commands are not case-sensitive (UNDO, Undo and undo all work).

Command	What it does
type <text> (or add <text>)	Appends text to the end of the document
delete	Removes the last word
undo	Reverses the most recent edit
redo	Re-applies the most recently undone edit
history (or stacks, print)	Shows the document, the undo stack and the redo stack
demo	Runs a scripted demonstration
help	Lists the commands
exit (or quit)	Closes the editor
Example Session
> type hello world
Document: "hello world"

> type again
Document: "hello world again"

> undo
Document: "hello world"

> history
Document : "hello world"
Undo stack (top first, size 1):
  -> TYPE "hello world"
Redo stack (top first, size 1):
  -> TYPE " again"

> redo
Document: "hello world again"

> undo
Document: "hello world"

> type java
Document: "hello world java"

> redo
Nothing to redo: the redo stack is empty.

The last redo does nothing because typing java was a new edit, which cleared the redo stack.

How It Works
The two stacks

The editor keeps two stacks of actions (Deque<EditorAction>):

Undo stack holds edits that have been applied. The most recent is on top.
Redo stack holds edits that were undone. The most recently undone is on top.
Operation	What happens
Edit (type / delete)	Apply the action to the document, push it onto the undo stack, clear the redo stack
Undo	Pop from the undo stack, revert it on the document, push it onto the redo stack
Redo	Pop from the redo stack, re-apply it to the document, push it onto the undo stack

If the stack you need is empty, undo or redo returns false and the program prints a helpful message.

Why a new edit clears the redo stack

After you undo, the redo stack holds a possible "future". Once you make a different edit, that future no longer fits the document, so the old redo steps are discarded. This is the same behavior as most editors.

Actions as commands

Each edit is an EditorAction made of an ActionType (TYPE or DELETE) and the exact text that was added or removed (including any separating space). That makes every action reversible without storing a full copy of the document:

TYPE: apply appends the text, revert removes it from the end.
DELETE: apply removes the text from the end, revert appends it back.

For example, delete on "the quick fox" stores " fox" as the removed text. Undoing it appends " fox" back, restoring the document exactly.

Class overview
ActionType: the enum of edit kinds.
EditorAction: an immutable command with apply(doc) and revert(doc).
TextEditor: owns the document (StringBuilder) and both stacks, and exposes type, deleteLastWord, undo, redo, describe, plus getters used by the tests.
Main: the interactive loop. It reads lines with Scanner, splits the command from its argument, lowercases the command, and calls TextEditor.
EditorTests: plain Java checks (no framework) covering typing, undo, redo, clearing redo on a new edit, delete, empty stacks, and a full undo/redo round trip.
Notes
One type command is one undo step, however many words it contains.
type ignores blank input, and delete on an empty document does nothing; both print a message.
Unknown commands print a message and the editor keeps running.
Input ending (for example Ctrl+D, or piped input running out) exits cleanly.
Troubleshooting
Problem	Fix
'javac' is not recognized / command not found	Install a JDK and reopen your terminal (see Setup step 1)
javac reports file not found	You are in the wrong folder. Use dir (Windows) or ls (macOS/Linux) and make sure Main.java is listed
Could not find or load main class Main	Run javac *.java first, and run java Main from the same folder
Compile error about isBlank or strip	Your JDK is older than 11. Install a newer one
cd says the path cannot be found	Use your real folder path, in quotes if it contains spaces
