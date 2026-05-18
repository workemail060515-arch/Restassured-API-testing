package tests;

import com.github.javafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.Test;
import payload.UserPayload;

public class UtilityTests {

    @Test
    public void generatedEmailShouldNotBeBlank() {
        UserPayload payload = new UserPayload();
        payload.setEmail(Faker.instance().internet().emailAddress());

        Assert.assertNotNull(payload.getEmail(), "Email should not be null");
        Assert.assertFalse(payload.getEmail().isBlank(), "Email should not be blank");
    }
}
