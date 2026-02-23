package utility;

import org.testng.annotations.DataProvider;

public class DataProviderForUser {
	 @DataProvider(name = "loginUsers")
	    public Object[][] getLoginData() {
	        return new Object[][]{
	            {"user1@example.com", "Password123"},
	            {"user2@example.com", "Password456"},
	            {"admin@example.com", "AdminPass"},
	            {"testuser@example.com", "Test@1234"}
	        };
	    }
	}

