const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");

const nvidiaApiKey = defineSecret("NVIDIA_API_KEY");

exports.chatWithAI = onCall(
  {
    secrets: [nvidiaApiKey],
    timeoutSeconds: 120,
    memory: "256MiB",
  },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "User must be authenticated.");
    }

    const { messages } = request.data;

    if (!messages || !Array.isArray(messages) || messages.length === 0) {
      throw new HttpsError("invalid-argument", "Messages array is required.");
    }

    // Use non-streaming but fast response — full text returned at once
    // Streaming over Firebase callable is not supported, so we simulate
    // typewriter effect on Android side
    async function callNvidia(retries = 3) {
      for (let attempt = 0; attempt < retries; attempt++) {
        try {
          const response = await fetch("https://integrate.api.nvidia.com/v1/chat/completions", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              "Authorization": `Bearer ${nvidiaApiKey.value()}`,
            },
            body: JSON.stringify({
              model: "minimaxai/minimax-m2.7",
              messages: messages,
              temperature: 1,
              top_p: 0.95,
              max_tokens: 1024,
              stream: false,
            }),
          });

          if (!response.ok) {
            const errorBody = await response.text();
            console.error(`NVIDIA API error (attempt ${attempt + 1}):`, errorBody);
            if (attempt < retries - 1) {
              await new Promise(r => setTimeout(r, 1000 * (attempt + 1)));
              continue;
            }
            throw new HttpsError("internal", "NVIDIA API failed after retries.");
          }

          const data = await response.json();
          return data.choices[0].message.content;

        } catch (err) {
          if (attempt < retries - 1) {
            await new Promise(r => setTimeout(r, 1000 * (attempt + 1)));
          } else {
            throw new HttpsError("internal", err.message || "Unknown error.");
          }
        }
      }
    }

    const reply = await callNvidia();
    return { reply };
  }
);
