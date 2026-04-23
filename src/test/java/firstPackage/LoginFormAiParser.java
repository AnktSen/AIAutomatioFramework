package firstPackage;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class LoginFormAiParser {

    private static final OpenAiChatModel groq = OpenAiChatModel.builder()
            .apiKey("Your Api Key")
            .baseUrl("https://api.groq.com/openai/v1")
            .modelName("llama-3.3-70b-versatile")
            .timeout(Duration.ofSeconds(90))
            .build();

    public static void main(String[] args) {
        // --- HEADLESS CONFIGURATION ---
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new"); // Runs Chrome in the background
        options.addArguments("--disable-gpu");    // Recommended for headless stability
        options.addArguments("--window-size=1920,1080"); // Set size since window isn't visible
        
        WebDriver driver = new ChromeDriver(options);
        
        try {
            System.out.println("Launching Headless Browser... (No window will appear)");
            driver.get("http://eaapp.somee.com/Employee/Create");
            
            // Wait for the page to load fully
            Thread.sleep(3000); 

            WebElement body = driver.findElement(By.tagName("body"));
            String rawHtml = body.getAttribute("outerHTML");
            
            // 1. Extract and Clean elements
            List<String> elementChunks = getCleanedElementList(rawHtml);
            System.out.println("Detected " + elementChunks.size() + " interactive elements.");

            // 2. Batch Processing (10 elements at a time)
            int batchSize = 10; 
            for (int i = 0; i < elementChunks.size(); i += batchSize) {
                int end = Math.min(i + batchSize, elementChunks.size());
                List<String> batch = elementChunks.subList(i, end);
                
                String batchHtml = String.join("\n", batch);
                String jsonResponse = getLocatorsFromAi(batchHtml);
                
                System.out.println("\n--- Batch " + ((i / batchSize) + 1) + " ---");
                System.out.println(jsonResponse);
            }

        } catch (Exception e) {
            System.err.println("Execution Error: " + e.getMessage());
        } finally {
            System.out.println("Closing Headless Browser.");
            driver.quit();
        }
    }

    public static String getLocatorsFromAi(String htmlSnippet) {
        String prompt = """
            You are a Selenium Automation Expert. 
            Analyze this HTML snippet and provide robust XPaths for every element.
            
            HTML CONTENT:
            %s          
            
            INSTRUCTIONS:
            1. Return ONLY a valid JSON array of objects.
            2. For EVERY element, include: "label", "xpath", and "tag".
            3. Use unique IDs, names, or aria-labels for the XPaths.
            """.formatted(htmlSnippet);

        return groq.generate(prompt);
    }

    private static List<String> getCleanedElementList(String html) {
        List<String> cleanedList = new ArrayList<>();
        Document doc = Jsoup.parse(html);
        
        // Clean non-functional data
        doc.select("script, style, svg, path, noscript, link, meta, head, iframe").remove();
        
        // Identify interactive elements
        Elements interactive = doc.select("input, button, a, select, [role=button], [type=submit]");
        
        for (Element el : interactive) {
            Element smallEl = new Element(el.tagName());
            String[] attrs = {"id", "name", "class", "placeholder", "aria-label", "type", "value"};
            for (String attr : attrs) {
                if (el.hasAttr(attr)) smallEl.attr(attr, el.attr(attr));
            }
            
            String text = el.text().trim();
            if (!text.isEmpty()) {
                smallEl.text(text.length() > 30 ? text.substring(0, 30) : text);
            }
            
            if (smallEl.attributes().size() > 0 || !text.isEmpty()) {
                cleanedList.add(smallEl.outerHtml());
            }
        }
        return cleanedList;
    }
}