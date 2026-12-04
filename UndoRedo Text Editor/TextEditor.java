import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * A text editor with unlimited undo/redo, built on two stacks.
 *
 * <ul>
 *   <li><b>Undo stack</b>: actions that have been applied, most recent on top.</li>
 *   <li><b>Redo stack</b>: actions that were undone, most recently undone on top.</li>
 * </ul>
 *
 * <p>Any new edit clears the redo stack, because it starts a new branch of
 * history that makes the old redo steps invalid.</p>
 */
public class TextEditor {

    private final StringBuilder document = new StringBuilder();
    private final Deque<EditorAction> undoStack = new ArrayDeque<>();
    private final Deque<EditorAction> redoStack = new ArrayDeque<>();

    /** Returns the current document text. */
    public String getDocument() {
        return document.toString();
    }

    /**
     * Appends text to the document, separated from existing text by one space.
     *
     * @return false if the text is blank and nothing was done
     */
    public boolean type(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String trimmed = text.strip();
        String inserted = document.length() == 0 ? trimmed : " " + trimmed;
        execute(new EditorAction(ActionType.TYPE, inserted));
        return true;
    }

    /**
     * Removes the last word of the document.
     *
     * @return false if the document is empty and nothing was done
     */
    public boolean deleteLastWord() {
        if (document.length() == 0) {
            return false;
        }
        int lastSpace = document.lastIndexOf(" ");
        // Include the separating space in the removed text so undo restores it exactly.
        String removed = lastSpace < 0 ? document.toString() : document.substring(lastSpace);
        execute(new EditorAction(ActionType.DELETE, removed));
        return true;
    }

    /** Applies a new action, records it for undo and invalidates redo history. */
    private void execute(EditorAction action) {
        action.apply(document);
        undoStack.push(action);
        redoStack.clear();
    }

    /**
     * Reverts the most recent action.
     *
     * @return false if there is nothing to undo
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        EditorAction action = undoStack.pop();
        action.revert(document);
        redoStack.push(action);
        return true;
    }

    /**
     * Re-applies the most recently undone action.
     *
     * @return false if there is nothing to redo
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        EditorAction action = redoStack.pop();
        action.apply(document);
        undoStack.push(action);
        return true;
    }

    /** Undo stack contents, top of stack first. */
    public List<EditorAction> getUndoHistory() {
        return new ArrayList<>(undoStack);
    }

    /** Redo stack contents, top of stack first. */
    public List<EditorAction> getRedoHistory() {
        return new ArrayList<>(redoStack);
    }

    /** Builds a readable report of the document and both stacks. */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("Document : \"").append(document).append("\"\n");
        appendStack(sb, "Undo stack", undoStack);
        appendStack(sb, "Redo stack", redoStack);
        return sb.toString();
    }

    private static void appendStack(StringBuilder sb, String name, Deque<EditorAction> stack) {
        sb.append(name).append(" (top first, size ").append(stack.size()).append("):");
        if (stack.isEmpty()) {
            sb.append(" [empty]\n");
            return;
        }
        sb.append('\n');
        int i = 0;
        for (EditorAction a : stack) {
            sb.append(i == 0 ? "  -> " : "     ").append(a).append('\n');
            i++;
        }
    }
}
