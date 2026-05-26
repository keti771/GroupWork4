package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import steps.BookingSteps;

public class BookingTest {
    private BookingSteps bookingSteps;
    private String token;
    private int bookingId;

    @BeforeClass
    public void setup() {
        // ვიდრე ტესტებს დავიწყებთ, უნდა დავაინიციალოტ Step-ების კლასი
        bookingSteps = new BookingSteps();
    }

    @Test(priority = 1, groups = {"booking-lifecycle"})
    @Story("ბუკინგის მართვის სრული ციკლი")
    @Description("ტესტი აგენერირებს ტოკენს, ქმნის ბუკინგს, ამოწმებს მონაცემებს, ანახლებს მათ და ხელახლა ახდენს ვალიდაციას.")
    public void testCompleteBookingLifecycle() {

        // ნაბიჯი 1: ჯერ ვქმნით ტოკენს
        token = bookingSteps.createToken("admin", "password123");
        Assert.assertNotNull(token, "ტოკენის გენერაცია ჩავარდა!");

        // ნაბიჯი 2: მერე კეთდება ბუკინგი
        String initialBookingBody = "{\n" +
                "    \"firstname\" : \"Skillwill\",\n" +
                "    \"lastname\" : \"Academy\",\n" +
                "    \"totalprice\" : 1000,\n" +
                "    \"depositpaid\" : true,\n" +
                "    \"bookingdates\" : {\n" +
                "        \"checkin\" : \"2024-01-01\",\n" +
                "        \"checkout\" : \"2024-01-05\"\n" +
                "    },\n" +
                "    \"additionalneeds\" : \"Breakfast\"\n" +
                "}";

        Response createResponse = bookingSteps.createBooking(initialBookingBody);

        // ვალიდაცია: სტატუს კოდი 200
        Assert.assertEquals(createResponse.getStatusCode(), 200, "ბუკინგი ვერ შეიქმნა!");

        // ექსტრაქცია: bookingId-ის შენახვა
        bookingId = createResponse.jsonPath().getInt("bookingid");
        Assert.assertTrue(bookingId > 0, "ბუკინგის ID არასწორია!");

        // ნაბიჯი 3: უნდა გადავამოწმოტ შექმნილი ბუკინგი
        Response getResponse = bookingSteps.getBooking(bookingId);
        Assert.assertEquals(getResponse.getStatusCode(), 200);

        // ვამოწმებთ, რომ სწორი მონაცემები დაბრუნდა
        Assert.assertEquals(getResponse.jsonPath().getString("firstname"), "Skillwill");
        Assert.assertEquals(getResponse.jsonPath().getString("lastname"), "Academy");
        Assert.assertEquals(getResponse.jsonPath().getBoolean("depositpaid"), true);

        // ნაბიჯი 4: ბუკინგის განახლება (PATCH) - მხოლოდ additionalneeds
        String updateBody = "{\n" +
                "    \"additionalneeds\" : \"Breakfast, Lunch, Room cleaning service\"\n" +
                "}";

        Response updateResponse = bookingSteps.partialUpdateBooking(bookingId, token, updateBody);

        // ვალიდაცია: განახლება წარმატებით დასრულდა (200 OK)
        Assert.assertEquals(updateResponse.getStatusCode(), 200, "ბუკინგის განახლება ჩავარდა!");

        // ნაბიჯი 5: განახლებულ ინფორმაციას ხელახლა გამოწმებთ (GET)
        Response finalGetResponse = bookingSteps.getBooking(bookingId);
        Assert.assertEquals(finalGetResponse.getStatusCode(), 200);

        // ვამოწმებთ, რომ additionalneeds ნამდვილად განახლდა
        String expectedNeeds = "Breakfast, Lunch, Room cleaning service";
        Assert.assertEquals(finalGetResponse.jsonPath().getString("additionalneeds"), expectedNeeds,
                "additionalneeds პარამეტრი არ განახლებულა სწორად!");
    }
}
