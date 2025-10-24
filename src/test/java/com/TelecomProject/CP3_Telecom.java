package com.TelecomProject;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import static org.testng.Assert.*;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import io.restassured.response.Response;

import static io.restassured.RestAssured.*;

public class CP3_Telecom 
{
    String tokenvalue;
    String logintoken;
    String id;

    ExtentReports extent;
    ExtentTest test;

    // ---------------------- REPORT SETUP ----------------------
    @BeforeSuite
    public void setupReport() {
        ExtentSparkReporter reporter = new ExtentSparkReporter("TelecomAPIReport.html");
        reporter.config().setDocumentTitle("Telecom API Automation Report");
        reporter.config().setReportName("Thinking Tester API Suite");

        extent = new ExtentReports();
        extent.attachReporter(reporter);
        extent.setSystemInfo("Tester", "Aditya Singh");
        extent.setSystemInfo("Environment", "QA");
    }

    @AfterMethod
    public void getResult(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail("Test Failed: " + result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test Passed");
        } else {
            test.skip("Test Skipped");
        }
    }

    @AfterSuite
    public void tearDownReport() {
        extent.flush();
    }

    // ---------------------- TEST CASES ----------------------

    @Test(priority = 1)
    public void addNewUser() {
        test = extent.createTest("Add New User");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .body("{ \n"
                        + "\"firstName\": \"Aditya\", \n"
                        + "\"lastName\": \"Singh\", \n"
                        + "\"email\": \"aditya" + System.currentTimeMillis() + "@gmail.com\", \n"
                        + "\"password\": \"test123\" \n"
                        + "}")
                .when().post("https://thinking-tester-contact-list.herokuapp.com/users");

        res.then().log().body();
        tokenvalue = res.jsonPath().getString("token");
        System.out.println("New User created with status code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 201, "Status code should be 201 for user creation");
        assertNotNull(tokenvalue, "Token should not be null");

        test.info("Status Code: " + res.statusCode());
        test.info("Token: " + tokenvalue);
    }

    @Test(priority = 2, dependsOnMethods = "addNewUser")
    public void getProfile() {
        test = extent.createTest("Get User Profile");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + tokenvalue)
                .when().get("https://thinking-tester-contact-list.herokuapp.com/users/me");

        res.then().log().body();
        System.out.println("User Profile fetched with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for fetching profile");
        assertEquals(res.jsonPath().getString("firstName"), "Aditya", "First name should match");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 3, dependsOnMethods = "addNewUser")
    public void updateUser() {
        test = extent.createTest("Update User Profile");

        String newEmail = "adityatest" + System.currentTimeMillis() + "@gmail.com";

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + tokenvalue)
                .body("{ \n"
                        + "\"firstName\": \"Aditya\", \n"
                        + "\"lastName\": \"Singh\", \n"
                        + "\"email\": \"" + newEmail + "\", \n"
                        + "\"password\": \"test123\" \n"
                        + "} ")
                .when().patch("https://thinking-tester-contact-list.herokuapp.com/users/me");

        res.then().log().body();
        System.out.println("User updated with status code : " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for user update");
        assertEquals(res.jsonPath().getString("email"), newEmail, "Email should be updated");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 4)
    public void loginUser() {
        test = extent.createTest("Login User");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .body("{ \n"
                        + "\"email\": \"aditya29@gmail.com\", \n"
                        + "\"password\": \"test123\" \n"
                        + "} ")
                .when().post("https://thinking-tester-contact-list.herokuapp.com/users/login");

        res.then().log().body();
        logintoken = res.jsonPath().getString("token");
        System.out.println("User login with status code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for login");
        assertNotNull(logintoken, "Login token should not be null");

        test.info("Status Code: " + res.statusCode());
        test.info("Login Token: " + logintoken);
    }

    @Test(priority = 5, dependsOnMethods = "loginUser")
    public void addContact() {
        test = extent.createTest("Add Contact");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .body("{ \n"
                        + "\"firstName\": \"Aditya\", \n"
                        + "\"lastName\": \"Singh\", \n"
                        + "\"birthdate\": \"1999-01-01\", \n"
                        + "\"email\": \"AdityaTest@gmail.com\", \n"
                        + "\"phone\": \"8658523658\", \n"
                        + "\"street1\": \"5 Main St.\", \n"
                        + "\"street2\": \"Apartment 5\", \n"
                        + "\"city\": \"Bhopal\", \n"
                        + "\"stateProvince\": \"MP\", \n"
                        + "\"postalCode\": \"12345\", \n"
                        + "\"country\": \"India\" \n"
                        + "}")
                .when().post("https://thinking-tester-contact-list.herokuapp.com/contacts");

        res.then().log().body();
        id = res.jsonPath().getString("_id");
        System.out.println("User contact created with status code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 201, "Status code should be 201 for contact creation");
        assertNotNull(id, "Contact ID should not be null");

        test.info("Status Code: " + res.statusCode());
        test.info("Contact ID: " + id);
    }

    @Test(priority = 6)
    public void getContactList() {
        test = extent.createTest("Get Contact List");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .when().get("https://thinking-tester-contact-list.herokuapp.com/contacts");

        res.then().log().body();
        System.out.println("Contact list fetched with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for contact list");
        assertTrue(res.jsonPath().getList("$").size() > 0, "Contact list should not be empty");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 7)
    public void getContact() {
        test = extent.createTest("Get Single Contact");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .when().get("https://thinking-tester-contact-list.herokuapp.com/contacts/" + id);

        res.then().log().body();
        System.out.println("Contact data fetched with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for fetching contact");
        assertEquals(res.jsonPath().getString("firstName"), "Aditya", "First name should match");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 8)
    public void updateContact() {
        test = extent.createTest("Update Contact (PUT)");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .body("{ \n"
                        + "\"firstName\": \"Aditya\", \n"
                        + "\"lastName\": \"Singh\", \n"
                        + "\"birthdate\": \"1999-02-02\", \n"
                        + "\"email\": \"newAditya@gmail.com\", \n"
                        + "\"phone\": \"8005554242\", \n"
                        + "\"street1\": \"13 School St.\", \n"
                        + "\"street2\": \"Apartment 7\", \n"
                        + "\"city\": \"Pune\", \n"
                        + "\"stateProvince\": \"MH\", \n"
                        + "\"postalCode\": \"A1A1A1\", \n"
                        + "\"country\": \"India\" \n"
                        + "} ")
                .when().put("https://thinking-tester-contact-list.herokuapp.com/contacts/" + id);

        res.then().log().body();
        System.out.println("User updated with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for contact update");
        assertEquals(res.jsonPath().getString("email"), "newaditya@gmail.com", "Email should be updated");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 9)
    public void updateContactPatch() {
        test = extent.createTest("Update Contact (PATCH)");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .body("{ \n"
                        + "\"firstName\": \"Amit\", \n"
                        + "\"lastName\": \"Singh\"} ")
                .when().patch("https://thinking-tester-contact-list.herokuapp.com/contacts/" + id);

        res.then().log().body();
        System.out.println("User updated partially with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for contact patch");
        assertEquals(res.jsonPath().getString("firstName"), "Amit", "First name should be updated");

        test.info("Status Code: " + res.statusCode());
    }

    @Test(priority = 10)
    public void logoutUser() {
        test = extent.createTest("Logout User");

        Response res = given()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + logintoken)
                .when().post("https://thinking-tester-contact-list.herokuapp.com/users/logout");

        res.then().log().body();
        System.out.println("User logout with code: " + res.statusCode());

        // Assertions
        assertEquals(res.statusCode(), 200, "Status code should be 200 for logout");

        test.info("Status Code: " + res.statusCode());
    }
}

