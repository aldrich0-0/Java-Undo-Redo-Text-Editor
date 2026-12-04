import java.util.Scanner;

/**
 * Interactive command-line front end for {@link TextEditor}.
 *
 * <p>Commands (case-insensitive): type &lt;text&gt;, delete, undo, redo,
 * history | stacks | print, demo, help, exit | quit.</p>
 */
public class Main {

    private static final String HELP =
            "Commands:\n"
          + "  type <text>   append text to the document\n"
          + "  delete        remove the last word\n"
          + "  undo          undo the last edit\n"
          + "  redo          redo the last undone edit\n"
          + "  history       show document + undo/redo stacks (also: stacks, print)\n"
          + "  demo          run a scripted demonstration\n"
          + "  help          show this help\n"
          + "  exit | quit   leave the editor";

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        System.out.println("Undo/Redo Text Editor. Type 'help' for commands.");
        System.out.println(HELP);

        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.print("\n> ");
                if (!in.hasNextLine()) {
                    break; // end of input (e.g. piped input or Ctrl+D)
                }
                String line = in.nextLine().strip();
                if (line.isEmpty()) {
                    continue;
                }
                if (!handle(editor, line)) {
                    break;
                }
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Executes one command line.
     *
     * @return false if the program should exit
     */
    static boolean handle(TextEditor editor, String line) {
        String[] parts = line.split("\\s+", 2);
        String cmd = parts[0].toLowerCase();
        String arg = parts.length > 1 ? parts[1] : "";

        switch (cmd) {
            case "type":
            case "add":
                if (editor.type(arg)) {
                    show(editor);
                } else {
                    System.out.println("Nothing to type. Usage: type <text>");
                }
                break;
            case "delete":
                if (editor.deleteLastWord()) {
                    show(editor);
                } else {
                    System.out.println("The document is empty; nothing to delete.");
                }
                break;
            case "undo":
                if (editor.undo()) {
                    show(editor);
                } else {
                    System.out.println("Nothing to undo: the undo stack is empty.");
                }
                break;
            case "redo":
                if (editor.redo()) {
                    show(editor);
                } else {
                    System.out.println("Nothing to redo: the redo stack is empty.");
                }
                break;
            case "history":
            case "stacks":
            case "print":
                System.out.print(editor.describe());
                break;
            case "demo":
                runDemo();
                break;
            case "help":
                System.out.println(HELP);
                break;
            case "exit":
            case "quit":
                return false;
            default:
                System.out.println("Unknown command '" + cmd + "'. Type 'help' for commands.");
        }
        return true;
    }

    private static void show(TextEditor editor) {
        System.out.println("Document: \"" + editor.getDocument() + "\"");
    }

    /** A short scripted run that shows undo, redo and redo-clearing on a new edit. */
    private static void runDemo() {
        TextEditor demo = new TextEditor();
        String[] script = {
            "type hello", "type world", "type again",
            "undo", "undo", "history",
            "redo", "history",
            "type java", "history",
            "redo", "undo", "undo", "undo", "undo"
        };
        for (String command : script) {
            System.out.println("\n[demo] " + command);
            handle(demo, command);
        }
    }
}
