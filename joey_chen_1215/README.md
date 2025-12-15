# G18 Intelligent Search Engine (G18 智能搜尋引擎)

An advanced web search engine built with Spring Boot, featuring intelligent content scoring, custom data structure implementation (Max Heap), and AI-powered summarization. Designed for the Data Structures final project.

## 🚀 Features (核心功能)

*   **Intelligent Search**: Retrieves results using real-world data (via SerpApi/Google).
*   **Custom Scoring Algorithm**: Ranks results based on a hybrid score of:
    *   **Relevance**: TF-IDF, Title Match, Keyword Frequency, and Position.
    *   **Quality**: Content depth, source credibility (Gov/Edu/News boost), and timeliness.
    *   **Penalties**: Filters out low-quality or AI-generated junk content.
*   **AI Summarization**: Integrates Google Gemini Pro to generate a concise summary of the top search results.
*   **Detailed Metrics**: Displays breakdown of Relevance vs. Quality scores for every result.
*   **Visual Analytics**: Interactive Score Distribution Chart.
*   **Export Data**: Download search results as CSV or JSON.
*   **Custom Data Structure**: Implements a **Max Heap (Tree)** for efficient O(n log n) sorting of search results by score.

## 🛠 Technology Stack (技術棧)

*   **Backend**: Java 17, Spring Boot 3.2.0
*   **Frontend**: HTML5, Vanilla JavaScript, CSS3 (Glassmorphism Design)
*   **Data Processing**: Jsoup (HTML Parsing), Jackson (JSON)
*   **AI Integration**: Google Gemini API
*   **Search Provider**: SerpApi (Google Search Engine Results API)
*   **Charts**: Chart.js

## ⚙️ Setup & Installation (安裝與執行)

### Prerequisites
*   Java JDK 17+
*   Maven 3.6+

### Steps
1.  **Clone the repository**:
    ```bash
    git clone <repository-url>
    cd antigravity
    ```

2.  **Configuration (API setup)**:

    This project leverages **SerpApi** for real-time search data. You must obtain an API key for the application to function.

    *   **Obtain API Key**:
        1.  Go to **[SerpApi](https://serpapi.com/)** and sign up for a free account.
        2.  Navigate to your dashboard to copy your private **API Key**.

    *   **Configure Application**:
        1.  Open `src/main/resources/application.properties`.
        2.  Locate `g9.search.serpapi-key`.
        3.  Replace the placeholder (or existing key) with your own key:
            ```properties
            g9.search.serpapi-key=YOUR_SERPAPI_KEY_HERE
            ```
    *   (Optional) If you have a Google Gemini API Key for summaries, configure it in `GeminiClient.java` (currently hardcoded).

3.  **Build and Run**:
    ```bash
    mvn spring-boot:run
    ```

4.  **Access the Application**:
    Open your browser and navigate to:
    `http://localhost:8082`

## 📂 Project Structure (專案結構)

```
src/main/java/com/g9/search
├── client/          # API Clients (GoogleSearchClient, GeminiClient)
├── controller/      # REST Controllers (SearchController)
├── model/           # Data Models (SearchResult, Tree/Heap)
├── service/         # Business Logic (SearchService, Facade)
└── util/            # Utilities (ScoreCalculator, HTMLHandler)
```

## 🧠 Key Algorithms & Data Structures

### 1. Custom Sorting (Max Heap)
Located in `src/main/java/com/g9/search/model/Tree.java`.
Instead of using Java's built-in `Collections.sort`, we implemented a **Max Heap** to sort search results.
*   **Insertion**: O(log n)
*   **Extraction/Sorting**: O(n log n)
*   This satisfies the course requirement for implementing custom tree-based data structures.

### 2. Scoring System
Located in `src/main/java/com/g9/search/util/ScoreCalculator.java`.
*   **Relevance (60%)**: Analyzes keyword density and placement.
*   **Quality (40%)**: Evaluates domain authority (.gov, .edu), content length, and publication date.

## 📝 License

This project is created for educational purposes.
