package com.quiz.service;

import com.quiz.model.Question;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String API_KEY;

    public List<Question> generateQuestions(String topic , int count) {

        RestTemplate restTemplate = new RestTemplate();

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;

        String prompt = "Generate" +count+ " MCQ questions in STRICT JSON format:\n" +
                "[{\"question\":\"\",\"options\":[\"A\",\"B\",\"C\",\"D\"],\"answer\":\"\"}]\n" +
                "Topic: " + topic;

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            List candidates = (List) response.getBody().get("candidates");
            Map content = (Map) ((Map)candidates.get(0)).get("content");
            List parts = (List) content.get("parts");

            String text = (String) ((Map)parts.get(0)).get("text");

            text = text.replace("```json", "")
                    .replace("```", "")
                    .trim();

            ObjectMapper mapper = new ObjectMapper();

            return mapper.readValue(text, new TypeReference<List<Question>>() {});

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

    }

}

