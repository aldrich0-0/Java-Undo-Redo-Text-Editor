/**
 * An immutable command describing one edit (the Command pattern).
 *
 * <p>Each action stores the exact characters it inserted or removed at the end
 * of the document, so it can be both applied and reverted without keeping full
 * document snapshots.</p>
 */
public final class EditorAction {

    private final ActionType type;
    private final String text; // exact characters appended (TYPE) or removed (DELETE)

    /**
     * @param type the kind of edit
     * @param text the exact characters added or removed, including any separator space
     */
    public EditorAction(ActionType type, String text) {
        this.type = type;
        this.text = text;
    }

    public ActionType getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    /** Applies this action to the end of the given document. */
    public void apply(StringBuilder doc) {
        if (type == ActionType.TYPE) {
            doc.append(text);
        } else {
            doc.setLength(doc.length() - text.length());
        }
    }

    /** Reverts this action on the given document (the inverse of {@link #apply}). */
    public void revert(StringBuilder doc) {
        if (type == ActionType.TYPE) {
            doc.setLength(doc.length() - text.length());
        } else {
            doc.append(text);
        }
    }

    @Override
    public String toString() {
        return type + " \"" + text + "\"";
    }
}
