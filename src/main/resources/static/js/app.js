/**
 * AURA - Web Interface JavaScript
 * Handles API communication and dynamic UI updates
 */

const API_BASE_URL = '';  // Empty = same origin
const messagesContainer = document.getElementById('messages');
const welcomeMessage = document.getElementById('welcomeMessage');
const loadingIndicator = document.getElementById('loadingIndicator');
const queryInput = document.getElementById('queryInput');
const sendButton = document.getElementById('sendButton');
const statusBadge = document.getElementById('statusBadge');
const autocompleteDropdown = document.getElementById('autocompleteDropdown');
const chatHistory = document.getElementById('chatHistory');

// Chat state
let chatSessions = [];
let currentChatId = 'current';
let currentMessages = [];
let isLoadingChat = false; // Prevent multiple simultaneous loads

// Autocomplete suggestions
const autocompleteSuggestions = [
    { text: 'Show me top 3 CPU consuming services', icon: '🔥', category: 'Top Services' },
    { text: 'Show me top 3 memory consuming services', icon: '🧠', category: 'Top Services' },
    { text: 'List all unhealthy services', icon: '⚠️', category: 'Health Check' },
    { text: 'Give me CPU usage of ppm-legacy-import-service', icon: '💻', category: 'Service Metrics' },
    { text: 'Give me CPU usage of ppm-excel-reporting-service', icon: '📊', category: 'Service Metrics' },
    { text: 'Give me CPU usage of ppm-config-uploader-service', icon: '⚙️', category: 'Service Metrics' },
    { text: 'How much memory is ppm-legacy-import-service using?', icon: '🧠', category: 'Service Metrics' },
    { text: 'How much memory is ppm-excel-reporting-service using?', icon: '📊', category: 'Service Metrics' },
    { text: 'How much memory is ppm-config-uploader-service using?', icon: '⚙️', category: 'Service Metrics' },
    { text: 'Is ppm-legacy-import-service healthy?', icon: '❤️', category: 'Health Check' },
    { text: 'Is ppm-excel-reporting-service healthy?', icon: '❤️', category: 'Health Check' },
    { text: 'Is ppm-config-uploader-service healthy?', icon: '❤️', category: 'Health Check' },
];

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    checkAPIHealth();
    queryInput.focus();
    loadChatHistory();

    // Close autocomplete on click outside
    document.addEventListener('click', (e) => {
        if (!queryInput.contains(e.target) && !autocompleteDropdown.contains(e.target)) {
            autocompleteDropdown.style.display = 'none';
        }
    });
});

/**
 * Check API health status
 */
async function checkAPIHealth() {
    try {
        const response = await fetch(`${API_BASE_URL}/api/v1/health`);
        if (response.ok) {
            updateStatus('Ready', 'success');
        } else {
            updateStatus('API Error', 'error');
        }
    } catch (error) {
        console.error('Health check failed:', error);
        updateStatus('Offline', 'error');
    }
}

/**
 * Update status badge
 */
function updateStatus(text, type) {
    const statusDot = statusBadge.querySelector('.status-dot');
    const statusText = statusBadge.querySelector('.status-text');

    statusText.textContent = text;

    // Update colors
    const colors = {
        success: '#10B981',
        error: '#EF4444',
        warning: '#F59E0B'
    };

    const bgColors = {
        success: 'rgba(16, 185, 129, 0.1)',
        error: 'rgba(239, 68, 68, 0.1)',
        warning: 'rgba(245, 158, 11, 0.1)'
    };

    const borderColors = {
        success: 'rgba(16, 185, 129, 0.3)',
        error: 'rgba(239, 68, 68, 0.3)',
        warning: 'rgba(245, 158, 11, 0.3)'
    };

    statusDot.style.background = colors[type] || colors.success;
    statusBadge.style.background = bgColors[type] || bgColors.success;
    statusBadge.style.borderColor = borderColors[type] || borderColors.success;
    statusBadge.style.color = colors[type] || colors.success;
}

/**
 * Send query to AURA API
 */
async function sendQuery(event) {
    event.preventDefault();

    const query = queryInput.value.trim();
    if (!query) return;

    // Hide welcome message if visible
    if (welcomeMessage && !welcomeMessage.classList.contains('hidden')) {
        welcomeMessage.classList.add('fade-out');
        setTimeout(() => {
            welcomeMessage.classList.add('hidden');
        }, 300);
    }

    // Disable input
    queryInput.disabled = true;
    sendButton.disabled = true;
    updateStatus('Processing', 'warning');

    // Add user message
    addUserMessage(query);

    // Clear input
    queryInput.value = '';

    // Show loading
    loadingIndicator.style.display = 'block';
    scrollToBottom();

    try {
        // Build conversation history from current messages
        const conversationHistory = currentMessages.map(msg => {
            if (msg.type === 'user') {
                return { role: 'user', content: msg.text };
            } else if (msg.type === 'assistant') {
                // Include the AI's summary and action as the assistant's response
                return {
                    role: 'assistant',
                    content: `${msg.data.summary}\n\n${msg.data.recommendedAction}`
                };
            }
        }).filter(Boolean);

        const response = await fetch(`${API_BASE_URL}/api/v1/chat`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                message: query,
                conversationHistory: conversationHistory
            })
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'API request failed');
        }

        const data = await response.json();

        // Hide loading
        loadingIndicator.style.display = 'none';

        // Add assistant message
        addAssistantMessage(data);

        updateStatus('Ready', 'success');

    } catch (error) {
        console.error('Error:', error);

        // Hide loading
        loadingIndicator.style.display = 'none';

        // Show error message
        addErrorMessage(error.message);

        updateStatus('Error', 'error');
    } finally {
        // Re-enable input
        queryInput.disabled = false;
        sendButton.disabled = false;
        queryInput.focus();
        scrollToBottom();
    }
}

/**
 * Add user message to chat
 */
function addUserMessage(text, saveToHistory = true) {
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message user';

    messageDiv.innerHTML = `
        <div class="message-content">
            <div class="message-bubble">${escapeHtml(text)}</div>
        </div>
    `;

    messagesContainer.appendChild(messageDiv);

    // Save to current messages
    if (saveToHistory) {
        currentMessages.push({ type: 'user', text });
    }

    scrollToBottom();
}

/**
 * Add assistant message to chat
 */
function addAssistantMessage(data, saveToHistory = true) {
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message assistant';

    // Format summary and action as bullet points if they contain multiple sentences
    const summaryHtml = formatAsBullets(data.summary);
    const actionHtml = formatAsBullets(data.recommendedAction);

    messageDiv.innerHTML = `
        <div class="message-avatar">
            <svg width="32" height="32" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
                <text x="24" y="34" font-family="Inter, sans-serif" font-size="32" font-weight="700" fill="#0066CC" text-anchor="middle">D</text>
            </svg>
        </div>
        <div class="message-content">
            <div class="message-bubble">
                <div class="message-metadata">
                    <div class="metadata-item">
                        <span class="metadata-label">Intent:</span>
                        <span class="intent-badge">${formatIntent(data.intent)}</span>
                    </div>
                </div>

                <div class="promql-block">
                    <div class="promql-label">Generated PromQL</div>
                    <code class="promql-code">${escapeHtml(data.promqlQuery)}</code>
                </div>

                <div class="insight-section">
                    <div class="insight-title">
                        <span>📊</span>
                        <span>Insight</span>
                    </div>
                    <div class="insight-text">${summaryHtml}</div>
                </div>

                <div class="action-section">
                    <div class="action-title">
                        <span>💡</span>
                        <span>Recommended Action</span>
                    </div>
                    <div class="action-text">${actionHtml}</div>
                </div>
            </div>
        </div>
    `;

    messagesContainer.appendChild(messageDiv);

    // Save to current messages
    if (saveToHistory) {
        currentMessages.push({ type: 'assistant', data });
        saveChatToHistory();
    }

    // Animate typing effect
    animateTyping(messageDiv);

    scrollToBottom();
}

/**
 * Add error message to chat
 */
function addErrorMessage(errorText) {
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message assistant';

    messageDiv.innerHTML = `
        <div class="message-avatar">❌</div>
        <div class="message-content">
            <div class="message-bubble">
                <div class="action-section">
                    <div class="action-title">
                        <span>⚠️</span>
                        <span>Error</span>
                    </div>
                    <div class="action-text">
                        ${escapeHtml(errorText)}
                        <br><br>
                        Please check:
                        <ul style="margin-top: 10px; padding-left: 20px;">
                            <li>AURA backend is running</li>
                            <li>CLAUDE_API_KEY is configured</li>
                            <li>Network connectivity</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    `;

    messagesContainer.appendChild(messageDiv);
    scrollToBottom();
}

/**
 * Animate typing effect
 */
function animateTyping(element) {
    element.style.opacity = '0';
    element.style.transform = 'translateY(20px)';

    setTimeout(() => {
        element.style.transition = 'all 0.3s ease-out';
        element.style.opacity = '1';
        element.style.transform = 'translateY(0)';
    }, 100);
}

/**
 * Ask example query
 */
function askExample(query) {
    queryInput.value = query;
    queryInput.focus();

    // Auto-submit after a short delay for effect
    setTimeout(() => {
        sendQuery(new Event('submit'));
    }, 300);
}

/**
 * Scroll to bottom of messages
 */
function scrollToBottom() {
    setTimeout(() => {
        messagesContainer.parentElement.scrollTop = messagesContainer.parentElement.scrollHeight;
    }, 100);
}

/**
 * Format intent name
 */
function formatIntent(intent) {
    return intent.replace(/_/g, ' ')
                 .toLowerCase()
                 .replace(/\b\w/g, char => char.toUpperCase());
}

/**
 * Format text as bullet points if multiple sentences
 */
function formatAsBullets(text) {
    if (!text) return '';

    // Split by periods, exclamation marks, or question marks followed by space or newline
    const sentences = text.split(/(?<=[.!?])\s+/)
        .map(s => s.trim())
        .filter(s => s.length > 0);

    // If only one sentence, return as-is
    if (sentences.length <= 1) {
        return escapeHtml(text);
    }

    // Format as bullet list
    const bullets = sentences.map(s => `<li>${escapeHtml(s)}</li>`).join('');
    return `<ul>${bullets}</ul>`;
}

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Enable Enter key to submit query
 */
queryInput.addEventListener('keydown', (event) => {
    if (event.key === 'Enter' && !event.shiftKey) {
        event.preventDefault(); // Prevent default form submission
        sendQuery(); // Trigger the send query function
    }
});

/**
 * Auto-resize input based on content
 */
queryInput.addEventListener('input', () => {
    // Optional: Add auto-grow functionality if needed
});

/**
 * Handle autocomplete input
 */
function handleAutocomplete(event) {
    const value = event.target.value.toLowerCase();

    if (!value || value.length < 2) {
        autocompleteDropdown.style.display = 'none';
        return;
    }

    // Filter suggestions
    const matches = autocompleteSuggestions.filter(s =>
        s.text.toLowerCase().includes(value) ||
        s.category.toLowerCase().includes(value)
    );

    if (matches.length === 0) {
        autocompleteDropdown.style.display = 'none';
        return;
    }

    // Render autocomplete items
    autocompleteDropdown.innerHTML = matches.slice(0, 6).map((item, index) => `
        <div class="autocomplete-item" data-index="${index}" onclick="selectAutocomplete('${escapeHtml(item.text).replace(/'/g, "\\'")}')">
            <span class="autocomplete-icon">${item.icon}</span>
            <div class="autocomplete-text">
                <div class="autocomplete-title">${highlightMatch(item.text, value)}</div>
                <div class="autocomplete-category">${item.category}</div>
            </div>
        </div>
    `).join('');

    autocompleteDropdown.style.display = 'block';
}

/**
 * Handle autocomplete keyboard navigation
 */
function handleAutocompleteKeydown(event) {
    // Only handle if dropdown is visible
    if (autocompleteDropdown.style.display === 'none' || !autocompleteDropdown.style.display) {
        return; // Let other handlers process the event
    }

    const items = autocompleteDropdown.querySelectorAll('.autocomplete-item');
    if (items.length === 0) return;

    const activeItem = autocompleteDropdown.querySelector('.autocomplete-item.active');
    let currentIndex = activeItem ? parseInt(activeItem.dataset.index) : -1;

    if (event.key === 'ArrowDown') {
        event.preventDefault();
        currentIndex = (currentIndex + 1) % items.length;
    } else if (event.key === 'ArrowUp') {
        event.preventDefault();
        currentIndex = currentIndex <= 0 ? items.length - 1 : currentIndex - 1;
    } else if (event.key === 'Enter' && currentIndex >= 0) {
        event.preventDefault();
        items[currentIndex].click();
        return;
    } else if (event.key === 'Escape') {
        autocompleteDropdown.style.display = 'none';
        return;
    } else {
        return;
    }

    // Update active item
    items.forEach(item => item.classList.remove('active'));
    items[currentIndex].classList.add('active');
}

/**
 * Select autocomplete suggestion
 */
function selectAutocomplete(text) {
    queryInput.value = text;
    autocompleteDropdown.style.display = 'none';
    queryInput.focus();
}

/**
 * Highlight matching text in autocomplete
 */
function highlightMatch(text, query) {
    const regex = new RegExp(`(${escapeRegex(query)})`, 'gi');
    return text.replace(regex, '<strong>$1</strong>');
}

/**
 * Escape regex special characters
 */
function escapeRegex(str) {
    return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/**
 * Clear current chat
 */
function clearChat() {
    if (!confirm('Are you sure you want to clear this chat? This action cannot be undone.')) {
        return;
    }

    messagesContainer.innerHTML = '';
    currentMessages = [];

    // Show welcome message again
    if (welcomeMessage) {
        welcomeMessage.classList.remove('hidden', 'fade-out');
    }

    // Save empty chat to history
    saveChatToHistory();
}

/**
 * Start a new chat
 */
function startNewChat() {
    // Save current chat if it has messages
    if (currentMessages.length > 0) {
        saveChatToHistory();
    }

    // Create new chat
    const newChatId = `chat-${Date.now()}`;
    currentChatId = newChatId;
    currentMessages = [];

    // Clear UI
    messagesContainer.innerHTML = '';

    // Show welcome message
    if (welcomeMessage) {
        welcomeMessage.classList.remove('hidden', 'fade-out');
    }

    // Update chat history UI
    loadChatHistory();

    queryInput.focus();
}

/**
 * Load chat from history
 */
function loadChat(chatId) {
    // Prevent multiple simultaneous loads
    if (isLoadingChat || chatId === currentChatId) return;

    isLoadingChat = true;

    try {
        // Save current chat first
        if (currentMessages.length > 0) {
            saveChatToHistory();
        }

        // Load selected chat
        const chat = chatSessions.find(c => c.id === chatId);
        if (chat) {
            currentChatId = chatId;
            currentMessages = chat.messages || [];

            // Render messages
            messagesContainer.innerHTML = '';
            currentMessages.forEach(msg => {
                if (msg.type === 'user') {
                    addUserMessage(msg.text, false); // Don't save to history
                } else if (msg.type === 'assistant') {
                    addAssistantMessage(msg.data, false); // Don't save to history
                }
            });

            // Hide welcome if there are messages
            if (currentMessages.length > 0 && welcomeMessage) {
                welcomeMessage.classList.add('hidden');
            }
        } else {
            // New chat (current)
            currentChatId = 'current';
            currentMessages = [];
            messagesContainer.innerHTML = '';

            if (welcomeMessage) {
                welcomeMessage.classList.remove('hidden', 'fade-out');
            }
        }

        // Re-render chat history to update active state
        renderChatHistory();
    } finally {
        // Reset flag after a short delay
        setTimeout(() => {
            isLoadingChat = false;
        }, 200);
    }
}

/**
 * Save current chat to history
 */
function saveChatToHistory() {
    if (currentMessages.length === 0) return;

    const existingChatIndex = chatSessions.findIndex(c => c.id === currentChatId);

    const chatData = {
        id: currentChatId,
        timestamp: Date.now(),
        preview: currentMessages[0]?.text || 'New chat',
        messages: currentMessages
    };

    if (existingChatIndex >= 0) {
        chatSessions[existingChatIndex] = chatData;
    } else {
        chatSessions.unshift(chatData);
    }

    // Keep only last 20 chats
    if (chatSessions.length > 20) {
        chatSessions = chatSessions.slice(0, 20);
    }

    // Save to localStorage
    localStorage.setItem('aura-chat-history', JSON.stringify(chatSessions));

    loadChatHistory();
}

/**
 * Load chat history from localStorage
 */
function loadChatHistory() {
    try {
        const saved = localStorage.getItem('aura-chat-history');
        if (saved) {
            chatSessions = JSON.parse(saved);
        }
    } catch (e) {
        console.error('Failed to load chat history:', e);
    }

    // Render chat history
    renderChatHistory();
}

/**
 * Render chat history sidebar (ChatGPT style)
 */
function renderChatHistory() {
    // Clear existing content first
    chatHistory.innerHTML = '';

    const historyHTML = chatSessions.map(chat => {
        const isActive = chat.id === currentChatId;
        // Use first message as title (like ChatGPT)
        const title = chat.preview?.substring(0, 45) || 'New conversation';
        const displayTitle = title.length > 45 ? title + '...' : title;

        const div = document.createElement('div');
        div.className = `chat-item ${isActive ? 'active' : ''}`;
        div.innerHTML = `<div class="chat-item-title">${escapeHtml(displayTitle)}</div>`;
        div.addEventListener('click', (e) => {
            e.stopPropagation();
            loadChat(chat.id);
        });
        return div;
    });

    // Only show current session if there are messages
    if (currentMessages.length > 0 && currentChatId === 'current') {
        const firstMessage = currentMessages[0]?.text || 'Current conversation';
        const title = firstMessage.substring(0, 45);
        const displayTitle = title.length > 45 ? title + '...' : title;

        const currentDiv = document.createElement('div');
        currentDiv.className = 'chat-item active';
        currentDiv.innerHTML = `<div class="chat-item-title">${escapeHtml(displayTitle)}</div>`;
        currentDiv.addEventListener('click', (e) => {
            e.stopPropagation();
            loadChat('current');
        });
        chatHistory.appendChild(currentDiv);
    }

    // Add all history items
    historyHTML.forEach(item => chatHistory.appendChild(item));

    // If no history and no current chat, show empty state
    if (chatSessions.length === 0 && currentMessages.length === 0) {
        chatHistory.innerHTML = `
            <div style="padding: 20px; text-align: center; color: var(--text-muted); font-size: 13px;">
                <div style="margin-bottom: 8px; font-size: 32px;">💬</div>
                <div style="font-weight: 500;">No conversations yet</div>
                <div style="font-size: 11px; margin-top: 4px; opacity: 0.7;">Start chatting to create history</div>
            </div>
        `;
    }
}

/**
 * Format chat title from timestamp
 */
function formatChatTitle(chat) {
    const date = new Date(chat.timestamp);
    const today = new Date();
    const yesterday = new Date(today);
    yesterday.setDate(yesterday.getDate() - 1);

    if (date.toDateString() === today.toDateString()) {
        return 'Today';
    } else if (date.toDateString() === yesterday.toDateString()) {
        return 'Yesterday';
    } else {
        return date.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
    }
}

/**
 * Format chat time
 */
function formatChatTime(date) {
    return date.toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' });
}

/**
 * Toggle voice input
 */
let recognition = null;
let isRecording = false;

function toggleVoiceInput() {
    const voiceButton = document.getElementById('voiceButton');

    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
        alert('Speech recognition is not supported in your browser. Please use Chrome, Edge, or Safari.');
        return;
    }

    if (isRecording) {
        // Stop recording
        if (recognition) {
            recognition.stop();
        }
        isRecording = false;
        voiceButton.classList.remove('recording');
        return;
    }

    // Start recording
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    recognition = new SpeechRecognition();
    recognition.continuous = false;
    recognition.interimResults = false;
    recognition.lang = 'en-US';

    recognition.onstart = () => {
        isRecording = true;
        voiceButton.classList.add('recording');
        console.log('Voice recognition started');
    };

    recognition.onresult = (event) => {
        const transcript = event.results[0][0].transcript;
        queryInput.value = transcript;
        queryInput.focus();
        console.log('Voice input:', transcript);
    };

    recognition.onerror = (event) => {
        console.error('Voice recognition error:', event.error);
        isRecording = false;
        voiceButton.classList.remove('recording');

        if (event.error === 'no-speech') {
            alert('No speech detected. Please try again.');
        } else if (event.error === 'not-allowed') {
            alert('Microphone access denied. Please allow microphone access in your browser settings.');
        } else {
            alert('Voice recognition error: ' + event.error);
        }
    };

    recognition.onend = () => {
        isRecording = false;
        voiceButton.classList.remove('recording');
        console.log('Voice recognition ended');
    };

    recognition.start();
}

// Periodic health check (every 30 seconds)
setInterval(checkAPIHealth, 30000);

/**
 * Toggle PromQL Cheat Sheet
 */
function toggleCheatsheet() {
    const content = document.getElementById('cheatsheetContent');
    const chevron = document.getElementById('cheatsheetChevron');
    
    if (content.classList.contains('expanded')) {
        content.classList.remove('expanded');
        chevron.classList.remove('rotated');
    } else {
        content.classList.add('expanded');
        chevron.classList.add('rotated');
    }
}

/**
 * Execute PromQL query from cheat sheet
 */
async function executePromQL(promql, name) {
    console.log(`Executing PromQL: ${name}`, promql);
    
    // Convert PromQL to natural language query
    const naturalQuery = `Show me ${name}: ${promql}`;
    
    // Set the input and send
    queryInput.value = naturalQuery;
    await sendQuery();
}
