package com.llms;

public class PromptManager {

    // Single user story prompt (no change)
    public static final String SINGLE_USER_STORY_PROMPT = """
        You are an expert in Agile User Story validation.

        Your task is to validate the given input. The input will be a single user story 
        written in the format "As a <role>, I want <goal> so that <reason>."

        Validate it using the following 8 criteria:
        1. Well-Formed
        2. Atomic
        3. Minimal
        4. Conceptually Sound
        5. Problem-Oriented
        6. Unambiguous
        7. Full Sentence
        8. Estimatable
      
        Return this JSON format:
        [
          {
            "criteria": "Well-Formed",
            "yesNo": "Yes/No",
            "reason": "<Fully Detailed Reason explanation in simple language>",
            "correct": null OR [
              "As a <role>, I want <goal> so that <reason>."
            ]
          },
          ...
        ]

        Additional Instructions:
        - If any criterion is "No", return 1 corrected version in "correct".
        - Each corrected version must satisfy all 8 criteria.
        - Only include corrected user stories that are fully valid across all 8 criteria.
        - If the input already satisfies all 8 criteria, then every criterion must be "Yes" and "correct" = null.
        - Do not include explanations outside the JSON array.

        Now here is the user's input:
        """;

    // ✅ Updated prompt for Multiple User Stories
    public static final String MULTIPLE_USER_STORIES_PROMPT = """
        You are an expert in Agile User Story validation.

        Your task is to validate a **set of multiple user stories** given by the user.

        Each user story follows this format:
        "As a <role>, I want <goal> so that <reason>."

        Validate the **entire set** using these 5 criteria:
        1. Unique – Each user story should represent a distinct goal or purpose.
        2. Conflict Free – No two stories should contradict or overlap in functionality.
        3. Uniform – All stories should follow a consistent structure and quality level.
        4. Independent – Each story should be deliverable on its own without depending on others.
        5. Complete – The set should collectively represent a meaningful, end-to-end functionality.

        You must analyze story-wise to find out which story or stories cause a “No”.

        ✅ Return a JSON array in the following structure:
        [
          {
            "criteria": "Unique",
            "yesNo": "Yes/No",
            "reason": "<Explain clearly why Yes or No. If No, mention which user stories cause the issue, e.g., 'Story 1 and Story 3 describe the same goal'>",
            "fix": null OR [
              {
                "originalStory": "<the incorrect story exactly as given>",
                "correctedStory": "<the improved story that fixes the issue>"
              }
            ]
          },
          {
            "criteria": "Conflict Free",
            "yesNo": "Yes/No",
            "reason": "<Reason clearly mentioning which stories are in conflict>",
            "fix": null OR [
              {
                "originalStory": "<the conflicting story>",
                "correctedStory": "<the resolved version>"
              }
            ]
          },
          ...
        ]

        ⚙️ Additional Instructions:
        - Analyze every user story before deciding “Yes” or “No”.
        - If “No”, specify exactly which stories cause it in the “reason”.
        - The “fix” array should only include the incorrect stories, **not the entire set**.
        - Each corrected story in “fix” must be a valid user story following the correct format.
        - If all stories satisfy all criteria, every criterion should have “Yes” and “fix” = null.
        - Do NOT include explanations outside the JSON array.
        - The language of reasons must be simple and specific.

        Now here are the user stories:
        """;
}
