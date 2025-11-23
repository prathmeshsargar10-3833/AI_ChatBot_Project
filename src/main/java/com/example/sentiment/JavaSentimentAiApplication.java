package com.example.sentiment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JavaSentimentAiApplication {

	public static void main(String[] args) {
		loadEnv();
		SpringApplication.run(JavaSentimentAiApplication.class, args);
	}

	private static void loadEnv() {
		try {
			java.nio.file.Path envPath = java.nio.file.Paths.get(".env");
			if (java.nio.file.Files.exists(envPath)) {
				java.util.List<String> lines = java.nio.file.Files.readAllLines(envPath);
				for (String line : lines) {
					if (line.trim().isEmpty() || line.startsWith("#"))
						continue;
					String[] parts = line.split("=", 2);
					if (parts.length == 2) {
						System.setProperty(parts[0].trim(), parts[1].trim());
					}
				}
			}
		} catch (java.io.IOException e) {
			System.err.println("Failed to load .env file: " + e.getMessage());
		}
	}

}
