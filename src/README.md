🌙 Lumi – JavaFX AI Chat Assistant

A modern, lightweight AI chatbot built using Java, JavaFX, and a custom NLP + math engine + knowledge base.
Lumi can understand natural language, answer general questions, perform math calculations, track analytics, and store full chat history.

🚀 Features
🧠 1. Smart Intent Detection

Lumi can understand:

greetings (hi, hello)

goodbyes (bye, see you)

casual conversation (how are you)

math expressions (1+1, (5+2)*3^2)

questions (what, why, how)

information requests (explain, describe)

commands (open, show, delete)

help requests (help, assist)

📚 2. Built-In Mini Knowledge Base

Lumi answers factual questions like:

“capital of India”

“biggest planet”

“who are you”

“what is AI”

“prime minister of India”, etc.

You can expand the KnowledgeBase anytime.

➕ 3. Advanced Math Engine

Supports:

/ % ^

parentheses

nested expressions

unary minus (-5, 3*-2)

right-associative exponentiation

Example:

(5 + 2) * -3^2 / 6

🗂 4. Chat History System

✔ Every chat is saved as a .txt file
✔ Previous chats can be loaded anytime
✔ Search history
✔ Delete individual chats
✔ Clear all chats

📈 5. Analytics Tracking

Tracks:

intent counts

sentiment (positive, negative, neutral)

Data is stored in analytics.txt.

🎨 6. Modern JavaFX UI

Neon theme

Smooth typing animation

Scrollable chat area

Sidebar with chat list

Timestamps

Auto-scrolling

Responsive layout

🏗 Project Structure
src/
│
├─ AnalyticsEngine.java
├─ ChatbotProcessor.java
├─ Conversation.java
├─ ConversationManager.java
├─ DataStorage.java
├─ MathUtility.java
├─ Message.java
├─ MLModelProcessor.java
├─ NeonChatbotApp.java
├─ NeonChatbotUI.java
├─ ResponseGenerator.java
├─ VoiceInputHandler.java
└─ KnowledgeBase.java   ← NEW

🖥 Requirements

Java JDK 17 or later

JavaFX SDK 25+

A folder structure like:

guvi/
│─ src/
│─ lib/
   └─ javafx-sdk-25.0.1/
       └─ lib/

🔧 How to Compile

Open CMD inside your project folder:

cd "C:\Users\Lenovo\Desktop\guvi"


Then compile:

javac --module-path "C:\Users\Lenovo\Desktop\guvi\lib\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib" --add-modules javafx.controls,javafx.fxml -d out src/*.java

▶️ How to Run
java --module-path "C:\Users\Lenovo\Desktop\guvi\lib\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib" --add-modules javafx.controls,javafx.fxml -cp out NeonChatbotApp

📦 Data Storage

Lumi stores data in:

data/chat_history/
conversations.dat
analytics.txt


History and analytics persist across sessions.

🧩 Customization

You can upgrade Lumi easily by modifying:

KnowledgeBase.java → add more question-answer pairs

ResponseGenerator.java → change personality

MLModelProcessor.java → improve intent detection

MathUtility.java → extend math support

🛠 Future Enhancements (Optional)

Web search integration

Voice recognition

Text-to-speech

Deep learning intent model

Memory system ("Lumi remembers you")

