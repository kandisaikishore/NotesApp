import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class NotesAppTest {
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws Exception {
        Path notes = Path.of("notes.txt");
        Files.deleteIfExists(notes);

        try {
            NotesApp.writeNote("first");
            NotesApp.writeNote("second");
            String saved = Files.readString(notes);
            check(saved.contains("first") && saved.contains("second"),
                    "notes should append without overwriting");

            ByteArrayInputStream input = new ByteArrayInputStream(
                    "not-a-number\\n3\\n".getBytes(StandardCharsets.UTF_8));
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            java.io.InputStream originalIn = System.in;
            try {
                System.setIn(input);
                System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
                NotesApp.main(new String[0]);
            } finally {
                System.setIn(originalIn);
                System.setOut(originalOut);
            }

            String console = output.toString(StandardCharsets.UTF_8);
            check(console.contains("Invalid choice"),
                    "non-numeric menu input should show a validation message");
            check(console.contains("Exiting Notes App"),
                    "the application should continue and accept the next valid choice");

            System.out.println("Notes tests passed");
        } finally {
            Files.deleteIfExists(notes);
        }
    }
}
