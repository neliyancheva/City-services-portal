package data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import models.NewRequestData;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class TestData {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path REQUESTS_FILE = Path.of("src", "test", "resources", "requests.json");

    private TestData() {
    }

    public static Stream<NewRequestData> requests() {
        return readRequests().stream().map(NewRequestData::withUniqueTitle);
    }

    public static NewRequestData defaultRequest() {
        return readRequests().getFirst();
    }

    private static List<NewRequestData> readRequests() {
        try {
            return MAPPER.readValue(REQUESTS_FILE.toFile(), new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read test data from " + REQUESTS_FILE, e);
        }
    }
}
