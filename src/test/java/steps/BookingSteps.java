package steps;

import io.restassured.response.Response;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import java.util.HashMap;
import java.util.Map;

public class BookingSteps {

    private final String BASE_URL = "https://restful-booker.herokuapp.com";

    @Step("ავტორიზაციის ტოკენის გენერაცია")
    public String createToken(String username, String password) {

        // ვამზადებთ Body-ს ტოკენისთვის
        Map<String, String> authBody = new HashMap<>();
        authBody.put("username", username);
        authBody.put("password", password);

        Response response = RestAssured.given()
                .filter(new AllureRestAssured()) // აინტეგრირებს რექვესთს Allure-ში
                .header("Content-Type", "application/json")
                .body(authBody)
                .post(BASE_URL + "/auth");

        // მხოლოდ ტოკენის სტრინგი
        return response.jsonPath().getString("token");
    }

    @Step("ახალი ბუქინგის შექმნა")
    public Response createBooking(String bookingBody) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .body(bookingBody)
                .post(BASE_URL + "/booking");
    }

    @Step("ბუქინგის ინფორმაციის წამოღება bookingId-ით")
    public Response getBooking(int bookingId) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .get(BASE_URL + "/booking/" + bookingId);
    }

    @Step("ბუქინგის ნაწილობრივი განახლება (PATCH) bookingId-ით")
    public Response partialUpdateBooking(int bookingId, String token, String updateBody) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                // ავტორიზაციისთვის დოკუმენტაცია ითხოვს ჰედერში Cookie-ს გადაცემას
                .header("Cookie", "token=" + token)
                .body(updateBody)
                .patch(BASE_URL + "/booking/" + bookingId);
    }
}