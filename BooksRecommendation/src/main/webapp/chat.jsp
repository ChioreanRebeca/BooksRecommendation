<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<style>
    #chatbot-btn {
        position: fixed; bottom: 20px; right: 20px;
        background: #FF8BA7; color: white; border: none;
        border-radius: 50%; width: 65px; height: 65px;
        font-size: 28px; cursor: pointer; box-shadow: 0 4px 10px rgba(0,0,0,0.3);
        z-index: 9999;
    }
    #chatbot-window {
        position: fixed; bottom: 95px; right: 20px;
        width: 350px; height: 500px; background: white;
        border-radius: 10px; box-shadow: 0 5px 20px rgba(0,0,0,0.2);
        display: none; flex-direction: column; overflow: hidden;
        z-index: 9999; font-family: Arial, sans-serif;
    }
    #chat-header { background: #FF8BA7; color: white; padding: 15px; font-weight: bold; text-align: center; }
    #chat-history { flex: 1; padding: 15px; overflow-y: auto; background: #FAEEE7; display: flex; flex-direction: column; gap: 10px; }
    .msg { padding: 10px; border-radius: 8px; max-width: 80%; line-height: 1.4; font-size: 14px;}
    .msg.user { background: #C3F0CA; align-self: flex-end; }
    .msg.bot { background: white; align-self: flex-start; border: 1px solid #ddd; }
    #chat-starters { padding: 10px; display: flex; flex-direction: column; gap: 5px; background: white; border-top: 1px solid #eee;}
    .starter-btn { background: #f9f9f9; border: 1px solid #ddd; padding: 8px; border-radius: 15px; cursor: pointer; font-size: 12px; text-align: left; color: #333;}
    .starter-btn:hover { background: #FFC6C7; }
    #chat-input-area { display: flex; padding: 10px; background: white; border-top: 1px solid #ddd; }
    #chat-input { flex: 1; padding: 10px; border: 1px solid #ddd; border-radius: 4px; outline: none;}
    #send-btn { background: #FF8BA7; color: white; border: none; padding: 10px 15px; margin-left: 5px; border-radius: 4px; cursor: pointer; font-weight: bold;}
</style>

<button id="chatbot-btn" onclick="toggleChat()">💬</button>

<div id="chatbot-window">
    <div id="chat-header">📚 AI Library Assistant</div>
    <div id="chat-history">
        <div class="msg bot">Hello! I am your AI assistant powered by RAG. How can I help you?</div>
    </div>
    <div id="chat-starters"></div>
    <div id="chat-input-area">
        <input type="text" id="chat-input" placeholder="Ask about books..." onkeypress="handleEnter(event)">
        <button id="send-btn" onclick="sendMessage()">Send</button>
    </div>
</div>

<script>
    function toggleChat() {
        let win = document.getElementById("chatbot-window");
        if (win.style.display === "flex") {
            win.style.display = "none";
        } else {
            win.style.display = "flex";
            generateStarters();
        }
    }

    // EXERCISE REQUIREMENT 7.2: Context-Aware Starters
    function generateStarters() {
        let startersDiv = document.getElementById("chat-starters");
        startersDiv.innerHTML = "";
        let starters = [];

        // Detect if we are on a specific book details page
        let url = window.location.href;
        if (url.includes("bookDetails")) {
            // Grab the book title from the h1 tag on the details page
            let bookTitle = document.querySelector("h1") ? document.querySelector("h1").innerText : "this book";
            starters = [
                "Who is the author of " + bookTitle + "?",
                "What is the theme of " + bookTitle + "?",
                "Is " + bookTitle + " suitable for beginners?"
            ];
        } else {
            // General pages (like the books list)
            starters = [
                "What book has the author Frank Herbert and the theme Science Fiction?",
                "Who wrote Harry Potter?",
                "What is a book that I am most likely to enjoy from this list?"
            ];
        }

        starters.forEach(text => {
            let btn = document.createElement("button");
            btn.className = "starter-btn";
            btn.innerText = text;
            btn.onclick = () => {
                document.getElementById("chat-input").value = text;
                sendMessage();
            };
            startersDiv.appendChild(btn);
        });
    }

    function handleEnter(e) { if (e.key === 'Enter') sendMessage(); }

    function sendMessage() {
            let input = document.getElementById("chat-input");
            let msg = input.value.trim();
            if(!msg) return;

            appendMessage(msg, "user");
            input.value = "";
            document.getElementById("chat-starters").innerHTML = ""; // Hide starters during chat

            // --- NEW: Add a 'Thinking...' message ---
            let history = document.getElementById("chat-history");
            let loadingDiv = document.createElement("div");
            loadingDiv.className = "msg bot";
            loadingDiv.id = "loading-msg";
            loadingDiv.innerText = "Thinking... (This may take 30-60 seconds on CPU)";
            history.appendChild(loadingDiv);
            history.scrollTop = history.scrollHeight;

            // Call our RAG Backend API
            fetch('chatbot', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ message: msg })
            })
            .then(res => res.json())
            .then(data => {
                document.getElementById("loading-msg").remove(); // Remove thinking message
                appendMessage(data.reply, "bot"); // Show real answer
            })
            .catch(err => {
                document.getElementById("loading-msg").remove(); // Remove thinking message
                appendMessage("Error connecting to AI. Make sure LMStudio is running.", "bot");
            });
        }

    function appendMessage(text, sender) {
        let history = document.getElementById("chat-history");
        let div = document.createElement("div");
        div.className = "msg " + sender;
        div.innerText = text;
        history.appendChild(div);
        history.scrollTop = history.scrollHeight;
    }
</script>