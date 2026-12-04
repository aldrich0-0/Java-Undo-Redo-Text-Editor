/**
 * Dependency-free tests. Run with: {@code java EditorTests}.
 * (Uses explicit checks rather than {@code assert}, so no {@code -ea} flag is needed.)
 */
public class EditorTests {

    private static int passed = 0;

    public static void main(String[] args) {
        typingBuildsDocument();
        undoRevertsAndFillsRedo();
        redoReappliesAndRefillsUndo();
        newEditClearsRedo();
        deleteAndItsUndo();
        emptyStacksAreHandled();
        manyUndosThenManyRedos();
        System.out.println("All " + passed + " tests passed.");
    }

    private static void typingBuildsDocument() {
        TextEditor e = new TextEditor();
        e.type("hello");
        e.type("  world ");
        check("hello world", e.getDocument());
        check(2, e.getUndoHistory().size());
        check(0, e.getRedoHistory().size());
        check(false, e.type("   "));
        done("typing");
    }

    private static void undoRevertsAndFillsRedo() {
        TextEditor e = new TextEditor();
        e.type("a");
        e.type("b");
        check(true, e.undo());
        check("a", e.getDocument());
        check(1, e.getUndoHistory().size());
        check(1, e.getRedoHistory().size());
        e.undo();
        check("", e.getDocument());
        done("undo");
    }

    private static void redoReappliesAndRefillsUndo() {
        TextEditor e = new TextEditor();
        e.type("a");
        e.type("b");
        e.undo();
        check(true, e.redo());
        check("a b", e.getDocument());
        check(2, e.getUndoHistory().size());
        check(0, e.getRedoHistory().size());
        done("redo");
    }

    private static void newEditClearsRedo() {
        TextEditor e = new TextEditor();
        e.type("one");
        e.type("two");
        e.undo();
        check(1, e.getRedoHistory().size());
        e.type("three");
        check(0, e.getRedoHistory().size());
        check(false, e.redo());
        check("one three", e.getDocument());
        done("new edit clears redo");
    }

    private static void deleteAndItsUndo() {
        TextEditor e = new TextEditor();
        e.type("the quick fox");
        e.deleteLastWord();
        check("the quick", e.getDocument());
        e.undo();
        check("the quick fox", e.getDocument());
        e.redo();
        check("the quick", e.getDocument());
        e.deleteLastWord();
        e.deleteLastWord();
        check("", e.getDocument());
        check(false, e.deleteLastWord());
        e.undo();
        check("the", e.getDocument());
        done("delete");
    }

    private static void emptyStacksAreHandled() {
        TextEditor e = new TextEditor();
        check(false, e.undo());
        check(false, e.redo());
        check("", e.getDocument());
        done("empty stacks");
    }

    private static void manyUndosThenManyRedos() {
        TextEditor e = new TextEditor();
        String[] words = {"a", "b", "c", "d"};
        for (String w : words) e.type(w);
        while (e.undo()) { /* undo everything */ }
        check("", e.getDocument());
        while (e.redo()) { /* redo everything */ }
        check("a b c d", e.getDocument());
        done("full undo/redo round trip");
    }

    private static void check(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void done(String name) {
        passed++;
        System.out.println("PASS: " + name);
    }
}
