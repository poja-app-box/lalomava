package api.lalo.mava.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.OPTIONS;
import static org.springframework.http.HttpStatus.OK;

import api.lalo.mava.conf.FacadeIT;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;

class SecurityIT extends FacadeIT {
  @LocalServerPort
  protected int port;

  @SneakyThrows
  @Test
  void ping_with_cors() {
    var unauthenticatedClient = HttpClient.newHttpClient();
    var basePath = "http://localhost:" + port;

    var response =
      unauthenticatedClient.send(
        HttpRequest.newBuilder()
          .uri(URI.create(basePath + "/ping"))
          // cors
          .header("Access-Control-Request-Method", "GET")
          .header("Origin", "http://localhost:3000")
          .build(),
        HttpResponse.BodyHandlers.ofString());
    assertEquals(OK.value(), response.statusCode());
    assertEquals("pong", response.body());
    // cors
    var headers = response.headers();
    var origins = headers.allValues("Access-Control-Allow-Origin");
    assertEquals(1, origins.size());
    assertEquals("*", origins.getFirst());
  }

  @Test
  void options_has_cors_headers() throws IOException, InterruptedException {
    test_cors(GET, "/token");
  }

  void test_cors(HttpMethod method, String path) throws IOException, InterruptedException {
    var unauthenticatedClient = HttpClient.newHttpClient();
    var basePath = "http://localhost:" + port;

    var response =
      unauthenticatedClient.send(
        HttpRequest.newBuilder()
          .uri(URI.create(basePath + path))
          .method(OPTIONS.name(), HttpRequest.BodyPublishers.noBody())
          .header("Access-Control-Request-Headers", "authorization")
          .header("Access-Control-Request-Method", method.name())
          .header("Origin", "http://localhost:3000")
          .build(),
        HttpResponse.BodyHandlers.ofString());

    var headers = response.headers();
    var origins = headers.allValues("Access-Control-Allow-Origin");
    assertEquals(1, origins.size());
    assertEquals("*", origins.getFirst());
    var headersList = headers.allValues("Access-Control-Allow-Headers");
    assertEquals(1, headersList.size());
    assertEquals("authorization", headersList.getFirst());
  }
}

