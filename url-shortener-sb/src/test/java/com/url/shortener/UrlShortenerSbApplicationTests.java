package com.url.shortener;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:tests")
class UrlShortenerSbApplicationTests {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final JsonMapper json = new JsonMapper();

    private HttpResponse<String> request(String path, String token, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String register(String name) throws Exception {
        var response = request("/api/auth/register", null, """
                {"email":"%s@example.org","username":"%s","password":"pass1234"}
                """.formatted(name, name));
        assertEquals(200, response.statusCode(), response.body());
        return json.readTree(response.body()).get("token").asString();
    }

    @Test
    void linksAndDailyAnalyticsBelongToTheirCreator() throws Exception {
        register("owner");
        var login = request("/api/auth/login", null, """
                {"email":"owner@example.org","password":"pass1234"}
                """);
        assertEquals(200, login.statusCode());
        String token = json.readTree(login.body()).get("token").asString();
        String other = register("other");
        String destination = "https://example.org/" + "a".repeat(300) + "?x=1&b=2#fragment";
        var response = request("/api/urls/shorten", token, """
                {"originalUrl":"%s"}
                """.formatted(destination));
        assertEquals(200, response.statusCode(), response.body());
        String code = json.readTree(response.body()).get("shortUrl").asString();
        assertTrue(code.matches("[a-zA-Z0-9]{8}"));

        for (String path : new String[]{"/s/", "/"}) {
            var redirect = request(path + code, null, null);
            assertEquals(302, redirect.statusCode());
            assertEquals(destination, redirect.headers().firstValue("location").orElseThrow());
        }
        String list = request("/api/urls/myUrls", token, null).body();
        assertEquals(2, json.readTree(list).get(0).get("clickCount").asInt());
        assertEquals("[]", request("/api/urls/myUrls", other, null).body());

        LocalDate today = LocalDate.now();
        String range = "?startDate=" + today + "T00:00:00&endDate=" + today + "T23:59:59.999999";
        String analytics = "/api/urls/analytics/";
        var totals = request(analytics + "totalClicks" + range, token, null);
        assertEquals(200, totals.statusCode(), totals.body());
        assertEquals(2, json.readTree(totals.body()).get(today.toString()).asInt());
        var stats = request(analytics + code + range, token, null);
        assertEquals(2, json.readTree(stats.body()).get(0).get("count").asInt());
        assertEquals(404, request(analytics + code + range, other, null).statusCode());
        assertEquals("{}", request(analytics + "totalClicks" + range, other, null).body());
    }

    @Test
    void invalidRequestsAreRejected() throws Exception {
        assertEquals(401, request("/api/urls/myUrls", null, null).statusCode());
        assertEquals(404, request("/s/missing", null, null).statusCode());
        assertEquals(400, request("/api/auth/register", null, "{}").statusCode());
        String token = register("tester");
        for (String url : new String[]{"", "javascript:alert(1)", "//example.org", "https://user@example.org"}) {
            assertEquals(400, request("/api/urls/shorten", token, """
                    {"originalUrl":"%s"}
                    """.formatted(url)).statusCode());
        }
        assertEquals("[]", request("/api/urls/myUrls", token, null).body());
    }
}
