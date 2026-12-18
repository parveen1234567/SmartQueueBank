
import api, { errorMessage } from "./axios";

export const sendAiMessage = async (message) => {

    if (!message || !message.trim()) {
        throw new Error("Please enter a message.");
    }

    try {
        const response = await api.post("/ai/chat", {
            message: message.trim()
        });

        return response.data.reply;

    } catch (error) {
        console.error("AI API Error:", error);
        throw new Error(errorMessage(error));
    }
};

export default sendAiMessage;
