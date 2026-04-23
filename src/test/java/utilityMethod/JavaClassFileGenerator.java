package utilityMethod;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class JavaClassFileGenerator {

	    public static void generateJavaClassFile(String classContent) throws IOException {
	       
	    	String className = "LoginTest";
	        String directoryPath = "F:\\Automation_01\\AIAutomatioFramework\\src\\test\\java\\firstPackage\\";
	        File directory = new File(directoryPath);
	        if (!directory.exists()) {
	            directory.mkdirs(); // Create directory if it doesn't exist
	        }
	        
	        String filePath = directoryPath + className + ".java";
	        try (FileWriter writer = new FileWriter(filePath)) {
	            writer.write(classContent);
	        }
	        System.out.println("✅ Java class file generated at: " + filePath);
	    }
}

