package jobpilot;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.nio.file.Path;

public class ApplicationStore {
    private final Path file;

    public ApplicationStore(Path file) {
        this.file = file;
    }

    public void save(List<Application> applications) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        List<SavedApplication> savedApps = applications.stream().map(SavedApplication::from).toList();
        JsonMapper mapper = new JsonMapper();
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(savedApps);
        Files.writeString(file, json);
    }

    public List<SavedApplication> load() throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }
        JsonMapper mapper = new JsonMapper();
        String json = Files.readString(file);
        try {
            return List.of(mapper.readValue(json, SavedApplication[].class));
        } catch (JacksonException e) {
            throw new IOException("Failed to load applications from " + file, e);
        }
    }
}
