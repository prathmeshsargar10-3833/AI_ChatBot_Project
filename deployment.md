# Deployment Guide

## 1. Build and Run Locally with Docker
Since we updated the port to **8081**, use the following command to build and run the container:

```bash
docker-compose up --build
```

Access the application at: [http://localhost:8081](http://localhost:8081)

## 2. Deploy to Render (Free Tier)
Render is a cloud platform that offers a free tier for hosting Docker applications.

### Prerequisites
- Push your code to a **GitHub repository**.

### Steps
1.  **Sign up/Login** to [Render](https://render.com/).
2.  Click **"New +"** -> **"Web Service"**.
3.  Connect your **GitHub repository**.
4.  **Configure the Service**:
    - **Name**: `java-sentiment-ai` (or any name)
    - **Region**: Choose the one closest to you.
    - **Runtime**: **Docker**
    - **Instance Type**: **Free**
5.  **Environment Variables**:
    - Scroll down to "Environment Variables" and add:
        - Key: `GEMINI_API_KEY`
        - Value: `Your_Actual_Gemini_API_Key`
        - Key: `PORT`
        - Value: `8081` (Render usually detects this, but good to be safe)
6.  Click **"Create Web Service"**.

Render will build your Docker image and deploy it. It may take a few minutes. Once done, you will get a public URL (e.g., `https://java-sentiment-ai.onrender.com`).
