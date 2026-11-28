package com.travello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;


@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class BookingServiceApplicationTests {

    @LocalServerPort
    private int port;


    @Test
    void testGetAllBookings() throws Exception {

        // URL of the randomly started Booking Service
        String url =
                "http://localhost:" + port + "/api/bookings";


        // Create HTTP client
        HttpClient client =
                HttpClient.newHttpClient();


        // Create GET request
        HttpRequest request =
                HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();


        // Send request
        HttpResponse<String> response =
                client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );


        // Check HTTP status
        assertEquals(
                200,
                response.statusCode()
        );


        // Check response body
        assertNotNull(
                response.body()
        );
    }
}