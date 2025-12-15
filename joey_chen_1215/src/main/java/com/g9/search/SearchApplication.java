package com.g9.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SearchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SearchApplication.class, args);
	}

	@org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
	public void openBrowserAfterStartup() {
		try {
			String url = "http://localhost:8082";
			System.out.println("🚀 Search Application is ready! Launching browser: " + url);
			if (java.awt.Desktop.isDesktopSupported()
					&& java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
				java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
			} else {
				// Fallback for Windows if Desktop is not supported (e.g. some strange
				// environments)
				Runtime.getRuntime().exec("rundll32 url.dll,FileProtocolHandler " + url);
			}
		} catch (Exception e) {
			System.err.println("❌ Failed to launch browser automatically: " + e.getMessage());
			e.printStackTrace();
		}
	}

}
