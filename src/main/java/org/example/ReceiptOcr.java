package org.example;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class ReceiptOcr {
    private static final String OLLAMA_URL = "http://localhost:11434/api/chat";
    private static final String MODEL = "qwen3-vl:8b";

    public Transaction extractReceipt(int id,Path imagePath) throws IOException, InterruptedException {
        byte[] imageBytes = Files.readAllBytes(imagePath);
        String base64 = Base64.getEncoder().encodeToString(imageBytes);

        System.out.println(base64.length());

        String body = """
        {
          "model": "%s",
          "stream": false,
          "think": false,
          "messages": [
            {
              "role": "user",
              "content": "レシートの店舗名、日付、税込合計金額を読み取ってください。読めない項目はnullにしてください。",
              "images": ["%s"]
            }
          ],
          "format": {
            "type": "object",
            "properties": {
              "store": {"type": ["string", "null"]},
              "date": {"type": ["string", "null"], "description": "YYYY-MM-DD"},
              "total": {"type": ["integer", "null"], "description": "税込合計金額（円）"}
            },
            "required": ["store", "date", "total"]
          }
        }
        """.formatted(MODEL, base64);

        HttpRequest request = HttpRequest.newBuilder(URI.create(OLLAMA_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());


        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());
        String answer = root.path("message").path("content").asText();

        JsonNode receipt = mapper.readTree(answer);
        String store = receipt.path("store").asText(null);
        String date = receipt.path("date").asText(null);
        StringBuilder dateSb = new StringBuilder(date);
        if(date != null)
        {
            for(int i = 0;i < dateSb.length();++i)
            {
                if(dateSb.charAt(i) == '/' || dateSb.charAt(i) == '.' ||
                        dateSb.charAt(i) == '年' ||  dateSb.charAt(i) == '月' ||  dateSb.charAt(i) == '日')
                {
                    dateSb.setCharAt(i,'-');
                }
            }
        }

        JsonNode totalNode = receipt.path("total");
        Integer total = totalNode.isIntegralNumber() && totalNode.canConvertToInt()
                ? totalNode.asInt() : null;

        String result = "店舗名：" + store + "\n"
                + "日付：" + dateSb + "\n"
                + "合計金額：" + total + "\n";

        Transaction transaction = new Transaction(id,true,total,store,dateSb.toString());
        return transaction;
    }

}
