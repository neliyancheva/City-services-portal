package models;

import data.TestData;
import lombok.Builder;

@Builder(toBuilder = true)
public record NewRequestData(
        String title,
        String description,
        String category,
        Priority priority,
        String streetAddress,
        String city,
        String postalCode,
        String locationDescription,
        String email,
        String phone
) {
    public static NewRequestDataBuilder builder() {
        return TestData.defaultRequest().withUniqueTitle().toBuilder();
    }

    public NewRequestData withUniqueTitle() {
        return toBuilder().title(title + " " + System.currentTimeMillis()).build();
    }
}
