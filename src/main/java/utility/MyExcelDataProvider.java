package utility;

import org.testng.annotations.DataProvider;

public class MyExcelDataProvider {
 
	NewExcelLibrary excel= new NewExcelLibrary("C:\\Eclipse Workspace\\ETender_Platform\\src\\test\\resources\\testData\\TestData.xlsx");
	@DataProvider(name="LoginData")
	public Object[][] getLoginData() {
		String sheetName = "LoginData";
		int rows= excel.getRowCount(sheetName);
		int col= excel.getColumnCount(sheetName);
		Object [][]data = new Object[rows-1][col];
		
		for (int i=2; i<rows;i++) {
			for (int j=0;j<col;j++) {
			data[i-2][j]= excel.getCellData(sheetName, j, i);	
			}
		}
		return data;
	}
	
	
	
	
}
