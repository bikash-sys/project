# Golgappa Map (working title)

An Android app for finding and sharing good, cheap street food.

College students exploring new areas of Bengaluru struggle to find good, cheap street food. Today they rely on friends, chance or Google Maps, which showed mostly restaurants (golgappa at ₹600 for 10 pieces) when we searched. We want them to find a nearby stall with its price and quantity, and to add one they liked in about 20 seconds.

## Project status

**Planning. There is no app yet.** Nothing can be installed or run.

Decided so far:

- It will be an Android app.
- The people who eat at a stall add it. Vendors do not need accounts.
- The first version has five features: find nearby stalls, add a stall, view a stall, verify a stall and keep a food diary.

The technology is not chosen yet, and some [open questions](docs/REQUIREMENTS.md#open-questions) remain.

## Documents

| Document | What it covers | Status |
|---|---|---|
| [Requirements](docs/REQUIREMENTS.md) | What users can do, and what is in the first version | Drafted, with open questions |
| [Roadmap](docs/ROADMAP.md) | What gets built, in what order | Drafted |
| [Technology choices](docs/TECH_STACK.md) | Tools compared and chosen | Blank template |
| [Architecture](docs/ARCHITECTURE.md) | User journey, data and how the parts connect | Blank template |
| [Engineering practices](docs/BEST_PRACTICES.md) | Coding and testing rules | Blank template |
| [Decisions](docs/DECISIONS.md) | Important choices and the reasons for them | Started |
| [Progress](docs/PROGRESS.md) | Log of completed work and next steps | Started |
| [AI context](AI_CONTEXT.md) | Short project brief for AI assistants | Drafted |
| [Agent instructions](AGENTS.md) | Rules for AI coding assistants | Template, with a rule to keep all documents updated |

## Before the first commit

1. Fill in every document and remove the bracketed prompts and CampusFix examples.
2. Check all ten files for private information.
3. Run these commands one at a time. Stop if the staged list is not what you expected.

```sh
git init
git add README.md AI_CONTEXT.md AGENTS.md docs/*.md
git status
git commit -m "Document project scope and AI instructions"
git log -1 --oneline
```
