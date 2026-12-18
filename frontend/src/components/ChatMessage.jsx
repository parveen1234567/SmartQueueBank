import React from "react";
import { FaChevronRight } from "react-icons/fa6";

const ChatMessage = ({ message, isLatestOptions, onOptionClick, disabled }) => {
    const isAi = message.sender === "ai";
    const hasOptions = Array.isArray(message.options) && message.options.length > 0;
    const hasDetails = Array.isArray(message.details) && message.details.length > 0;

    return (
        <div className={`sq-chat-turn ${isAi ? "ai" : "user"}`}>
            <div
                className={`sq-chat-bubble ${isAi ? "ai" : "user"} ${
                    message.isError ? "is-error" : ""
                }`}
            >
                <div className="sq-bubble-text">{message.text}</div>

                {hasDetails && (
                    <div className="sq-bubble-details">
                        {message.details.map((item, idx) => (
                            <div className="sq-detail-row" key={idx}>
                                <span className="sq-detail-label">{item.label}</span>
                                <span className="sq-detail-value">{item.value}</span>
                            </div>
                        ))}
                    </div>
                )}

                {message.timestamp && (
                    <div className="sq-bubble-time">{message.timestamp}</div>
                )}
            </div>

            {hasOptions && (
                <div
                    className={`sq-options-card-group ${
                        !isLatestOptions ? "is-archived" : ""
                    }`}
                >
                    {message.options.map((opt) => (
                        <button
                            key={opt.id}
                            type="button"
                            className={`sq-option-item ${
                                opt.variant === "danger"
                                    ? "is-danger"
                                    : opt.variant === "secondary"
                                    ? "is-secondary"
                                    : ""
                            }`}
                            onClick={() => onOptionClick?.(opt)}
                            disabled={disabled || !isLatestOptions}
                        >
                            <span className="sq-option-text">
                                <span className="sq-option-label">{opt.label}</span>
                                {opt.sublabel && (
                                    <span className="sq-option-sublabel">
                                        {opt.sublabel}
                                    </span>
                                )}
                            </span>
                            <FaChevronRight className="sq-option-arrow" aria-hidden="true" />
                        </button>
                    ))}
                </div>
            )}
        </div>
    );
};

export default ChatMessage;
