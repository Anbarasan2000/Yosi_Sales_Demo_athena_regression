package sample.org;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.github.javafaker.Faker;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.BoundingBox;

public class Patient_Creation {

	static String email = "";
	static String DashUserName = "900201qa@yopmail.com";
	static String Dashpassword = "YosiMay2025$";
	static String ApptDate_Time = "";
	static String providerName = "";
	static String patientName = "";

	static String DOB = "10/10/1990";

	public void Self_Scheduling_For_athena() throws Exception {
		File f = new File(
				"C:\\Users\\Anbarasan\\eclipse-workspace\\Sales_Demo_Athena_Regression\\Excel_Input_file\\Athena_SalesDemo.xlsx");
		FileInputStream file = new FileInputStream(f);
		XSSFWorkbook workbook = new XSSFWorkbook(file);
		XSSFSheet PatientCreation = workbook.getSheet("PatientCreation");
		XSSFSheet dash = workbook.getSheet("Dashboard");

		try {
			for (int i = 1; i <= 1; i++) {
				try (Playwright playwright = Playwright.create()) {
					Faker faker = new Faker();
					String firstName = faker.name().firstName();
					String lastName = faker.name().firstName();
					email = firstName.replaceAll(" ", "").replaceAll("[^a-zA-Z]", "").toLowerCase();
					System.out.println("Generated Random Name: " + firstName + " " + lastName);

					Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					int width = (int) screenSize.getWidth();
					int height = (int) screenSize.getHeight();

					// Create context with full screen viewport
					BrowserContext context = browser
							.newContext(new Browser.NewContextOptions().setViewportSize(width, height));

					Page page = context.newPage();

					page.navigate("https://demoschedule.yosicare.com/aa9a8132cb77feb425e42d8821b8d5ef");

					// Update Excel
					dash.getRow(1).createCell(4).setCellValue(firstName + " " + lastName);
					PatientCreation.getRow(1).createCell(1).setCellValue(firstName.toUpperCase());
					PatientCreation.getRow(1).createCell(2).setCellValue(lastName.toUpperCase());
					PatientCreation.getRow(1).createCell(3).setCellValue(email + "@yopmail.com");
					PatientCreation.getRow(1).createCell(4).setCellValue(DOB);
					dash.getRow(1).createCell(1).setCellValue(DashUserName);
					dash.getRow(1).createCell(2).setCellValue(Dashpassword);

					// Self Scheduling
					page.locator("input[optval='Primary Care']").click();
					page.locator(
							"div.questions_parent.active.last_of_child input[optval='I am looking for an In-Person appointment']")
							.click();
					page.locator("div.questions_parent.active.last_of_child input[optval='Blue Cross Blue Shield']")
							.click();
					page.locator("div.questions_parent.active.last_of_child input[optval='Annual Physical Exam']")
							.click();

//					page.locator("div.questions_parent.active.last_of_child input[optval^='1 - 5 years']").click();

					page.locator("xpath=//*[@id=\"ques_343167\"]/div/ul/li[1]/div/label/input[1]").click();

					// Select Time Slot
					Locator activeLeftBlock = page.locator("//div[@class='flex flex-col left_block active']");
					activeLeftBlock.waitFor();
					String attribute = activeLeftBlock.getAttribute("data-provider_id");
					String xpath = "(//*[@id='timeslot_" + attribute + "']//div[@class='flex flex-col slotgroup'])[1]";
					page.locator(xpath).click();

					// Fill Patient Info
					page.locator("div[class='col-md-6 col-12'] input[name='patient_first_name']").fill(firstName);
					page.locator("div[class='col-md-6 col-12'] input[name='patient_last_name']").fill(lastName);

					page.locator("//div[@class='col-md-6 col-12']//input[@id='patient_dob']").fill(DOB);

					Thread.sleep(500);
					page.locator("div[class='col-md-6 col-12'] input[name='patient_gender'][aria-labelledby='Female']")
							.click();
					page.locator("div[class='col-md-6 col-12'] input#patient_mobile_phone").fill("9147528040");
					page.locator("div[class='col-md-6 col-12'] input#patient_email").fill(email + "@yopmail.com");
					page.locator("//input[@id='consenttotext']//following-sibling::label").click();
					page.locator("//input[@id='consenttocall']//following-sibling::label").click();
					page.locator("//input[@data-option='N']//following-sibling::label").click();

					page.locator("xpath=//button[@type='button'][contains(.,'Continue')]").click();

					// Skip Payment
					page.locator("div.payment_skip span").click();

					// Consent Signature
					Locator concent = page.locator(
							"//p[contains(.,'Yes, I have read and understood the')]//parent::span//parent::div//label");
					concent.scrollIntoViewIfNeeded();
					page.waitForTimeout(2000);
					concent.click();

					Locator canvas = page.locator("//canvas[@id='ctlSignature']");
					canvas.waitFor();

					page.evaluate("window.scrollTo(0, document.body.scrollHeight)");
					page.waitForTimeout(2000);
					BoundingBox box = canvas.boundingBox();
					if (box != null) {
						double startX = box.x + box.width / 4;
						double startY = box.y + box.height / 2;
						page.mouse().move(startX, startY);
						page.mouse().down();

						for (int i1 = 0; i1 < 60; i1++) {
							double x = startX + i1;
							double y = startY + Math.sin(i1 * 0.2) * 10;
							page.mouse().move(x, y);
							Thread.sleep(5);
						}
						page.mouse().up();
					}

					Thread.sleep(2000);
					page.locator("xpath=//button[contains(.,'Schedule Appointment')]").click();

					// Custom Provider Logic
					handleProviderLogic(page, dash, i);

					// Start Registration Link
					String linkText = "Start Registration";
					String xpaths = "(//a[contains(.,'" + linkText + "')])[1]";
					Locator link = page.locator(xpaths);

					if (link.count() > 0 && link.isVisible()) {
						String regLink = link.getAttribute("data-url");
						if (regLink != null && !regLink.isEmpty()) {
							System.out.println("Start Registration Link Found: " + regLink);

							String dateText = page.textContent("div.Heading-module_heading span.d-flex");
							ApptDate_Time = dateText.trim();
							PatientCreation.getRow(1).createCell(5).setCellValue(ApptDate_Time);
							System.out.println("Extracted Date: " + ApptDate_Time);
						} else {
							throw new RuntimeException("The 'data-url' attribute is missing for link: " + linkText);
						}
					} else {
						throw new RuntimeException("Link with text '" + linkText + "' not found on the page.");
					}
				} catch (Exception e) {
					System.out.println("Error during scheduling: " + e.getMessage());
					e.printStackTrace();
					throw new Exception("Error message", e);
				}
			}
		} catch (Exception e) {
			FileOutputStream outFile = new FileOutputStream(f);
			throw new Exception("Error message", e);
		} finally {
			FileOutputStream outFile = new FileOutputStream(f);
			workbook.write(outFile);
			outFile.close();
			workbook.close();
			file.close();
		}

	}

	public static void handleProviderLogic(Page page, XSSFSheet dash, int i) throws Exception {
		Locator providerLocator = page
				.locator("(//div[@class='col-md-6 col-12']//div[@class='flex flex-col gap-2']/span)[1]");
		providerLocator.waitFor();

		patientName = page.locator("(//div[@class='flex flex-col mb-3 gap-2']/span)").textContent();
		patientName.trim();
		dash.getRow(1).createCell(4).setCellValue(patientName);

		String provName = providerLocator.textContent().trim();
		providerName = "";
		switch (provName) {
		case "Dr. John Carter, DO":
			providerName = "John Carter";
			break;
		case "Dr. Olivia Chen, MD":
			providerName = "Dr.Olivia Chen";
			break;
		case "Dr. Gregory House, MD, PhD":
			providerName = "Gregory House";
			break;
		case "Dr. Doogie Howser, MD":
			providerName = "Dorian Howser";
			break;
		case "Dr. Rajiv Malhotra, PA-C":
			providerName = "Dr.Rajiv Malhotra";
			break;
		case "Dr. Isobel Stevens, NP-C":
			providerName = "Isobel Stephenson";
			break;
		case "Dr. Gustova Lopez, MD":
			providerName = "John Carter";
			break;
		case "Dr. Killian Drain":
			providerName = "John Carter";
			break;
		case "Dr. Adriel Tandy":
			providerName = "Dr.David Carter";
			break;
		case "Dr. Adriana Castillo, MD, WCC":
			providerName = "DR.Emily Davis";
			break;

		default:
			providerName = null;
			break;
		}
		if (providerName != null) {
			dash.getRow(1).createCell(6).setCellValue(provName);
			dash.getRow(1).createCell(5).setCellValue(providerName);
		} else {
			System.out.println("Unknown provider name, no staff assigned.");
			throw new Exception("Unknown provider name, no staff assigned.");
		}
	}
}
