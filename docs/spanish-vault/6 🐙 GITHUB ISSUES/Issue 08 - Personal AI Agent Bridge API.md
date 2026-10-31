# Issue #8: [Feature] Personal AI Agent Bridge API (Hermes / OpenClaw / Local Assistant Integration)

- **Status:** Backlog / Secondary Feature (Agentic Integration)
- **Labels:** `enhancement`, `ai-agent`, `api`, `auth-tokens`, `human-in-the-loop`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Users increasingly rely on autonomous personal AI assistants (such as Hermes Agent, OpenClaw, or local LLMs) to manage their daily life, reminders, and schedules. Currently, the meal planner lacks a secure, dedicated bridge for external agents to query the user's daily menu or propose modifications.

## 2. Proposed Solution
Implement a dedicated **Personal AI Agent Bridge API** with Human-in-the-Loop governance:

1. **API Token Generation:**
   - In user settings, the user can generate an agent access token (API key) and configure permission scopes.
2. **Read Access:**
   - The agent can query endpoints such as:
     - `GET /api/agent/v1/today`: Retrieves what is scheduled for today (dishes, headcount, nutrition facts).
     - `GET /api/agent/v1/week`: Retrieves the active `WeeklyMenu`.
3. **Proposed Modifications & Human-in-the-Loop:**
   - When the agent suggests a change (e.g., *"Swap Thursday dinner for a light salad because you trained late"*):
     - `POST /api/agent/v1/proposals`: Creates a pending modification record.
     - **Default Mode (Review & Accept):** The proposal does NOT alter the live calendar immediately. The user sees a notification banner in the web interface with the agent's proposed changes and clicks **"Accept"** or **"Reject"**.
     - **Autonomous Mode (Full Access):** If the user toggles *"Allow Autonomous Edits"* in their profile settings, trusted agent proposals apply automatically to `WeeklyMenu`.
