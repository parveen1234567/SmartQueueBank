import React, { useState } from "react";
import { FaPaperPlane } from "react-icons/fa6";

const ChatInput = ({ onSend, disabled, inputRef }) => {
    const [message, setMessage] = useState("");

    const handleSubmit = (e) => {
        e.preventDefault();

        const trimmedMessage = message.trim();

        if (!trimmedMessage || disabled) return;

        onSend(trimmedMessage);
        setMessage("");
    };

    return (
        <form className="sq-chat-input-form" onSubmit={handleSubmit}>
            <input
                ref={inputRef}
                type="text"
                placeholder="Type your question here..."
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                disabled={disabled}
                aria-label="Message SmartQueueBank assistant"
            />

            <button
                type="submit"
                disabled={disabled || !message.trim()}
                aria-label="Send message"
                title="Send message"
            >
                <FaPaperPlane aria-hidden="true" />
            </button>
        </form>
    );
};

export default ChatInput;
