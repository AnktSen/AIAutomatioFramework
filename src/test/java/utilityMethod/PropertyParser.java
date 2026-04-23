package utilityMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class PropertyParser {

	private Properties prop;
	public PropertyParser() throws IOException {
	prop = new Properties();
	FileInputStream fr = new FileInputStream("F:\\Automation_01\\AIAutomatioFramework\\src\\test\\resources\\TestCases\\data.properties");
	prop.load(fr);
	}
	
	public String getProp(String key) {
		return prop.getProperty(key);
	}
}
