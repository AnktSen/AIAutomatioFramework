package firstPackage;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


public class XpathFinderWithAI {

    private static final OpenAiChatModel groq = OpenAiChatModel.builder()
            .apiKey("Your_API_Key")
            .baseUrl("https://api.groq.com/openai/v1")
            .modelName("llama-3.3-70b-versatile")
            .timeout(java.time.Duration.ofSeconds(60)) // Increased timeout for complex pages
            .build();

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        try {
            driver.get("http://eaapp.somee.com/Employee/Create");

            // Define WHAT you want to find as a list of strings
            List<String> elementsToFind = Arrays.asList(
                "Username or Email input",
                "Password input",
                "Login submit button",
                "New User registration link",
                "Forgot Password link" // Added a new one dynamically
            );

            // 1. Capture a broad context (The whole body or a main container)
            WebElement container = driver.findElement(By.tagName("body"));
            String rawHtml = container.getAttribute("outerHTML");

            // 2. Optimization: Clean and Prune the HTML
            // AI models have token limits. Sending a whole page's raw HTML is wasteful.
            String optimizedHtml = cleanAndMinimizeHtml(rawHtml);

            // 3. Generate Locators using AI
            String jsonResponse = getLocatorsFromAi(optimizedHtml, elementsToFind);

            // 4. Output the result
            System.out.println("AI-Generated Locators (JSON Format):");
            System.out.println(jsonResponse);

        } catch (Exception e) {
            System.err.println("Execution Error: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
    public static String getLocatorsFromAi(String html, List<String> requirements) {
        // Create a comma-separated list for the JSON keys
        String keys = requirements.stream()
                .map(s -> "'" + s.replaceAll("\\s+", "_").toLowerCase() + "'")
                .collect(Collectors.joining(", "));

        String prompt = """
            You are a Test Automation Expert. Analyze the provided HTML and generate robust XPaths.
            
            HTML CONTENT:
            %s
            
            ELEMENTS TO FIND:
            %s
            
            INSTRUCTIONS:
            1. Return ONLY a valid JSON object.
            2. Use these exact keys: [%s]
            3. XPaths must be relative, unique, and prefer ID, Name, or Placeholder attributes.
            4. If an element is not found, set its value to "NOT_FOUND".
            """.formatted(html, String.join("\n- ", requirements), keys);
        return groq.generate(prompt);
    }
    private static String cleanAndMinimizeHtml(String html) {
        Document doc = Jsoup.parse(html);
        // Remove noise that doesn't help with XPaths
        doc.select("script, style, svg, path, noscript, header, footer").remove();
        
        // Keep only relevant attributes for XPaths
        for (Element el : doc.getAllElements()) {
            el.attributes().asList().stream()
                .filter(attr -> !Arrays.asList("id", "name", "class", "type", "placeholder", "value", "href", "title").contains(attr.getKey().toLowerCase()))
                .forEach(attr -> el.removeAttr(attr.getKey()));
        }
        
        return doc.body().html().replaceAll("\\s+", " ");
    }
}