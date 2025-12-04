package app.services;

import app.dto.ShopDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;

public class ShopService {

    private static final String BASE_URL = "https://shopapi.cphbusinessapps.dk/shops";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ShopService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<ShopDTO> getAllShops() {
        String url = BASE_URL;
        String json = sendGet(url);
        ShopsResponse response = parseShopsResponse(json);
        return (response != null && response.getShops() != null)
                ? response.getShops()
                : Collections.emptyList();
    }

    public List<ShopDTO> getShopsByCategory(String category) {
        String url = BASE_URL + "/category/" + category.toLowerCase();
        String json = sendGet(url);
        ShopsResponse response = parseShopsResponse(json);
        return (response != null && response.getShops() != null)
                ? response.getShops()
                : Collections.emptyList();
    }

    private String sendGet(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return response.body();
            } else {
                throw new RuntimeException("Shop API returned status " + status);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to contact shop API", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Shop API request interrupted", e);
        }
    }

    private ShopsResponse parseShopsResponse(String json) {
        try {
            return objectMapper.readValue(json, ShopsResponse.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse shop API response", e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class ShopsResponse {

        @JsonProperty("shops")
        private List<ShopDTO> shops;

        public List<ShopDTO> getShops() {
            return shops;
        }

        public void setShops(List<ShopDTO> shops) {
            this.shops = shops;
        }
    }
}
