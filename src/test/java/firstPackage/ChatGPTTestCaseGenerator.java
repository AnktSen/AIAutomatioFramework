package firstPackage;

import java.io.IOException;

import org.json.JSONArray;
import org.json.JSONObject;

import JiraReader.JiraIssueReader;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import utilityMethod.JavaClassFileGenerator;
import utilityMethod.PropertyParser;
import utilityMethod.ToGenerateFeatureFile;

public class ChatGPTTestCaseGenerator {

	public static void main(String[] args) throws IOException {

		PropertyParser prop = new PropertyParser();
		JiraIssueReader jira = new JiraIssueReader(prop.getProp("issueKey"));   // Add
		jira.printingJira();
		JavaClassFileGenerator jcf = new JavaClassFileGenerator();
		String userStory = "As a user, I want to be able to Login a page";
		String prompt = jira.getJiraIssueDescription() + prop.getProp("testCase"); // Add

		ToGenerateFeatureFile ff = new ToGenerateFeatureFile();
		ff.generateFeatureFile();
		String response = getChatGPTResponse(prompt);
		System.out.println(response);

		String promp2 = "Give me the complete java code to create different BDD methods for these generated test cases :\n\n"
				+ response;
		String methodResponse = getChatGPTResponse(promp2);
		System.out.println(methodResponse);
		jcf.generateJavaClassFile(methodResponse);
	}

	public static String getChatGPTResponse(String promptText) throws IOException {
		OkHttpClient client = new OkHttpClient();
		PropertyParser prop = new PropertyParser();

		// Build JSON body
		JSONObject message = new JSONObject();
		message.put("role", "user");
		message.put("content", promptText);

		JSONArray messages = new JSONArray();
		messages.put(message);

		JSONObject jsonBody = new JSONObject();
		jsonBody.put("model", "llama-3.1-8b-instant"); // You can also use "gpt-3.5-turbo"
		jsonBody.put("messages", messages);
		jsonBody.put("temperature", 0);

		RequestBody body = RequestBody.create(
				jsonBody.toString(), MediaType.get("application/json; charset=utf-8"));

		Request request = new Request.Builder()
				.url(prop.getProp("apiEndPoint"))
				.header("Authorization", "Bearer " + prop.getProp("apiKey"))
				.post(body)
				.build();

		// Execute request
		try (Response response = client.newCall(request).execute()) {
			String responseBody = response.body().string();
			System.out.println("RAW Response Body:\n" + responseBody);
			if (!response.isSuccessful()) {
				throw new IOException("Unexpected code " + response);
			}

			JSONObject jsonResponse = new JSONObject(responseBody);
			JSONArray choices = jsonResponse.getJSONArray("choices");

			return choices.getJSONObject(0).getJSONObject("message").getString("content");
		}
	}
}
