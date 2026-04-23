package JiraReader;

import java.io.IOException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.Credentials;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class JiraIssueReader {
    private static final String JIRA_BASE_URL = "https://ankitsen1506.atlassian.net"; 
    private static final String JIRA_USERNAME = "ankitsen1506@gmail.com"; 
    private static final String JIRA_API_TOKEN = "Your API Key"; 
    private static final OkHttpClient client = new OkHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static String issueKey;
    
    
    public JiraIssueReader(String issueKey) {
		super();
		this.issueKey = issueKey;
	}
    
    public static void printingJira() {
    	try {
            String description = getJiraIssueDescription();
            if (description != null) {
//                System.out.println("--- Description for issue " + issueKey + " ---\n");
                System.out.println(description);
            } else {
                System.out.println("Could not retrieve description for issue " + issueKey + ".");
            }
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
	public static void main(String[] args) {
//        String issueKey = "SCRUM-1";

        try {
            String description = getJiraIssueDescription();
            if (description != null) {
//                System.out.println("--- Description for issue " + issueKey + " ---\n");
                System.out.println(description);
            } else {
                System.out.println("Could not retrieve description for issue " + issueKey + ".");
            }
        } catch (IOException e) {
            System.err.println("An I/O error occurred: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public static String getJiraIssueDescription() throws IOException {
        String apiUrl = JIRA_BASE_URL + "/rest/api/3/issue/" + issueKey;
        String credential = Credentials.basic(JIRA_USERNAME, JIRA_API_TOKEN);

        Request request = new Request.Builder()
                .url(apiUrl)
                .header("Authorization", credential)
                .header("Accept", "application/json") 
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Failed to fetch issue. HTTP Status Code: " + response.code());
                System.err.println("Response Body (Error): " + (response.body() != null ? response.body().string() : "No body"));
                return null;
            }
            String responseBody = response.body().string();
            JsonNode rootNode = objectMapper.readTree(responseBody);
            JsonNode descriptionNode = rootNode.path("fields").path("description");

            if (descriptionNode.isTextual()) {
                return descriptionNode.asText();
            } else if (descriptionNode.isObject() && descriptionNode.has("type") && descriptionNode.get("type").asText().equals("doc")) 
            {
                StringBuilder plainTextDescription = new StringBuilder();
                if (descriptionNode.has("content") && descriptionNode.get("content").isArray()) {
                    for (JsonNode block : descriptionNode.get("content")) {
                        if (block.has("type") && block.get("type").asText().equals("paragraph")) {
                            if (block.has("content") && block.get("content").isArray()) {
                                for (JsonNode inlineContent : block.get("content")) {
                                    if (inlineContent.has("type") && inlineContent.get("type").asText().equals("text")) {
                                        plainTextDescription.append(inlineContent.path("text").asText());
                                    }
                                }
                            }
                            plainTextDescription.append("\n");
                        }
                    }
                }
                return plainTextDescription.toString().trim();
            } else if (descriptionNode.isMissingNode()) {
                System.out.println("Description field is missing for issue " + issueKey);
                return null;
            } else {
                System.out.println("Description field found but in an unexpected format for issue " + issueKey + ": " + descriptionNode.toString());
                return descriptionNode.toString();
            }
        }
    }
}
