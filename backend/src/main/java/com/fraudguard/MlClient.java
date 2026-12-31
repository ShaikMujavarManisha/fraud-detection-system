package com.fraudguard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.*;

/** Calls the Python ML service. If it is not configured or is down, detection falls back to rules only. */
@Component
public class MlClient {
  @Value("${ml.service.url:}") String url;
  public record Prediction(int score, boolean anomaly, String model) {}

  @SuppressWarnings("unchecked")
  public Optional<Prediction> predict(Map<String, Object> features) {
    if (url == null || url.isBlank()) return Optional.empty();
    try {
      SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
      f.setConnectTimeout(2000); f.setReadTimeout(3000);
      Map<String, Object> r = RestClient.builder().requestFactory(f).build().post().uri(url + "/predict").body(features).retrieve().body(Map.class);
      return Optional.of(new Prediction(((Number) r.get("score")).intValue(), Boolean.TRUE.equals(r.get("anomaly")), String.valueOf(r.get("model"))));
    } catch (Exception e) {
      System.err.println("ML service unavailable, using rules only: " + e.getMessage());
      return Optional.empty();
    }
  }
}
