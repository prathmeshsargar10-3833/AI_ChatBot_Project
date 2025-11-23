# Java AI Chatbot

A secure, Dockerized AI Chatbot using Spring Boot and Google Gemini API.

## Features
- **AI Chat**: Powered by Google Gemini Pro (Free Tier).
- **Authentication**: Secure Login and Registration using Spring Security.
- **Database**: H2 Embedded Database (no setup required).
- **Dockerized**: Ready to deploy with `docker-compose`.

## Prerequisites
1.  **Java 17+** & **Maven** (for local run).
2.  **Docker** (optional, for container run).
3.  **Google Gemini API Key** (Required).

## How to Get a Free API Key
1.  Go to [Google AI Studio](https://aistudio.google.com/).
2.  Click **"Get API key"**.
3.  Copy the key.

## How to Run

### Option 1: Local Maven
    ```
    *Or edit `docker-compose.yml` to set the key directly (not recommended for sharing).*

## Project Structure
- **`AuthController.java`**: Handles Login/Register.
- **`ChatService.java`**: Connects to Gemini API.
- **`SecurityConfig.java`**: Configures security rules.
- **`templates/`**: HTML files for Login, Register, and Chat.
