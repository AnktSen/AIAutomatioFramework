package utilityMethod;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import firstPackage.ChatGPTTestCaseGenerator;

import java.io.*;

public class ToGenerateFeatureFile {

    public static void generateFeatureFile() throws IOException {
        PropertyParser prop = new PropertyParser();
        String userStory = prop.getProp("userStory");
        String prompt = prop.getProp("testcase") + userStory;

        ChatGPTTestCaseGenerator respones = new ChatGPTTestCaseGenerator();
        String featureTitle = "Login Functionality";
        String scenario = respones.getChatGPTResponse(prompt);

        int num = getAndIncrementFeatureCounter(); // persist and increment the counter
        String filePath = "features/Login" + num + ".feature";

        String featureContent = "Feature: " + featureTitle + "\n\n" + scenario;

        try {
            generateFeatureFile(filePath, featureContent);
            System.out.println("✅ .feature file created at: " + filePath);
        } catch (IOException e) {
            System.out.println("❌ Error generating .feature file: " + e.getMessage());
        }
    }

    public static void generateFeatureFile(String filePath, String content) throws IOException {
        File file = new File(filePath);
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        }
    }

    // This method reads, increments, and updates the counter
    private static int getAndIncrementFeatureCounter() throws IOException {
        File counterFile = new File("featureCounter.txt");

        int counter = 0;
        if (counterFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(counterFile))) {
                String line = reader.readLine();
                if (line != null) {
                    counter = Integer.parseInt(line.trim());
                }
            }
        }

        // Increment and save back
        try (FileWriter writer = new FileWriter(counterFile)) {
            writer.write(String.valueOf(counter + 1));
        }

        return counter;
    }
}
