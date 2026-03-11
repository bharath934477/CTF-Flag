import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class RegistrationStore {
    private final File file;

    public RegistrationStore(String path) {
        this.file = new File(path);
        ensureFile();
    }

    private void ensureFile() {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            if (!file.exists()) {
                try (FileWriter fw = new FileWriter(file, false)) {
                    fw.write("[\n]\n");
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize data file: " + e.getMessage(), e);
        }
    }

    public synchronized void append(String jsonObject) {
        try {
            String content = java.nio.file.Files.readString(file.toPath());
            content = content.trim();
            if (content.endsWith("]")) {
                String withoutBracket = content.substring(0, content.length() - 1).trim();
                if (withoutBracket.endsWith("[")) {
                    content = "[" + jsonObject + "]\n";
                } else {
                    content = withoutBracket + ",\n" + jsonObject + "\n]\n";
                }
            } else {
                content = "[" + jsonObject + "]\n";
            }
            try (FileWriter fw = new FileWriter(file, false)) {
                fw.write(content);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to append registration: " + e.getMessage(), e);
        }
    }
}
